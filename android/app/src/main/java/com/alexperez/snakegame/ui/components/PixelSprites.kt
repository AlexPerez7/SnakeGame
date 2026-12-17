package com.alexperez.snakegame.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.ui.theme.SnakeColors

/**
 * Handcrafted 8x8 16-bit pixel-art sprites rendered on a crisp micro-pixel grid.
 * All snake connecting edges share the symmetric profile (O, D, M, L, L, M, D, O)
 * so straight segments, corners, head, and tail fuse seamlessly in every orientation.
 */
object PixelSprites {
    const val SPRITE_SIZE = 8

    // Classic 16-bit shaded apple with stem & leaf
    val APPLE = arrayOf(
        "....GG..",
        "...SG...",
        "..OORRO.",
        ".ORLLRRO",
        ".ORLWRRO",
        ".ORRRRDO",
        "..ORRDO.",
        "...OOO.."
    )

    // Timed 16-bit Golden Bonus Star-Fruit (+3x combo points)
    val GOLDEN_FRUIT = arrayOf(
        "...GG...",
        "..OOOO..",
        ".OLLLLOO",
        "OLWLLMYO",
        "OLLMMYDO",
        ".OMMMDO.",
        "..ODDO..",
        "...OO..."
    )

    // Classic 16-bit dungeon beveled stone brick block for Labyrinth obstacles
    val STONE_BRICK = arrayOf(
        "OOOOOOOO",
        "OLLLLLLO",
        "OLMMMDDO",
        "OMMMMDDO",
        "OOOOOOOD",
        "OLMMDLLO",
        "OMMDDDMO",
        "OOOOOOOO"
    )

    // Snake head facing RIGHT (left edge x=0 is O,D,M,L,L,M,D,O; 2x2 eyes with 1x1 forward pupils)
    val HEAD_ALIVE = arrayOf(
        "OOOOOO..",
        "DDDWWO..",
        "MMMWPMO.",
        "LLLLHMLO",
        "LLLLHMLO",
        "MMMWPMO.",
        "DDDWWO..",
        "OOOOOO.."
    )

    // Snake head facing RIGHT on Game Over (knocked-out red X eyes)
    val HEAD_DEAD = arrayOf(
        "OOOOOO..",
        "DDDXTO..",
        "MMMTXMO.",
        "LLLLHMLO",
        "LLLLHMLO",
        "MMMTXMO.",
        "DDDXTO..",
        "OOOOOO.."
    )

    // Straight horizontal body segment (symmetric cylindrical spine highlight)
    val BODY_HORIZONTAL = arrayOf(
        "OOOOOOOO",
        "DDDDDDDD",
        "MMHMMMMM",
        "LLLLHLLL",
        "LLLLHLLL",
        "MMHMMMMM",
        "DDDDDDDD",
        "OOOOOOOO"
    )

    // Alternating straight segment for subtle scale rhythm (world-space anchored)
    val BODY_HORIZONTAL_ALT = arrayOf(
        "OOOOOOOO",
        "DDDDDDDD",
        "MMMMMHMM",
        "LLHLLLLL",
        "LLHLLLLL",
        "MMMMMHMM",
        "DDDDDDDD",
        "OOOOOOOO"
    )

    // Corner connecting LEFT edge (x=0) and DOWN edge (y=7), both edges O,D,M,L,L,M,D,O
    val CORNER_LEFT_DOWN = arrayOf(
        "OOOOOO..",
        "DDDDDDO.",
        "MMMMMMDO",
        "LLLLLMDO",
        "LLLLLMDO",
        "MMMLLMDO",
        "DDMLLMDO",
        "ODMLLMDO"
    )

    // Tapered pixel tail pointing LEFT (right edge x=7 is O,D,M,L,L,M,D,O)
    val TAIL_POINTING_LEFT = arrayOf(
        "....OOOO",
        "..OODDDD",
        ".OOMMMMM",
        "OOLLLLLL",
        "OOLLLLLL",
        ".OOMMMMM",
        "..OODDDD",
        "....OOOO"
    )

