package com.example.model

import androidx.annotation.DrawableRes

enum class LandmarkPinKind {
    CHURCH,
    LIGHTHOUSE,
    WIND_FARM,
    MANSION,
    DUNES
}

enum class ArchivalToneMode {
    PRESENT_DAY,
    SEPIA_LITHOGRAPH_1890,
    FIELD_CARD_PERSPECTIVE
}

data class GalleryPhoto(
    val id: String,
    val label: String,
    val eraBadge: String,
    val imageUrl: String,
    @DrawableRes val drawableResId: Int,
    val toneMode: ArchivalToneMode = ArchivalToneMode.PRESENT_DAY,
    val contentDescription: String
)

data class ArchitecturalHighlight(
    val title: String,
    val description: String,
    val iconName: String
)

data class RestorationMilestone(
    val year: String,
    val description: String
)

data class HeritageLandmark(
    val id: String,
    val title: String,
    val shortTitle: String,
    val mapPinLabel: String,
    val municipality: String,
    val cardCode: String,
    val eraAndStyleSummary: String,
    val distanceKm: String,
    val driveTime: String,
    val coordinatesLabel: String,
    val latitude: Double,
    val longitude: Double,
    val mapXFraction: Float,
    val mapYFraction: Float,
    val pinKind: LandmarkPinKind,
    val unescoBadge: String?,
    val heroImageUrl: String,
    @DrawableRes val heroDrawableResId: Int,
    val gallery: List<GalleryPhoto>,
    val spatialSummary: String,
    val ilokanoIntro: String,
    val audioDurationSeconds: Int,
    val chronicleTitle: String,
    val narrativeParagraphs: List<String>,
    val primaryCitations: List<String>,
    val structuralHighlights: List<ArchitecturalHighlight>,
    val restorationTimeline: List<RestorationMilestone>,
    val routeWaypoints: List<String>
)

data class QuizOption(
    val letter: String,
    val text: String,
    val isCorrect: Boolean
)

data class HeritageQuestion(
    val id: String,
    val landmarkId: String,
    val sourceCardLabel: String,
    val question: String,
    val options: List<QuizOption>,
    val correctExplanationTitle: String,
    val incorrectExplanationTitle: String,
    val explanationBody: String
)
