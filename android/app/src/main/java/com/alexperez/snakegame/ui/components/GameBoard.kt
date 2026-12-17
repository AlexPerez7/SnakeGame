package com.alexperez.snakegame.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.game.GameStatus
import com.alexperez.snakegame.game.GridPoint
import com.alexperez.snakegame.game.SnakeGameState
import com.alexperez.snakegame.ui.components.PixelSprites.drawSprite
import com.alexperez.snakegame.ui.theme.SnakeColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

private class PixelParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val sizeInMicroPx: Float,
    var life: Float = 1f
)

/**
 * Synchronous frame-clock tracker read directly inside Canvas draw.
 * Eliminates the 1-frame Compose LaunchedEffect race that caused head jump/flicker on ticks,
 * and keeps pause/resume transitions completely jump-free.
 */
private class BoardAnimClock {
    var trackedTick: Long = -1L
    var tickStartNanos: Long = 0L
    var baseInterp: Float = 1f
    var lastInterp: Float = 1f
    var wasPaused: Boolean = false
    var gameOverFlash: Float = 0f
    var clockSec: Float = 0f
    val particles = mutableListOf<PixelParticle>()

    fun syncAndComputeInterp(state: SnakeGameState, frameNanos: Long): Float {
        if (state.status == GameStatus.PAUSED) {
            wasPaused = true
            return lastInterp
        }

        if (state.status != GameStatus.RUNNING) {
            wasPaused = false
            trackedTick = state.tickCount
            tickStartNanos = frameNanos
            baseInterp = 1f
            lastInterp = 1f
            return 1f
        }

        if (trackedTick != state.tickCount) {
            trackedTick = state.tickCount
            tickStartNanos = frameNanos
            baseInterp = 0f
            wasPaused = false
        } else if (wasPaused) {
            // Smoothly resume from where pause froze instead of snapping.
            tickStartNanos = frameNanos
            baseInterp = lastInterp
            wasPaused = false
        }

        val delayNanos = (state.tickDelayMs.coerceAtLeast(1L)) * 1_000_000f
        val elapsedNanos = (frameNanos - tickStartNanos).coerceAtLeast(0L).toFloat()
        val interp = (baseInterp + elapsedNanos / delayNanos).coerceIn(0f, 1f)
        lastInterp = interp
        return interp
    }
}

