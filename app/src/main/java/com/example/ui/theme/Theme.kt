package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SmokefitDarkColorScheme = darkColorScheme(
    primary = TechCyan,
    onPrimary = TechOnCyan,
    primaryContainer = TechCyanContainer,
    onPrimaryContainer = TechOnCyanContainer,
    secondary = TechAmber,
    onSecondary = TechOnAmber,
    secondaryContainer = TechAmberContainer,
    onSecondaryContainer = TechOnAmberContainer,
    tertiary = TechGreen,
    onTertiary = TechOnGreen,
    tertiaryContainer = TechGreenContainer,
    onTertiaryContainer = TechOnGreenContainer,
    error = TechRed,
    onError = TechOnRed,
    errorContainer = TechRedContainer,
    onErrorContainer = TechOnRedContainer,
    background = TechBackground,
    onBackground = TechTextPrimary,
    surface = TechSurface,
    onSurface = TechTextPrimary,
    surfaceVariant = TechSurfaceHigh,
    onSurfaceVariant = TechTextSecondary,
    outline = TechOutline,
    outlineVariant = TechOutlineVariant,
    surfaceContainerLowest = TechBackground,
    surfaceContainerLow = TechSurfaceLow,
    surfaceContainer = TechSurfaceContainer,
    surfaceContainerHigh = TechSurfaceHigh
)

val SmokefitShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SmokefitTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SmokefitDarkColorScheme,
        typography = SmokefitTypography,
        shapes = SmokefitShapes,
        content = content
    )
}
