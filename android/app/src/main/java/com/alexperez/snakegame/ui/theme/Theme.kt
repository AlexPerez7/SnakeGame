package com.alexperez.snakegame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object SnakeColors {
    val Background = Color(0xFF0D1117)
    val Surface = Color(0xFF161B22)
    val SurfaceElevated = Color(0xFF1F2733)
    val Border = Color(0xFF2D3748)
    val GridLine = Color(0xFF1A222D)
    val SnakeHead = Color(0xFF4ADE80)
    val SnakeBodyStart = Color(0xFF22C55E)
    val SnakeBodyEnd = Color(0xFF15803D)
    val SnakeEye = Color(0xFF0D1117)
    val Food = Color(0xFFF43F5E)
    val FoodHighlight = Color(0xFFFDA4AF)
    val FoodLeaf = Color(0xFF86EFAC)
    val Gold = Color(0xFFFACC15)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val WallSolidBorder = Color(0xFFF43F5E)
    val WallWrapBorder = Color(0xFF22C55E)
}

private val DarkColorScheme = darkColorScheme(
    primary = SnakeColors.SnakeBodyStart,
    onPrimary = SnakeColors.Background,
    secondary = SnakeColors.Gold,
    onSecondary = SnakeColors.Background,
    background = SnakeColors.Background,
    onBackground = SnakeColors.TextPrimary,
    surface = SnakeColors.Surface,
    onSurface = SnakeColors.TextPrimary,
    surfaceVariant = SnakeColors.SurfaceElevated,
    onSurfaceVariant = SnakeColors.TextSecondary,
    error = SnakeColors.Food,
    onError = SnakeColors.TextPrimary
)

@Composable
fun SnakeGameTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
