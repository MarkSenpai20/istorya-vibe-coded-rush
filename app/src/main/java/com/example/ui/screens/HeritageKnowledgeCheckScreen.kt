package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HeritageCatalog
import com.example.model.QuizOption
import com.example.ui.theme.ErrorContainerSoft
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnErrorContainerDeep
import com.example.ui.theme.OnErrorWhite
import com.example.ui.theme.OnSuccessContainerDeep
import com.example.ui.theme.OnSuccessWhite
import com.example.ui.theme.SuccessContainerSoft
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.QuizUiState

@Composable
fun HeritageKnowledgeCheckScreen(
    quizState: QuizUiState,
    bestScore: Int,
    hasBottomBar: Boolean,
    onSelectAnswer: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    onReviewDossier: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = if (quizState.isCompleted) 1f else quizState.progressFraction,
        label = "quizProgress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Header & Progress Indicator
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = stringResource(R.string.quiz_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.quiz_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = if (quizState.isCompleted) {
                                "Score ${quizState.correctCount}/${quizState.questions.size}"
                            } else {
                                "Question ${quizState.currentIndex + 1} of ${quizState.questions.size}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // Continuous Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

        // Main Quiz Content
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 20.dp,
                        bottom = if (hasBottomBar) 108.dp else 24.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (quizState.isCompleted) {
                    QuizCompletionSummaryCard(
                        correctCount = quizState.correctCount,
                        totalCount = quizState.questions.size,
                        bestScore = maxOf(bestScore, quizState.correctCount),
                        onRestartQuiz = onRestartQuiz
                    )
                } else {
                    val question = quizState.currentQuestion
                    val selectedLetter = quizState.selectedLetterForCurrent
                    val isAnswered = selectedLetter != null
                    val selectedOption = question.options.find { it.letter == selectedLetter }
                    val isCorrectSelection = selectedOption?.isCorrect == true
                    val linkedLandmark = HeritageCatalog.findLandmark(question.landmarkId)

                    // Question Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = question.sourceCardLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // 4 Choice Selection Radio Cards
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        question.options.forEach { option ->
                            QuizOptionCard(
                                option = option,
                                isSelected = option.letter == selectedLetter,
                                revealEvaluation = isAnswered,
                                onClick = { onSelectAnswer(option.letter) }
                            )
                        }
                    }

                    // Feedback Explanation Panel (revealed upon answering)
                    AnimatedVisibility(
                        visible = isAnswered,
                        enter = fadeIn() + expandVertically()
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(
                                1.dp,
                                if (isCorrectSelection) SuccessGreen.copy(alpha = 0.45f) else ErrorCrimson.copy(alpha = 0.45f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCorrectSelection) Icons.Filled.TaskAlt else Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = if (isCorrectSelection) SuccessGreen else ErrorCrimson,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (isCorrectSelection) {
                                            question.correctExplanationTitle
                                        } else {
                                            question.incorrectExplanationTitle
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCorrectSelection) SuccessGreen else ErrorCrimson
                                    )
                                }

                                Text(
                                    text = question.explanationBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { onReviewDossier(linkedLandmark.id) },
                                        modifier = Modifier.testTag("quiz_review_dossier_button")
                                    ) {
                                        Text(
                                            text = "Review ${linkedLandmark.mapPinLabel} Dossier",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Button(
                                        onClick = onNextQuestion,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 44.dp)
                                            .testTag("quiz_next_question_button")
                                    ) {
                                        Text(
                                            text = if (quizState.currentIndex == quizState.questions.lastIndex) {
                                                "Finish"
                                            } else {
                                                "Next"
                                            },
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Navigation footer for browsing between questions
                    if (quizState.currentIndex > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            OutlinedButton(
                                onClick = onPreviousQuestion,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Previous Question",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                if (!hasBottomBar) {
                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

@Composable
private fun QuizOptionCard(
    option: QuizOption,
    isSelected: Boolean,
    revealEvaluation: Boolean,
    onClick: () -> Unit
) {
    val showAsCorrect = revealEvaluation && option.isCorrect
    val showAsWrong = revealEvaluation && isSelected && !option.isCorrect

    val containerColor = when {
        showAsCorrect -> SuccessContainerSoft
        showAsWrong -> ErrorContainerSoft
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = when {
        showAsCorrect -> SuccessGreen
        showAsWrong -> ErrorCrimson
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (showAsCorrect || showAsWrong) 2.dp else 1.dp

    val badgeContainerColor = when {
        showAsCorrect -> SuccessGreen
        showAsWrong -> ErrorCrimson
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val badgeTextColor = when {
        showAsCorrect -> OnSuccessWhite
        showAsWrong -> OnErrorWhite
        else -> MaterialTheme.colorScheme.onSurface
    }
    val optionTextColor = when {
        showAsCorrect -> OnSuccessContainerDeep
        showAsWrong -> OnErrorContainerDeep
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .testTag("quiz_option_${option.letter}")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(badgeContainerColor)
                        .then(
                            if (!showAsCorrect && !showAsWrong) {
                                Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.letter,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeTextColor
                    )
                }

                Text(
                    text = option.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = optionTextColor
                )
            }

            when {
                showAsCorrect -> {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Correct option",
                        tint = SuccessGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }

                showAsWrong -> {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = "Incorrect selection",
                        tint = ErrorCrimson,
                        modifier = Modifier.size(24.dp)
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizCompletionSummaryCard(
    correctCount: Int,
    totalCount: Int,
    bestScore: Int,
    onRestartQuiz: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = "Heritage Assessment Complete",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "You answered $correctCount of $totalCount Ilocos Norte heritage questions correctly.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = CircleShape,
                color = SuccessContainerSoft
            ) {
                Text(
                    text = "Personal Best: $bestScore / $totalCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSuccessContainerDeep,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Button(
                onClick = onRestartQuiz,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("quiz_restart_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Retake Knowledge Check",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