@Composable
fun GameBoard(
    state: SnakeGameState,
    onSwipeDirection: (Direction) -> Unit,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val frameAccent = if (state.wrapWalls) SnakeColors.PortalCyan else SnakeColors.BrickRed
    val animClock = remember { BoardAnimClock() }

    // Single Choreographer VSYNC clock — read only inside Canvas draw to avoid recomposition overhead.
    var frameNanos by remember { mutableLongStateOf(0L) }
    var shakeOffsetX by remember { mutableFloatStateOf(0f) }
    var lastParticleTick by remember { mutableLongStateOf(-1L) }

    // Spawn pixel burst crumbs when an apple is eaten.
    LaunchedEffect(state.tickCount, state.lastEatenFood) {
        if (state.tickCount != lastParticleTick) {
            lastParticleTick = state.tickCount
            state.lastEatenFood?.let { eaten ->
                val palette = listOf(
                    SnakeColors.AppleMid,
                    SnakeColors.AppleLight,
                    SnakeColors.Gold,
                    SnakeColors.SnakeLight
                )
                repeat(16) { idx ->
                    val angle = (idx * (2.0 * PI / 16.0)) + Random.nextDouble(-0.22, 0.22)
                    val speed = Random.nextFloat() * 3.4f + 1.6f
                    animClock.particles.add(
                        PixelParticle(
                            x = eaten.x + 0.5f,
                            y = eaten.y + 0.5f,
                            vx = (cos(angle) * speed).toFloat(),
                            vy = (sin(angle) * speed).toFloat(),
                            color = palette[idx % palette.size],
                            sizeInMicroPx = if (idx % 3 == 0) 2.2f else 1.5f
                        )
                    )
                }
            }
        }
    }

    // Crisp retro screen shake on collision.
    LaunchedEffect(state.status) {
        if (state.status == GameStatus.GAME_OVER) {
            animClock.gameOverFlash = 0.5f
            val shakeFrames = listOf(10f, -10f, 6f, -6f, 3f, -3f, 0f)
            for (offset in shakeFrames) {
                shakeOffsetX = offset
                kotlinx.coroutines.delay(30L)
            }
        } else {
            shakeOffsetX = 0f
            animClock.gameOverFlash = 0f
        }
    }

    // Permanent VSYNC frame loop (never restarts on speed changes or food eats).
    LaunchedEffect(Unit) {
        var prevNanos = withFrameNanos { it }
        frameNanos = prevNanos
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            prevNanos = now
            animClock.clockSec += dt

            if (animClock.gameOverFlash > 0f) {
                animClock.gameOverFlash = (animClock.gameOverFlash - dt * 1.5f).coerceAtLeast(0f)
            }

            val iter = animClock.particles.iterator()
            while (iter.hasNext()) {
                val p = iter.next()
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vx *= (1f - 3.0f * dt).coerceAtLeast(0f)
                p.vy *= (1f - 3.0f * dt).coerceAtLeast(0f)
                p.life -= dt * 2.2f
                if (p.life <= 0f) iter.remove()
            }

            frameNanos = now
        }
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val cellSide = minOf(
            maxWidth / state.gridWidth,
            maxHeight / state.gridHeight
        )
        val boardWidth = cellSide * state.gridWidth
        val boardHeight = cellSide * state.gridHeight

        // Outer retro double-bevel pixel frame
        Box(
            modifier = Modifier
                .size(width = boardWidth + 8.dp, height = boardHeight + 8.dp)
                .graphicsLayer { translationX = shakeOffsetX }
                .background(SnakeColors.PixelBorderDark)
                .border(2.dp, frameAccent)
                .padding(4.dp)
                .background(SnakeColors.TileDark)
                .pointerInput(Unit) {
                    var accumulatedX = 0f
                    var accumulatedY = 0f
                    val thresholdPx = 28.dp.toPx()

                    detectDragGestures(
                        onDragStart = {
                            accumulatedX = 0f
                            accumulatedY = 0f
                        },
                        onDragEnd = {
                            accumulatedX = 0f
                            accumulatedY = 0f
                        },
                        onDragCancel = {
                            accumulatedX = 0f
                            accumulatedY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            accumulatedX += dragAmount.x
                            accumulatedY += dragAmount.y

                            if (abs(accumulatedX) >= thresholdPx || abs(accumulatedY) >= thresholdPx) {
                                val dir = if (abs(accumulatedX) > abs(accumulatedY)) {
                                    if (accumulatedX > 0f) Direction.RIGHT else Direction.LEFT
                                } else {
                                    if (accumulatedY > 0f) Direction.DOWN else Direction.UP
                                }
                                onSwipeDirection(dir)
                                accumulatedX = 0f
                                accumulatedY = 0f
                            }
                        }
                    )
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                val nowNanos = frameNanos
                val interp = if (nowNanos > 0L) {
                    animClock.syncAndComputeInterp(state, nowNanos)
                } else {
                    1f
                }
                val clockSec = animClock.clockSec

                val cell = minOf(
                    size.width / state.gridWidth,
                    size.height / state.gridHeight
                )
                val px = cell / PixelSprites.SPRITE_SIZE

                // 1. 16-bit checkerboard pixel turf with subtle grass tufts
                drawPixelArenaFloor(state.gridWidth, state.gridHeight, cell, px)

                // 2. Border visual cues (animated cyan portal pixels vs solid pixel bricks)
                drawPixelBorderOverlay(state.wrapWalls, cell, px, clockSec)

                // 3. Animated 8x8 pixel-art apple with gentle retro bob & sparkle
                state.food?.let { food ->
                    drawPixelApple(food, cell, px, clockSec)
                }

                // 4. 16-bit pixel-art snake (butter-smooth VSYNC motion, zero flicker/gaps)
                if (state.snake.isNotEmpty()) {
                    drawPixelSnake(
                        state = state,
                        interp = interp,
                        cell = cell,
                        px = px,
                        clockSec = clockSec
                    )
                }

                // 5. Square crisp pixel particles
                for (p in animClock.particles) {
                    val alpha = p.life.coerceIn(0f, 1f)
                    val snappedX = floor(p.x * PixelSprites.SPRITE_SIZE) * px
                    val snappedY = floor(p.y * PixelSprites.SPRITE_SIZE) * px
                    val block = px * p.sizeInMicroPx
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(snappedX - block * 0.5f, snappedY - block * 0.5f),
                        size = Size(block, block)
                    )
                }

                // 6. Brief retro hit flash on collision
                if (animClock.gameOverFlash > 0f) {
                    drawRect(color = SnakeColors.AppleMid.copy(alpha = animClock.gameOverFlash * 0.35f))
                }
            }

            AnimatedVisibility(
                visible = state.status != GameStatus.RUNNING,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                PixelBoardOverlay(
                    state = state,
                    onStartOrResume = onStartOrResume,
                    onRestart = onRestart
                )
            }
        }
    }
}

