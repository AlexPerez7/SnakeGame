package com.alexperez.snakegame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object SnakeColors {
    val BackgroundDeep = Color(0xFF060A12)
    val BackgroundMid = Color(0xFF0C1422)
    val Surface = Color(0xFF111A2B)
    val SurfaceElevated = Color(0xFF19253B)
    val BoardTileDark = Color(0xFF0E1726)
    val BoardTileLight = Color(0xFF131F33)
    val Border = Color(0xFF26354D)
    val SnakeHeadLight = Color(0xFF86EFAC)
    val SnakeHead = Color(0xFF4ADE80)
    val SnakeBodyStart = Color(0xFF22C55E)
    val SnakeBodyMid = Color(0xFF10B981)
    val SnakeBodyEnd = Color(0xFF0F766E)
    val SnakeSpineHighlight = Color(0x66BBF7D0)
    val SnakeShadow = Color(0x66020617)
    val SnakeEyeSclera = Color(0xFFF8FAFC)
    val SnakeEyePupil = Color(0xFF070B12)
    val SnakeTongue = Color(0xFFFB7185)
    val FoodCore = Color(0xFFFF4D6D)
    val FoodDeep = Color(0xFFBE123C)
    val FoodHighlight = Color(0xFFFFD6E0)
    val FoodStem = Color(0xFFA16207)
    val FoodLeaf = Color(0xFF4ADE80)
    val Gold = Color(0xFFFACC15)
    val GoldGlow = Color(0x4DFACC15)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val WallSolidBorder = Color(0xFFF43F5E)
    val WallWrapBorder = Color(0xFF34D399)
}

private val DarkColorScheme = darkColorScheme(
    primary = SnakeColors.SnakeBodyStart,
    onPrimary = SnakeColors.BackgroundDeep,
    secondary = SnakeColors.Gold,
    onSecondary = SnakeColors.BackgroundDeep,
    background = SnakeColors.BackgroundDeep,
    onBackground = SnakeColors.TextPrimary,
    surface = SnakeColors.Surface,
    onSurface = SnakeColors.TextPrimary,
    surfaceVariant = SnakeColors.SurfaceElevated,
    onSurfaceVariant = SnakeColors.TextSecondary,
    error = SnakeColors.FoodCore,
    onError = SnakeColors.TextPrimary
)

@Composable
fun SnakeGameTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
