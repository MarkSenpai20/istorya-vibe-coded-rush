package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IstoryaLightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracottaPrimary,
    primaryContainer = PrimaryContainerWarm,
    onPrimaryContainer = OnPrimaryContainerWarm,
    secondary = AntiqueGoldSecondary,
    onSecondary = OnAntiqueGoldSecondary,
    secondaryContainer = SecondaryContainerWarm,
    onSecondaryContainer = OnSecondaryContainerWarm,
    background = ParchmentSurface,
    onBackground = InkOnSurface,
    surface = ParchmentSurface,
    onSurface = InkOnSurface,
    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = InkVariantOnSurface,
    surfaceContainerLowest = SurfaceContainerWhite,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainerWhite,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = OutlineStone,
    outlineVariant = OutlineVariantWarm,
    error = ErrorCrimson,
    onError = OnErrorWhite,
    errorContainer = ErrorContainerSoft,
    onErrorContainer = OnErrorContainerDeep
)

val IstoryaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IstoryaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IstoryaLightColorScheme,
        typography = IstoryaTypography,
        shapes = IstoryaShapes,
        content = content
    )
}