private fun DrawScope.drawPixelArenaFloor(
    gridWidth: Int,
    gridHeight: Int,
    cell: Float,
    px: Float
) {
    for (y in 0 until gridHeight) {
        for (x in 0 until gridWidth) {
            val isLight = (x + y) % 2 == 1
            if (isLight) {
                drawRect(
                    color = SnakeColors.TileLight,
                    topLeft = Offset(x * cell, y * cell),
                    size = Size(cell + 0.5f, cell + 0.5f)
                )
            }
            val hash = (x * 73 + y * 137 + x * y * 17) and 0x1F
            if (hash == 3) {
                val baseX = x * cell
                val baseY = y * cell
                val tuftColor = if (isLight) SnakeColors.TileDetailLight else SnakeColors.TileDetailDark
                drawRect(tuftColor, Offset(baseX + 2f * px, baseY + 5f * px), Size(px, 2f * px))
                drawRect(tuftColor, Offset(baseX + 4f * px, baseY + 4f * px), Size(px, 3f * px))
            } else if (hash == 19) {
                val baseX = x * cell
                val baseY = y * cell
                val pebbleColor = if (isLight) SnakeColors.TileDetailLight else SnakeColors.TileDetailDark
                drawRect(pebbleColor, Offset(baseX + 5f * px, baseY + 6f * px), Size(2f * px, px))
            }
        }
    }
}

private fun DrawScope.drawPixelBorderOverlay(
    wrapWalls: Boolean,
    cell: Float,
    px: Float,
    clockSec: Float
) {
    val thickness = (px * 1.4f).coerceAtLeast(2f)
    if (wrapWalls) {
        val step = cell * 1.5f
        val shift = floor((clockSec * 3.5f) % 8f) * px
        val dash = px * 4f
        val color = SnakeColors.PortalCyan.copy(alpha = 0.45f)

        var x = shift
        while (x < size.width) {
            val w = dash.coerceAtMost(size.width - x)
            drawRect(color, Offset(x, 0f), Size(w, thickness))
            drawRect(color, Offset(x, size.height - thickness), Size(w, thickness))
            x += step
        }
        var y = shift
        while (y < size.height) {
            val h = dash.coerceAtMost(size.height - y)
            drawRect(color, Offset(0f, y), Size(thickness, h))
            drawRect(color, Offset(size.width - thickness, y), Size(thickness, h))
            y += step
        }
    } else {
        val brick = px * 4f
        var x = 0f
        var alt = false
        while (x < size.width) {
            val w = brick.coerceAtMost(size.width - x)
            val c = if (alt) SnakeColors.BrickRed else SnakeColors.BrickDark
            drawRect(c, Offset(x, 0f), Size(w, thickness))
            drawRect(c, Offset(x, size.height - thickness), Size(w, thickness))
            x += brick
            alt = !alt
        }
        var y = 0f
        alt = false
        while (y < size.height) {
            val h = brick.coerceAtMost(size.height - y)
            val c = if (alt) SnakeColors.BrickRed else SnakeColors.BrickDark
            drawRect(c, Offset(0f, y), Size(thickness, h))
            drawRect(c, Offset(size.width - thickness, y), Size(thickness, h))
            y += brick
            alt = !alt
        }
    }
}

