package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HeritageCatalog
import com.example.data.HeritagePreferencesRepository
import com.example.model.HeritageLandmark
import com.example.model.HeritageQuestion
import com.example.util.PackedHeritageRegister
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<HeritageQuestion> = HeritageCatalog.quizQuestions,
    val currentIndex: Int = 0,
    val selectedOptionByQuestionId: Map<String, String> = emptyMap(),
    val isCompleted: Boolean = false
) {
    val currentQuestion: HeritageQuestion
        get() = questions[currentIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))]

    val selectedLetterForCurrent: String?
        get() = selectedOptionByQuestionId[currentQuestion.id]

    val correctCount: Int
        get() = questions.count { q ->
            val picked = selectedOptionByQuestionId[q.id]
            picked != null && q.options.any { it.letter == picked && it.isCorrect }
        }

    val progressFraction: Float
        get() = if (questions.isEmpty()) 0f else (currentIndex + 1).toFloat() / questions.size.toFloat()
}

data class IstoryaUiState(
    val landmarks: List<HeritageLandmark> = HeritageCatalog.landmarks,
    val packedRegister: PackedHeritageRegister = PackedHeritageRegister(),
    val offlineModeReady: Boolean = true,
    val visitedPassportIds: Set<String> = emptySet(),
    val bestQuizScore: Int = 0,
    val activeArLandmarkId: String = "paoay_church",
    val selectedMapLandmarkId: String = "cape_bojeador",
    val inAppRoutePreviewActive: Boolean = true,
    val quizState: QuizUiState = QuizUiState()
)

class IstoryaViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = HeritagePreferencesRepository(application.applicationContext)

    val uiState: StateFlow<IstoryaUiState> = prefsRepo.packedRegisterFlow
        .map { register -> decodePackedRegister(register) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = decodePackedRegister(PackedHeritageRegister())
        )

    private fun decodePackedRegister(register: PackedHeritageRegister): IstoryaUiState {
        val landmarks = HeritageCatalog.landmarks
        val questions = HeritageCatalog.quizQuestions

        // Unpack 5-bit passport bitmask into landmark IDs
        val stampedIds = buildSet {
            landmarks.forEachIndexed { index, landmark ->
                if (register.isLandmarkStamped(index)) {
                    add(landmark.id)
                }
            }
        }

        // Unpack 30-bit stacked quiz answer history (10 x 3-bit slots)
        val answersMap = buildMap {
            questions.forEachIndexed { qIdx, question ->
                val letter = register.popQuizAnswerBitFrame(qIdx)
                if (letter != null) {
                    put(question.id, letter)
                }
            }
        }

        val quizState = QuizUiState(
            questions = questions,
            currentIndex = register.currentQuizIndex.coerceIn(0, questions.lastIndex),
            selectedOptionByQuestionId = answersMap,
            isCompleted = register.isQuizCompleted
        )

        val arLandmark = landmarks.getOrElse(register.activeArLandmarkIndex) { landmarks.first() }
        val mapLandmark = landmarks.getOrElse(register.selectedMapLandmarkIndex) { landmarks[1] }

        return IstoryaUiState(
            landmarks = landmarks,
            packedRegister = register,
            offlineModeReady = register.offlineModeReady,
            visitedPassportIds = stampedIds,
            bestQuizScore = maxOf(register.bestQuizScore, quizState.correctCount),
            activeArLandmarkId = arLandmark.id,
            selectedMapLandmarkId = mapLandmark.id,
            inAppRoutePreviewActive = register.inAppRoutePreviewActive,
            quizState = quizState
        )
    }

    fun toggleOfflineMode() {
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { it.toggleOfflineMode() }
        }
    }

    fun togglePassportLandmark(landmarkId: String) {
        val index = HeritageCatalog.landmarks.indexOfFirst { it.id == landmarkId }
        if (index < 0) return
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { it.toggleLandmarkStamp(index) }
        }
    }

    fun selectArLandmark(landmarkId: String) {
        val index = HeritageCatalog.landmarks.indexOfFirst { it.id == landmarkId }.coerceAtLeast(0)
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { it.withActiveArLandmarkIndex(index) }
        }
    }

    fun cycleArLandmark() {
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { reg ->
                val nextIndex = (reg.activeArLandmarkIndex + 1) % HeritageCatalog.landmarks.size
                reg.withActiveArLandmarkIndex(nextIndex)
            }
        }
    }

    fun selectMapLandmark(landmarkId: String) {
        val index = HeritageCatalog.landmarks.indexOfFirst { it.id == landmarkId }.coerceAtLeast(0)
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { it.withSelectedMapLandmarkIndex(index) }
        }
    }

    fun toggleInAppRoutePreview() {
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { it.toggleRoutePreview() }
        }
    }

    fun focusQuizOnLandmark(landmarkId: String?) {
        if (landmarkId.isNullOrBlank()) return
        val matchingIndex = HeritageCatalog.quizQuestions.indexOfFirst { it.landmarkId == landmarkId }
        if (matchingIndex >= 0) {
            viewModelScope.launch {
                prefsRepo.updatePackedRegister {
                    it.withCurrentQuizIndex(matchingIndex).withQuizCompleted(false)
                }
            }
        }
    }

    fun selectQuizAnswer(optionLetter: String) {
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { reg ->
                val qIdx = reg.currentQuizIndex
                val withAnswer = reg.pushQuizAnswerBitFrame(qIdx, optionLetter)
                val currentCorrectCount = computeBitwiseQuizScore(withAnswer)
                withAnswer.withBestQuizScore(currentCorrectCount)
            }
        }
    }

    fun nextQuizQuestion() {
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { reg ->
                val lastIdx = HeritageCatalog.quizQuestions.lastIndex
                val score = computeBitwiseQuizScore(reg)
                val updatedBest = reg.withBestQuizScore(score)
                if (reg.currentQuizIndex < lastIdx) {
                    updatedBest.withCurrentQuizIndex(reg.currentQuizIndex + 1)
                } else {
                    updatedBest.withQuizCompleted(true)
                }
            }
        }
    }

    fun previousQuizQuestion() {
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { reg ->
                if (reg.currentQuizIndex > 0) {
                    reg.withCurrentQuizIndex(reg.currentQuizIndex - 1).withQuizCompleted(false)
                } else {
                    reg
                }
            }
        }
    }

    fun restartQuiz() {
        viewModelScope.launch {
            prefsRepo.updatePackedRegister { it.resetQuizBitStack() }
        }
    }

    private fun computeBitwiseQuizScore(register: PackedHeritageRegister): Int {
        var score = 0
        HeritageCatalog.quizQuestions.forEachIndexed { idx, question ->
            val picked = register.popQuizAnswerBitFrame(idx)
            if (picked != null && question.options.any { it.letter == picked && it.isCorrect }) {
                score++
            }
        }
        return score
    }
}
