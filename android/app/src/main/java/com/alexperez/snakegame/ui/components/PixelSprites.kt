package com.alexperez.snakegame.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.ui.theme.SnakeColors

/**
 * Handcrafted 8x8 16-bit pixel-art sprites rendered on a crisp integer-aligned micro-pixel grid.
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

    // Snake head facing RIGHT (left edge x=0 fuses seamlessly with body)
    val HEAD_ALIVE = arrayOf(
        "OOOOOO..",
        "LLHLWPO.",
        "MMMMLMO.",
        "MMMMLMMO",
        "MMMMLMMO",
        "DDDDMDO.",
        "DDMDWPO.",
        "OOOOOO.."
    )

    // Snake head facing RIGHT on Game Over (knocked-out red X eyes)
    val HEAD_DEAD = arrayOf(
        "OOOOOO..",
        "LLHLXTO.",
        "MMMMLMO.",
        "MMMMLMMO",
        "MMMMLMMO",
        "DDDDMDO.",
        "DDMDXTO.",
        "OOOOOO.."
    )

    // Straight horizontal body segment (subtle diagonal scale highlight + belly shade)
    val BODY_HORIZONTAL = arrayOf(
        "OOOOOOOO",
        "LLHLLLLL",
        "MMHMMMMM",
        "MMMLMMMM",
        "MMMMMLMM",
        "DDDDDDDD",
        "DDBDDDDD",
        "OOOOOOOO"
    )

    // Alternating straight segment for organic scale pattern
    val BODY_HORIZONTAL_ALT = arrayOf(
        "OOOOOOOO",
        "LLLLLHLL",
        "MMMMMHMM",
        "MMMMMLMM",
        "MMMLMMMM",
        "DDDDDDDD",
        "DDDDDBDD",
        "OOOOOOOO"
    )

    // Corner connecting LEFT edge (x=0) and DOWN edge (y=7)
    val CORNER_LEFT_DOWN = arrayOf(
        "OOOOOO..",
        "LLHLLLO.",
        "MMHMMMMO",
        "MMMMMMMO",
        "MMMMMDDO",
        "DDDDDDDO",
        "DDBDDDDO",
        "OLMMMMDO"
    )

    // Tapered pixel tail pointing LEFT (right edge x=7 fuses with body)
    val TAIL_POINTING_LEFT = arrayOf(
        "....OOOO",
        "..OOLLLL",
        ".OOMHMMM",
        "OOMMMMMM",
        "OODDDDDD",
        ".OODDBDD",
        "..OODDDD",
        "....OOOO"
    )

    fun colorForPixel(code: Char): Color? = when (code) {
        '.' -> null
        // Snake palette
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
        // Apple palette
        'R' -> SnakeColors.AppleMid
        'S' -> SnakeColors.AppleStem
        'G' -> SnakeColors.AppleLeaf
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

    /**
     * Draws an 8x8 pixel matrix with rotation (0 = 0°, 1 = 90° CW, 2 = 180°, 3 = 270° CW)
     * and optional horizontal flip.
     */
    fun DrawScope.drawSprite(
        sprite: Array<String>,
        originX: Float,
        originY: Float,
        cellSize: Float,
        rotationQuarterTurns: Int = 0,
        flipX: Boolean = false,
        colorMapper: (Char) -> Color? = ::colorForPixel,
        shadowOnly: Boolean = false
    ) {
        val px = cellSize / SPRITE_SIZE
        val overlap = 0.5f // Prevents sub-pixel seam lines between adjacent pixel blocks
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

                val fx = if (flipX) (SPRITE_SIZE - 1 - sx) else sx
                val (dx, dy) = when (turns) {
                    1 -> (SPRITE_SIZE - 1 - sy) to fx
                    2 -> (SPRITE_SIZE - 1 - fx) to (SPRITE_SIZE - 1 - sy)
                    3 -> sy to (SPRITE_SIZE - 1 - fx)
                    else -> fx to sy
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