private fun DrawScope.drawPixelApple(
    food: GridPoint,
    cell: Float,
    px: Float,
    clockSec: Float
) {
    // Calm 2-frame retro pixel bobbing
    val bobFrame = if (sin(clockSec * 3.2f) >= 0f) -0.4f else 0.4f
    val ox = food.x * cell
    val oy = food.y * cell + bobFrame * px

    // Grounded pixel shadow under apple
    drawRect(
        color = SnakeColors.PixelShadow,
        topLeft = Offset(food.x * cell + 2f * px, food.y * cell + 6.8f * px),
        size = Size(4f * px, 1.2f * px)
    )

    drawSprite(
        sprite = PixelSprites.APPLE,
        originX = ox,
        originY = oy,
        cellSize = cell,
        colorMapper = PixelSprites::colorForApplePixel
    )

    // Periodic 16-bit pixel sparkle '+' in corner of apple
    val sparklePhase = (clockSec * 3.0f) % 4.5f
    if (sparklePhase < 1.0f) {
        val sx = ox + 6f * px
        val sy = oy + 1f * px
        drawRect(SnakeColors.Gold, Offset(sx, sy - px * 0.6f), Size(px * 0.9f, px * 2.1f))
        drawRect(SnakeColors.Gold, Offset(sx - px * 0.6f, sy), Size(px * 2.1f, px * 0.9f))
    }
}