    // 6-pixel interior profile (D, M, L, L, M, D) used to keep corner joints open under a turning head
    val EDGE_INTERIOR_COLORS = arrayOf(
        SnakeColors.SnakeDark,
        SnakeColors.SnakeMid,
        SnakeColors.SnakeLight,
        SnakeColors.SnakeLight,
        SnakeColors.SnakeMid,
        SnakeColors.SnakeDark
    )

    fun colorForPixel(code: Char): Color? = when (code) {
        '.' -> null
        'O' -> SnakeColors.SnakeOutline
        'H' -> SnakeColors.SnakeHighlight
        'L' -> SnakeColors.SnakeLight
        'M' -> SnakeColors.SnakeMid
        'D' -> SnakeColors.SnakeDark
        'B' -> SnakeColors.SnakeBelly
        'W' -> SnakeColors.SnakeEyeWhite
        'P' -> SnakeColors.SnakeEyePupil
        'X' -> SnakeColors.AppleMid
        'T' -> SnakeColors.SnakeEyePupil
        else -> null
    }

    fun colorForApplePixel(code: Char): Color? = when (code) {
        '.' -> null
        'O' -> SnakeColors.AppleOutline
        'D' -> SnakeColors.AppleDark
        'R' -> SnakeColors.AppleMid
        'L' -> SnakeColors.AppleLight
        'W' -> SnakeColors.AppleGlint
        'S' -> SnakeColors.AppleStem
        'G' -> SnakeColors.AppleLeaf
        else -> null
    }

    fun colorForBonusPixel(code: Char): Color? = when (code) {
        '.' -> null
        'O' -> SnakeColors.BonusOutline
        'D' -> SnakeColors.BonusDark
        'M', 'Y' -> SnakeColors.BonusMid
        'L' -> SnakeColors.BonusLight
        'W' -> SnakeColors.BonusGlint
        'G' -> SnakeColors.PortalCyan
        else -> null
    }

    fun colorForStonePixel(code: Char): Color? = when (code) {
        '.' -> null
        'O' -> SnakeColors.StoneOutline
        'D' -> SnakeColors.StoneDark
        'M' -> SnakeColors.StoneMid
        'L' -> SnakeColors.StoneLight
        else -> null
    }

    /**
     * Draws an 8x8 pixel matrix with rotation (0 = 0°, 1 = 90° CW, 2 = 180°, 3 = 270° CW).
     */
    fun DrawScope.drawSprite(
        sprite: Array<String>,
        originX: Float,
        originY: Float,
        cellSize: Float,
        rotationQuarterTurns: Int = 0,
        colorMapper: (Char) -> Color? = ::colorForPixel,
        shadowOnly: Boolean = false
    ) {
        val px = cellSize / SPRITE_SIZE
        val overlap = 0.75f
        val turns = Math.floorMod(rotationQuarterTurns, 4)

        for (sy in 0 until SPRITE_SIZE) {
            val row = sprite[sy]
            for (sx in 0 until SPRITE_SIZE) {
                val ch = row[sx]
                val color = if (shadowOnly) {
                    if (ch == '.') null else SnakeColors.PixelShadow
                } else {
                    colorMapper(ch)
                } ?: continue

                val (dx, dy) = when (turns) {
                    1 -> (SPRITE_SIZE - 1 - sy) to sx
                    2 -> (SPRITE_SIZE - 1 - sx) to (SPRITE_SIZE - 1 - sy)
                    3 -> sy to (SPRITE_SIZE - 1 - sx)
                    else -> sx to sy
                }

                drawRect(
                    color = color,
                    topLeft = Offset(originX + dx * px, originY + dy * px),
                    size = Size(px + overlap, px + overlap)
                )
            }
        }
    }

    fun rotationForDirection(direction: Direction): Int = when (direction) {
        Direction.RIGHT -> 0
        Direction.DOWN -> 1
        Direction.LEFT -> 2
        Direction.UP -> 3
    }
}
