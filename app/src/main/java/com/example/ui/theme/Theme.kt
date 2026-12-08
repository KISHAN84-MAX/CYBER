package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberBlue,
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0xFF0A344D),
    onPrimaryContainer = Color(0xFFB8F3FF),
    secondary = CyberPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2C1D56),
    onSecondaryContainer = Color(0xFFE9DDFF),
    tertiary = ElectricBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF122C59),
    onTertiaryContainer = Color(0xFFD6E3FF),
    background = CyberNavyBg,
    onBackground = CyberOnDark,
    surface = CyberNavySurface,
    onSurface = CyberOnDark,
    surfaceVariant = CyberNavySurfaceVariant,
    onSurfaceVariant = CyberOnDarkMuted,
    surfaceContainerLow = CyberNavySurface,
    surfaceContainer = CyberNavySurfaceVariant,
    surfaceContainerHigh = CyberNavySurfaceHigh,
    outline = CyberOutlineDark,
    error = CyberDangerRed,
    onError = Color.White,
    errorContainer = Color(0xFF4C1118),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val CyberLightColorScheme = lightColorScheme(
    primary = CyberLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EFFF),
    onPrimaryContainer = Color(0xFF001E2F),
    secondary = CyberLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE4FF),
    onSecondaryContainer = Color(0xFF21005E),
    tertiary = CyberLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDBE6FF),
    onTertiaryContainer = Color(0xFF001B3E),
    background = CyberLightBg,
    onBackground = CyberOnLight,
    surface = CyberLightSurface,
    onSurface = CyberOnLight,
    surfaceVariant = CyberLightSurfaceVariant,
    onSurfaceVariant = CyberOnLightMuted,
    surfaceContainerLow = CyberLightSurface,
    surfaceContainer = CyberLightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFD9E5F7),
    outline = CyberOutlineLight,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val CyberShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CyberSafetyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CyberDarkColorScheme else CyberLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CyberTypography,
        shapes = CyberShapes,
        content = content
    )
}