private fun DrawScope.drawPixelSnake(
    state: SnakeGameState,
    interp: Float,
    cell: Float,
    px: Float,
    clockSec: Float
) {
    val snake = state.snake
    val count = snake.size
    val shadowShiftX = px
    val shadowShiftY = px
    val t = interp.coerceIn(0f, 1f)
    val grewThisTick = state.previousSnake.isNotEmpty() && snake.size > state.previousSnake.size

    val head = snake.first()
    val prevHead = state.previousSnake.firstOrNull() ?: head
    val headMoved = head != prevHead
    val headMovedAdjacent = abs(head.x - prevHead.x) + abs(head.y - prevHead.y) == 1
    val headWrapped = headMoved && !headMovedAdjacent
    val headMoveDir = if (headMoved) {
        directionBetween(prevHead, head, state.gridWidth, state.gridHeight)
    } else {
        state.direction
    }

    // Primary head position (and dual portal ghost when wrapping across screen edges)
    val headPrimaryX = when {
        headMovedAdjacent -> (prevHead.x + (head.x - prevHead.x) * t) * cell
        headWrapped -> (head.x - headMoveDir.dx * (1f - t)) * cell
        else -> head.x * cell
    }
    val headPrimaryY = when {
        headMovedAdjacent -> (prevHead.y + (head.y - prevHead.y) * t) * cell
        headWrapped -> (head.y - headMoveDir.dy * (1f - t)) * cell
        else -> head.y * cell
    }
    val headExitGhostX = (prevHead.x + headMoveDir.dx * t) * cell
    val headExitGhostY = (prevHead.y + headMoveDir.dy * t) * cell

    val tail = snake.last()
    val prevTail = if (!grewThisTick) state.previousSnake.lastOrNull() ?: tail else tail
    val tailMoved = count > 1 && !grewThisTick && tail != prevTail
    val tailMovedAdjacent = tailMoved && abs(tail.x - prevTail.x) + abs(tail.y - prevTail.y) == 1
    val tailWrapped = tailMoved && !tailMovedAdjacent

    val tailMoveDir = if (tailMoved) {
        directionBetween(prevTail, tail, state.gridWidth, state.gridHeight)
    } else if (count > 1) {
        directionBetween(tail, snake[count - 2], state.gridWidth, state.gridHeight)
    } else {
        state.direction
    }
    val tailToAheadDir = if (count > 1) {
        directionBetween(tail, snake[count - 2], state.gridWidth, state.gridHeight)
    } else {
        state.direction
    }
    val tailOriginX = when {
        tailMovedAdjacent -> (prevTail.x + (tail.x - prevTail.x) * t) * cell
        tailWrapped -> (tail.x - tailMoveDir.dx * (1f - t)) * cell
        else -> tail.x * cell
    }
    val tailOriginY = when {
        tailMovedAdjacent -> (prevTail.y + (tail.y - prevTail.y) * t) * cell
        tailWrapped -> (tail.y - tailMoveDir.dy * (1f - t)) * cell
        else -> tail.y * cell
    }
    val tailExitGhostX = (prevTail.x + tailMoveDir.dx * t) * cell
    val tailExitGhostY = (prevTail.y + tailMoveDir.dy * t) * cell

    val tailRot = PixelSprites.rotationForDirection(tailMoveDir)
    val tailIsCornerTransition = tailMoved && tailMoveDir != tailToAheadDir

    val isGameOver = state.status == GameStatus.GAME_OVER
    val headSprite = if (isGameOver) PixelSprites.HEAD_DEAD else PixelSprites.HEAD_ALIVE
    val headRot = PixelSprites.rotationForDirection(state.direction)

    // Detect if neck (snake[1]) is a corner while the head is turning out of it.
    val neckCornerTailDir: Direction? = if (count >= 3 && headMoved && t < 0.99f) {
        val neck = snake[1]
        val neckToHead = directionBetween(neck, snake[0], state.gridWidth, state.gridHeight)
        val neckToTail = directionBetween(neck, snake[2], state.gridWidth, state.gridHeight)
        if (!neckToHead.isOpposite(neckToTail)) neckToTail else null
    } else {
        null
    }

    // Calm retro tongue timing (flicks out gently for 0.35s every 2.4s, or when near food).
    val foodDist = state.food?.let { abs(it.x - head.x) + abs(it.y - head.y) } ?: 99
    val showTongue = !isGameOver && (foodDist <= 3 || (clockSec % 2.4f) < 0.35f)
    val tongueLenPx = if (foodDist <= 3) 3 else 2

    fun renderSnakePass(shadowOnly: Boolean) {
        val sx = if (shadowOnly) shadowShiftX else 0f
        val sy = if (shadowOnly) shadowShiftY else 0f

        // 1. Tail + seamless bridge across cell `tail`
        if (count > 1) {
            if (tailMoved && t < 1f) {
                if (tailIsCornerTransition) {
                    drawSprite(
                        sprite = PixelSprites.TAIL_POINTING_LEFT,
                        originX = tailOriginX + sx,
                        originY = tailOriginY + sy,
                        cellSize = cell,
                        rotationQuarterTurns = tailRot,
                        shadowOnly = shadowOnly
                    )
                    if (tailWrapped) {
                        drawSprite(
                            sprite = PixelSprites.TAIL_POINTING_LEFT,
                            originX = tailExitGhostX + sx,
                            originY = tailExitGhostY + sy,
                            cellSize = cell,
                            rotationQuarterTurns = tailRot,
                            shadowOnly = shadowOnly
                        )
                    }
                    drawBodyTile(
                        towardHead = tailToAheadDir,
                        towardTail = oppositeOf(tailMoveDir),
                        originX = tail.x * cell + sx,
                        originY = tail.y * cell + sy,
                        cell = cell,
                        altScale = ((tail.x + tail.y) and 1) == 1,
                        shadowOnly = shadowOnly
                    )
                } else {
                    val tx = tail.x * cell + sx
                    val ty = tail.y * cell + sy
                    val cut = t * cell
                    val clipLeft = if (tailMoveDir == Direction.RIGHT) (tx + cut - 1f).coerceAtLeast(tx) else tx
                    val clipTop = if (tailMoveDir == Direction.DOWN) (ty + cut - 1f).coerceAtLeast(ty) else ty
                    val clipRight = if (tailMoveDir == Direction.LEFT) (tx + cell - cut + 1f).coerceAtMost(tx + cell) else tx + cell
                    val clipBottom = if (tailMoveDir == Direction.UP) (ty + cell - cut + 1f).coerceAtMost(ty + cell) else ty + cell

                    if (clipRight > clipLeft && clipBottom > clipTop) {
                        clipRect(clipLeft, clipTop, clipRight, clipBottom) {
                            drawBodyTile(
                                towardHead = tailToAheadDir,
                                towardTail = oppositeOf(tailMoveDir),
                                originX = tx,
                                originY = ty,
                                cell = cell,
                                altScale = ((tail.x + tail.y) and 1) == 1,
                                shadowOnly = shadowOnly
                            )
                        }
                    }
                    drawSprite(
                        sprite = PixelSprites.TAIL_POINTING_LEFT,
                        originX = tailOriginX + sx,
                        originY = tailOriginY + sy,
                        cellSize = cell,
                        rotationQuarterTurns = tailRot,
                        shadowOnly = shadowOnly
                    )
                    if (tailWrapped) {
                        drawSprite(
                            sprite = PixelSprites.TAIL_POINTING_LEFT,
                            originX = tailExitGhostX + sx,
                            originY = tailExitGhostY + sy,
                            cellSize = cell,
                            rotationQuarterTurns = tailRot,
                            shadowOnly = shadowOnly
                        )
                    }
                }
            } else {
                drawSprite(
                    sprite = PixelSprites.TAIL_POINTING_LEFT,
                    originX = tailOriginX + sx,
                    originY = tailOriginY + sy,
                    cellSize = cell,
                    rotationQuarterTurns = tailRot,
                    shadowOnly = shadowOnly
                )
            }
        }

        // 2. Body segments (index 1 .. count - 2) with world-space anchored scale parity (zero strobe)
        for (i in count - 2 downTo 1) {
            val curr = snake[i]
            val towardHead = directionBetween(curr, snake[i - 1], state.gridWidth, state.gridHeight)
            val towardTail = directionBetween(curr, snake[i + 1], state.gridWidth, state.gridHeight)

            drawBodyTile(
                towardHead = towardHead,
                towardTail = towardTail,
                originX = curr.x * cell + sx,
                originY = curr.y * cell + sy,
                cell = cell,
                altScale = ((curr.x + curr.y) and 1) == 1,
                shadowOnly = shadowOnly
            )
        }

        // 3. Animated forked pixel tongue (foreground pass only)
        if (!shadowOnly && showTongue) {
            drawPixelTongue(
                headOriginX = headPrimaryX,
                headOriginY = headPrimaryY,
                direction = state.direction,
                px = px,
                lengthPx = tongueLenPx
            )
            if (headWrapped && t < 1f) {
                drawPixelTongue(
                    headOriginX = headExitGhostX,
                    headOriginY = headExitGhostY,
                    direction = state.direction,
                    px = px,
                    lengthPx = tongueLenPx
                )
            }
        }

        // 4. Sculpted 8x8 pixel-art head (+ portal exit ghost when wrapping)
        drawSprite(
            sprite = headSprite,
            originX = headPrimaryX + sx,
            originY = headPrimaryY + sy,
            cellSize = cell,
            rotationQuarterTurns = headRot,
            shadowOnly = shadowOnly
        )
        if (headWrapped && t < 1f) {
            drawSprite(
                sprite = headSprite,
                originX = headExitGhostX + sx,
                originY = headExitGhostY + sy,
                cellSize = cell,
                rotationQuarterTurns = headRot,
                shadowOnly = shadowOnly
            )
        }

        // 5. Keep corner entrance seam open on the 1px outer border when head is turning out of snake[1]
        if (!shadowOnly && neckCornerTailDir != null) {
            val neck = snake[1]
            drawCornerSeamBridge(
                cellOriginX = neck.x * cell,
                cellOriginY = neck.y * cell,
                openSide = neckCornerTailDir,
                px = px
            )
        }
    }

    // Pass 1: all shadows underneath; Pass 2: all crisp foreground snake sprites on top.
    renderSnakePass(shadowOnly = true)
    renderSnakePass(shadowOnly = false)
}

