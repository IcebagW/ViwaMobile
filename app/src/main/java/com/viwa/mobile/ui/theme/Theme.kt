package com.viwa.mobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

val ViwaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = PinkPrimary,
    onPrimary = PinkSurface,
    primaryContainer = PinkLight,
    secondary = DarkPurple,
    onSecondary = PinkSurface,
    background = PinkBackground,
    surface = PinkSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = PinkGradientStart
)

@Composable
fun ViwaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = ViwaTypography,
        shapes = ViwaShapes,
        content = content
    )
}
