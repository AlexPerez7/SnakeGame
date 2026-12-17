package com.alexperez.snakegame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 16-bit retro handheld pixel-art color palette (inspired by dark arcade & GBA/SNES sprites).
 */
object SnakeColors {
    // Console shell & UI chrome
    val ConsoleBg = Color(0xFF0B0F17)
    val ConsolePanel = Color(0xFF141C2B)
    val ConsolePanelLight = Color(0xFF1E293D)
    val PixelBorderDark = Color(0xFF06090F)
    val PixelBorderMid = Color(0xFF2B3B54)
    val PixelBorderHighlight = Color(0xFF475E82)

    // Arena tiles (dark emerald-slate pixel grass)
    val TileDark = Color(0xFF0E1B1E)
    val TileLight = Color(0xFF122326)
    val TileDetailDark = Color(0xFF0A1417)
    val TileDetailLight = Color(0xFF183034)
    val PixelShadow = Color(0x8004090B)

    // 16-bit Snake sprite palette
    val SnakeOutline = Color(0xFF052E16)
    val SnakeDark = Color(0xFF15803D)
    val SnakeMid = Color(0xFF22C55E)
    val SnakeLight = Color(0xFF4ADE80)
    val SnakeHighlight = Color(0xFFBBF7D0)
    val SnakeBelly = Color(0xFF0F766E)
    val SnakeEyeWhite = Color(0xFFF8FAFC)
    val SnakeEyePupil = Color(0xFF090D16)
    val SnakeTongue = Color(0xFFFF4D6D)

    // 16-bit Apple sprite palette
    val AppleOutline = Color(0xFF4C0519)
    val AppleDark = Color(0xFFBE123C)
    val AppleMid = Color(0xFFF43F5E)
    val AppleLight = Color(0xFFFB7185)
    val AppleGlint = Color(0xFFFFF1F2)
    val AppleStem = Color(0xFFB45309)
    val AppleLeaf = Color(0xFF4ADE80)

    // 16-bit Golden Bonus Fruit palette
    val BonusOutline = Color(0xFF451A03)
    val BonusDark = Color(0xFFD97706)
    val BonusMid = Color(0xFFFACC15)
    val BonusLight = Color(0xFFFEF08A)
    val BonusGlint = Color(0xFFFFFFFF)

    // 16-bit Stone Brick Obstacle palette (Labyrinth mode)
    val StoneOutline = Color(0xFF0F172A)
    val StoneDark = Color(0xFF334155)
    val StoneMid = Color(0xFF475569)
    val StoneLight = Color(0xFF94A3B8)

    // Accents & walls
    val Gold = Color(0xFFFACC15)
    val ComboOrange = Color(0xFFFB923C)
    val PortalCyan = Color(0xFF2DD4BF)
    val BrickRed = Color(0xFFE11D48)
    val BrickDark = Color(0xFF881337)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
}

private val DarkColorScheme = darkColorScheme(
    primary = SnakeColors.SnakeMid,
    onPrimary = SnakeColors.ConsoleBg,
    secondary = SnakeColors.Gold,
    onSecondary = SnakeColors.ConsoleBg,
    background = SnakeColors.ConsoleBg,
    onBackground = SnakeColors.TextPrimary,
    surface = SnakeColors.ConsolePanel,
    onSurface = SnakeColors.TextPrimary,
    surfaceVariant = SnakeColors.ConsolePanelLight,
    onSurfaceVariant = SnakeColors.TextSecondary,
    error = SnakeColors.AppleMid,
    onError = SnakeColors.TextPrimary
)

@Composable
fun SnakeGameTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