/**
 * Draws the 1-micro-pixel interior profile (D,M,L,L,M,D) along the connecting side of a neck corner
 * so the turning head's outer dark outline never draws a temporary vertical/horizontal bar across the bend.
 */
private fun DrawScope.drawCornerSeamBridge(
    cellOriginX: Float,
    cellOriginY: Float,
    openSide: Direction,
    px: Float
) {
    val colors = PixelSprites.EDGE_INTERIOR_COLORS
    val overlap = 0.75f
    for (idx in 0 until 6) {
        val c = colors[idx]
        val offset = (idx + 1) * px
        val topLeft = when (openSide) {
            Direction.LEFT -> Offset(cellOriginX, cellOriginY + offset)
            Direction.RIGHT -> Offset(cellOriginX + 7f * px, cellOriginY + offset)
            Direction.UP -> Offset(cellOriginX + offset, cellOriginY)
            Direction.DOWN -> Offset(cellOriginX + offset, cellOriginY + 7f * px)
        }
        drawRect(
            color = c,
            topLeft = topLeft,
            size = Size(px + overlap, px + overlap)
        )
    }
}

private fun oppositeOf(dir: Direction): Direction = when (dir) {
    Direction.UP -> Direction.DOWN
    Direction.DOWN -> Direction.UP
    Direction.LEFT -> Direction.RIGHT
    Direction.RIGHT -> Direction.LEFT
}

