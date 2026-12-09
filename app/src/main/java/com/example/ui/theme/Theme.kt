package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FunRushColorScheme = darkColorScheme(
    primary = RushGold,
    onPrimary = RushIndigoDark,
    primaryContainer = RushGoldDark,
    onPrimaryContainer = RushTextPrimary,
    secondary = RushCyan,
    onSecondary = RushIndigoDark,
    secondaryContainer = RushIndigoElevated,
    onSecondaryContainer = RushTextPrimary,
    tertiary = RushPink,
    onTertiary = RushTextPrimary,
    background = RushIndigoDark,
    onBackground = RushTextPrimary,
    surface = RushIndigoSurface,
    onSurface = RushTextPrimary,
    surfaceVariant = RushIndigoCard,
    onSurfaceVariant = RushTextSecondary,
    outline = RushOutline,
    error = RushCrimson,
    onError = RushTextPrimary
)

private val FunRushShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FunRushTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FunRushColorScheme,
        typography = FunRushTypography,
        shapes = FunRushShapes,
        content = content
    )
}