private fun DrawScope.drawBodyTile(
    towardHead: Direction,
    towardTail: Direction,
    originX: Float,
    originY: Float,
    cell: Float,
    altScale: Boolean,
    shadowOnly: Boolean
) {
    val sprite: Array<String>
    val rotation: Int

    if (towardHead.isOpposite(towardTail)) {
        sprite = if (altScale) PixelSprites.BODY_HORIZONTAL_ALT else PixelSprites.BODY_HORIZONTAL
        rotation = if (towardHead == Direction.LEFT || towardHead == Direction.RIGHT) 0 else 1
    } else {
        sprite = PixelSprites.CORNER_LEFT_DOWN
        val pair = setOf(towardHead, towardTail)
        rotation = when {
            pair == setOf(Direction.LEFT, Direction.DOWN) -> 0
            pair == setOf(Direction.LEFT, Direction.UP) -> 1
            pair == setOf(Direction.RIGHT, Direction.UP) -> 2
            else -> 3
        }
    }

    drawSprite(
        sprite = sprite,
        originX = originX,
        originY = originY,
        cellSize = cell,
        rotationQuarterTurns = rotation,
        shadowOnly = shadowOnly
    )
}

private fun DrawScope.drawPixelTongue(
    headOriginX: Float,
    headOriginY: Float,
    direction: Direction,
    px: Float,
    lengthPx: Int
) {
    val c = SnakeColors.SnakeTongue
    when (direction) {
        Direction.RIGHT -> {
            drawRect(c, Offset(headOriginX + 8f * px, headOriginY + 3.5f * px), Size(lengthPx * px, px))
            drawRect(c, Offset(headOriginX + (8f + lengthPx) * px, headOriginY + 2.5f * px), Size(px, px))
            drawRect(c, Offset(headOriginX + (8f + lengthPx) * px, headOriginY + 4.5f * px), Size(px, px))
        }
        Direction.LEFT -> {
            drawRect(c, Offset(headOriginX - lengthPx * px, headOriginY + 3.5f * px), Size(lengthPx * px, px))
            drawRect(c, Offset(headOriginX - (lengthPx + 1) * px, headOriginY + 2.5f * px), Size(px, px))
            drawRect(c, Offset(headOriginX - (lengthPx + 1) * px, headOriginY + 4.5f * px), Size(px, px))
        }
        Direction.DOWN -> {
            drawRect(c, Offset(headOriginX + 3.5f * px, headOriginY + 8f * px), Size(px, lengthPx * px))
            drawRect(c, Offset(headOriginX + 2.5f * px, headOriginY + (8f + lengthPx) * px), Size(px, px))
            drawRect(c, Offset(headOriginX + 4.5f * px, headOriginY + (8f + lengthPx) * px), Size(px, px))
        }
        Direction.UP -> {
            drawRect(c, Offset(headOriginX + 3.5f * px, headOriginY - lengthPx * px), Size(px, lengthPx * px))
            drawRect(c, Offset(headOriginX + 2.5f * px, headOriginY - (lengthPx + 1) * px), Size(px, px))
            drawRect(c, Offset(headOriginX + 4.5f * px, headOriginY - (lengthPx + 1) * px), Size(px, px))
        }
    }
}

private fun directionBetween(
    from: GridPoint,
    to: GridPoint,
    gridWidth: Int,
    gridHeight: Int
): Direction {
    var dx = to.x - from.x
    var dy = to.y - from.y
    if (dx > 1) dx -= gridWidth
    if (dx < -1) dx += gridWidth
    if (dy > 1) dy -= gridHeight
    if (dy < -1) dy += gridHeight

    return when {
        dx > 0 -> Direction.RIGHT
        dx < 0 -> Direction.LEFT
        dy > 0 -> Direction.DOWN
        else -> Direction.UP
    }
}

@Composable
private fun PixelBoardOverlay(
    state: SnakeGameState,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC806090F))
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .background(SnakeColors.ConsolePanel)
                .border(2.dp, SnakeColors.PixelBorderHighlight)
                .padding(3.dp)
                .border(2.dp, SnakeColors.PixelBorderDark)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (state.status) {
                GameStatus.READY -> {
                    Text(
                        text = "SNAKE",
                        color = SnakeColors.SnakeLight,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 6.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "16-BIT EDITION",
                        color = SnakeColors.Gold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "DESLIZA O USA EL PAD",
                        color = SnakeColors.TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onStartOrResume,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SnakeColors.SnakeMid,
                            contentColor = SnakeColors.ConsoleBg
                        ),
                        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 10.dp),
                        modifier = Modifier.border(2.dp, SnakeColors.SnakeHighlight)
                    ) {
                        Text(
                            text = "▶ JUGAR",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                    }
                }

                GameStatus.PAUSED -> {
                    Text(
                        text = "PAUSA",
                        color = SnakeColors.TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onStartOrResume,
                            shape = RectangleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SnakeColors.SnakeMid,
                                contentColor = SnakeColors.ConsoleBg
                            ),
                            modifier = Modifier.border(2.dp, SnakeColors.SnakeHighlight)
                        ) {
                            Text(
                                "SEGUIR",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        OutlinedButton(
                            onClick = onRestart,
                            shape = RectangleShape,
                            modifier = Modifier.border(2.dp, SnakeColors.PixelBorderHighlight)
                        ) {
                            Text(
                                "REINICIAR",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = SnakeColors.TextPrimary
                            )
                        }
                    }
                }

                GameStatus.GAME_OVER, GameStatus.WON -> {
                    val isWin = state.status == GameStatus.WON
                    Text(
                        text = if (isWin) "¡VICTORIA!" else "GAME OVER",
                        color = if (isWin) SnakeColors.Gold else SnakeColors.AppleMid,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "PUNTAJE: ${state.score}",
                        color = SnakeColors.TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.isNewRecord && state.score > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "★ NUEVO RÉCORD ★",
                            color = SnakeColors.Gold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onRestart,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SnakeColors.SnakeMid,
                            contentColor = SnakeColors.ConsoleBg
                        ),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                        modifier = Modifier.border(2.dp, SnakeColors.SnakeHighlight)
                    ) {
                        Text(
                            text = "REINTENTAR",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                GameStatus.RUNNING -> Unit
            }
        }
    }
}
