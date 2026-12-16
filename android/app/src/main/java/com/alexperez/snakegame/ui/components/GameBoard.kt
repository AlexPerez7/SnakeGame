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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.game.GameStatus
import com.alexperez.snakegame.game.GridPoint
import com.alexperez.snakegame.game.SnakeGameState
import com.alexperez.snakegame.ui.theme.SnakeColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private class BurstParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val radiusFactor: Float,
    var life: Float = 1f
)

private class ShockwaveRing(
    val x: Float,
    val y: Float,
    var progress: Float = 0f
)

@Composable
fun GameBoard(
    state: SnakeGameState,
    onSwipeDirection: (Direction) -> Unit,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardShape = RoundedCornerShape(18.dp)
    val borderColor = if (state.wrapWalls) {
        SnakeColors.WallWrapBorder
    } else {
        SnakeColors.WallSolidBorder
    }

    var frameClockSec by remember { mutableFloatStateOf(0f) }
    var lastTickNanos by remember { mutableLongStateOf(0L) }
    var tickInterp by remember { mutableFloatStateOf(1f) }
    var shakeOffsetX by remember { mutableFloatStateOf(0f) }
    var gameOverFlash by remember { mutableFloatStateOf(0f) }
    var lastProcessedTick by remember { mutableLongStateOf(-1L) }

    val particles = remember { mutableListOf<BurstParticle>() }
    val shockwaves = remember { mutableListOf<ShockwaveRing>() }

    // Trigger burst particles when an apple is eaten.
    LaunchedEffect(state.tickCount, state.lastEatenFood) {
        if (state.tickCount != lastProcessedTick) {
            lastProcessedTick = state.tickCount
            lastTickNanos = System.nanoTime()
            tickInterp = if (state.status == GameStatus.RUNNING) 0f else 1f

            state.lastEatenFood?.let { eaten ->
                val palette = listOf(
                    SnakeColors.FoodCore,
                    SnakeColors.Gold,
                    SnakeColors.SnakeHeadLight,
                    SnakeColors.FoodHighlight
                )
                repeat(16) { idx ->
                    val angle = (idx * (2.0 * PI / 16.0)) + Random.nextDouble(-0.2, 0.2)
                    val speed = Random.nextFloat() * 3.8f + 1.8f
                    particles.add(
                        BurstParticle(
                            x = eaten.x + 0.5f,
                            y = eaten.y + 0.5f,
                            vx = (cos(angle) * speed).toFloat(),
                            vy = (sin(angle) * speed).toFloat(),
                            color = palette[idx % palette.size],
                            radiusFactor = Random.nextFloat() * 0.14f + 0.08f
                        )
                    )
                }
                shockwaves.add(ShockwaveRing(x = eaten.x + 0.5f, y = eaten.y + 0.5f))
            }
        }
    }

    // Brief shake and crimson flash on collision.
    LaunchedEffect(state.status) {
        if (state.status == GameStatus.GAME_OVER) {
            gameOverFlash = 0.55f
            val shakeFrames = listOf(10f, -9f, 7f, -5f, 3f, -2f, 0f)
            for (offset in shakeFrames) {
                shakeOffsetX = offset
                kotlinx.coroutines.delay(28L)
            }
        } else {
            shakeOffsetX = 0f
            gameOverFlash = 0f
        }
    }

    // Continuous 60fps animation loop for smooth interpolation, pulsing food, and particles.
    LaunchedEffect(state.status, state.tickDelayMs) {
        var prevFrameNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - prevFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            prevFrameNanos = now
            frameClockSec += dt

            tickInterp = if (state.status == GameStatus.RUNNING && lastTickNanos > 0L) {
                val elapsedMs = (now - lastTickNanos) / 1_000_000f
                (elapsedMs / state.tickDelayMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            } else {
                1f
            }

            if (gameOverFlash > 0f) {
                gameOverFlash = (gameOverFlash - dt * 1.4f).coerceAtLeast(0f)
            }

            val particleIter = particles.iterator()
            while (particleIter.hasNext()) {
                val p = particleIter.next()
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vx *= (1f - 3.2f * dt).coerceAtLeast(0f)
                p.vy *= (1f - 3.2f * dt).coerceAtLeast(0f)
                p.life -= dt * 2.1f
                if (p.life <= 0f) particleIter.remove()
            }

            val waveIter = shockwaves.iterator()
            while (waveIter.hasNext()) {
                val w = waveIter.next()
                w.progress += dt * 2.8f
                if (w.progress >= 1f) waveIter.remove()
            }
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

        Box(
            modifier = Modifier
                .size(width = boardWidth, height = boardHeight)
                .graphicsLayer { translationX = shakeOffsetX }
                .shadow(
                    elevation = 16.dp,
                    shape = boardShape,
                    ambientColor = borderColor,
                    spotColor = borderColor
                )
                .clip(boardShape)
                .background(SnakeColors.BoardTileDark)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor.copy(alpha = 0.85f),
                            borderColor.copy(alpha = 0.35f),
                            borderColor.copy(alpha = 0.85f)
                        )
                    ),
                    shape = boardShape
                )
                .pointerInput(Unit) {
                    var accumulatedX = 0f
                    var accumulatedY = 0f
                    val thresholdPx = 30.dp.toPx()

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
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cell = minOf(
                    size.width / state.gridWidth,
                    size.height / state.gridHeight
                )

                // 1. Checkerboard arena floor
                drawArenaFloor(state.gridWidth, state.gridHeight, cell)

                // 2. Subtle ambient spotlight
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SnakeColors.SnakeHead.copy(alpha = 0.045f),
                            Color.Transparent,
                            Color(0x55020617)
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = maxOf(size.width, size.height) * 0.72f
                    )
                )

                // 3. Animated edge indicator markers for wrap walls
                if (state.wrapWalls) {
                    drawPortalEdgeGuides(cell, frameClockSec)
                }

                // 4. Expanding shockwaves & juicy particles
                for (wave in shockwaves) {
                    val alpha = (1f - wave.progress).coerceIn(0f, 1f) * 0.65f
                    drawCircle(
                        color = SnakeColors.Gold.copy(alpha = alpha),
                        radius = cell * (0.35f + wave.progress * 1.45f),
                        center = Offset(wave.x * cell, wave.y * cell),
                        style = Stroke(width = cell * 0.12f * (1f - wave.progress))
                    )
                }

                // 5. Shaded pulsing apple
                state.food?.let { food ->
                    drawApple(food, cell, frameClockSec)
                }

                // 6. Smooth 3D-shaded connected snake
                if (state.snake.isNotEmpty()) {
                    val interpolatedPoints = computeInterpolatedCenters(
                        snake = state.snake,
                        previousSnake = state.previousSnake,
                        interp = tickInterp,
                        cell = cell
                    )
                    drawOrganicSnake(
                        points = interpolatedPoints,
                        direction = state.direction,
                        food = state.food,
                        cell = cell,
                        clockSec = frameClockSec,
                        isGameOver = state.status == GameStatus.GAME_OVER
                    )
                }

                // 7. Foreground sparkle particles
                for (p in particles) {
                    val alpha = p.life.coerceIn(0f, 1f)
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = cell * p.radiusFactor * (0.4f + 0.6f * alpha),
                        center = Offset(p.x * cell, p.y * cell)
                    )
                }

                // 8. Brief red flash on collision
                if (gameOverFlash > 0f) {
                    drawRect(color = SnakeColors.FoodCore.copy(alpha = gameOverFlash * 0.35f))
                }
            }

            AnimatedVisibility(
                visible = state.status != GameStatus.RUNNING,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                BoardOverlay(
                    state = state,
                    onStartOrResume = onStartOrResume,
                    onRestart = onRestart
                )
            }
        }
    }
}

private fun DrawScope.drawArenaFloor(gridWidth: Int, gridHeight: Int, cell: Float) {
    for (y in 0 until gridHeight) {
        for (x in 0 until gridWidth) {
            if ((x + y) % 2 == 1) {
                drawRect(
                    color = SnakeColors.BoardTileLight,
                    topLeft = Offset(x * cell, y * cell),
                    size = Size(cell, cell)
                )
            }
        }
    }
}

private fun DrawScope.drawPortalEdgeGuides(cell: Float, clockSec: Float) {
    val shimmer = 0.18f + 0.12f * sin(clockSec * 2.5f)
    val markerColor = SnakeColors.WallWrapBorder.copy(alpha = shimmer)
    val dashLen = cell * 0.45f
    val step = cell * 2f
    val offset = ((clockSec * cell * 0.6f) % step)

    var x = offset
    while (x < size.width) {
        drawLine(markerColor, Offset(x, 2f), Offset((x + dashLen).coerceAtMost(size.width), 2f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(markerColor, Offset(x, size.height - 2f), Offset((x + dashLen).coerceAtMost(size.width), size.height - 2f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        x += step
    }
    var y = offset
    while (y < size.height) {
        drawLine(markerColor, Offset(2f, y), Offset(2f, (y + dashLen).coerceAtMost(size.height)), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(markerColor, Offset(size.width - 2f, y), Offset(size.width - 2f, (y + dashLen).coerceAtMost(size.height)), strokeWidth = 2.5f, cap = StrokeCap.Round)
        y += step
    }
}

private fun DrawScope.drawApple(food: GridPoint, cell: Float, clockSec: Float) {
    val cx = (food.x + 0.5f) * cell
    val cy = (food.y + 0.5f) * cell
    val pulse = 1f + 0.07f * sin(clockSec * 5.2f)
    val radius = cell * 0.39f * pulse

    // Pulsing outer neon aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SnakeColors.FoodCore.copy(alpha = 0.40f),
                SnakeColors.FoodCore.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = radius * 2.15f
        ),
        radius = radius * 2.15f,
        center = Offset(cx, cy)
    )

    // Soft ground drop shadow
    drawOval(
        color = SnakeColors.SnakeShadow,
        topLeft = Offset(cx - radius * 0.8f, cy + radius * 0.55f),
        size = Size(radius * 1.6f, radius * 0.55f)
    )

    // 3D shaded apple sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SnakeColors.FoodHighlight,
                SnakeColors.FoodCore,
                SnakeColors.FoodDeep
            ),
            center = Offset(cx - radius * 0.32f, cy - radius * 0.32f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = Offset(cx, cy)
    )

    // Specular shine dot
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = radius * 0.20f,
        center = Offset(cx - radius * 0.32f, cy - radius * 0.34f)
    )

    // Stem
    drawLine(
        color = SnakeColors.FoodStem,
        start = Offset(cx, cy - radius * 0.85f),
        end = Offset(cx + radius * 0.14f, cy - radius * 1.32f),
        strokeWidth = cell * 0.08f,
        cap = StrokeCap.Round
    )

    // Leaf
    val leafPath = Path().apply {
        moveTo(cx + radius * 0.08f, cy - radius * 1.08f)
        quadraticTo(
            cx + radius * 0.65f,
            cy - radius * 1.45f,
            cx + radius * 0.72f,
            cy - radius * 0.88f
        )
        quadraticTo(
            cx + radius * 0.32f,
            cy - radius * 0.82f,
            cx + radius * 0.08f,
            cy - radius * 1.08f
        )
        close()
    }
    drawPath(path = leafPath, color = SnakeColors.FoodLeaf)
}

private fun computeInterpolatedCenters(
    snake: List<GridPoint>,
    previousSnake: List<GridPoint>,
    interp: Float,
    cell: Float
): List<Offset> {
    if (snake.isEmpty()) return emptyList()
    return List(snake.size) { idx ->
        val curr = snake[idx]
        val prev = previousSnake.getOrNull(idx) ?: curr
        val manhattan = abs(curr.x - prev.x) + abs(curr.y - prev.y)
        val gx = if (manhattan == 1) prev.x + (curr.x - prev.x) * interp else curr.x.toFloat()
        val gy = if (manhattan == 1) prev.y + (curr.y - prev.y) * interp else curr.y.toFloat()
        Offset((gx + 0.5f) * cell, (gy + 0.5f) * cell)
    }
}

private fun segmentColorAt(fraction: Float): Color {
    val clamped = fraction.coerceIn(0f, 1f)
    return if (clamped < 0.5f) {
        lerp(SnakeColors.SnakeBodyStart, SnakeColors.SnakeBodyMid, clamped * 2f)
    } else {
        lerp(SnakeColors.SnakeBodyMid, SnakeColors.SnakeBodyEnd, (clamped - 0.5f) * 2f)
    }
}

private fun DrawScope.drawOrganicSnake(
    points: List<Offset>,
    direction: Direction,
    food: GridPoint?,
    cell: Float,
    clockSec: Float,
    isGameOver: Boolean
) {
    val count = points.size
    val shadowOffset = Offset(cell * 0.09f, cell * 0.13f)
    val maxLinkDist = cell * 1.65f

    // Pass 1: Soft drop shadow beneath the entire connected body
    for (i in count - 1 downTo 0) {
        val fraction = if (count <= 1) 0f else i.toFloat() / (count - 1)
        val radius = cell * (0.43f - 0.14f * fraction)
        val p = points[i]
        if (i > 0) {
            val prev = points[i - 1]
            if (hypot(prev.x - p.x, prev.y - p.y) <= maxLinkDist) {
                drawLine(
                    color = SnakeColors.SnakeShadow,
                    start = p + shadowOffset,
                    end = prev + shadowOffset,
                    strokeWidth = radius * 2f,
                    cap = StrokeCap.Round
                )
            }
        }
        drawCircle(
            color = SnakeColors.SnakeShadow,
            radius = radius,
            center = p + shadowOffset
        )
    }

    // Pass 2: Seamless shaded body capsules from tail toward head
    for (i in count - 1 downTo 1) {
        val fraction = if (count <= 1) 0f else i.toFloat() / (count - 1)
        val radius = cell * (0.43f - 0.14f * fraction)
        val color = segmentColorAt(fraction)
        val p = points[i]
        val next = points[i - 1]

        if (hypot(next.x - p.x, next.y - p.y) <= maxLinkDist) {
            drawLine(
                color = color,
                start = p,
                end = next,
                strokeWidth = radius * 2f,
                cap = StrokeCap.Round
            )
            // Subtle dorsal specular shine along the upper spine
            drawLine(
                color = SnakeColors.SnakeSpineHighlight.copy(alpha = 0.35f * (1f - fraction * 0.6f)),
                start = p + Offset(-radius * 0.18f, -radius * 0.22f),
                end = next + Offset(-radius * 0.18f, -radius * 0.22f),
                strokeWidth = radius * 0.42f,
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(color = color, radius = radius, center = p)
        }
    }

    // Pass 3: Expressive sculpted head with tongue and food-tracking eyes
    val head = points.first()
    val headRadius = cell * 0.47f
    val dirX = direction.dx.toFloat()
    val dirY = direction.dy.toFloat()
    val perpX = -dirY
    val perpY = dirX

    // Animated forked tongue peeking out near food or periodically
    val foodCenter = food?.let { Offset((it.x + 0.5f) * cell, (it.y + 0.5f) * cell) }
    val distToFoodCells = foodCenter?.let { hypot(it.x - head.x, it.y - head.y) / cell } ?: 99f
    val tongueCycle = sin(clockSec * 4.5f)
    val showTongue = !isGameOver && (distToFoodCells < 4.5f || tongueCycle > 0.65f)
    if (showTongue) {
        val tongueLen = if (distToFoodCells < 4.5f) {
            cell * (0.36f + 0.12f * abs(sin(clockSec * 12f)))
        } else {
            cell * 0.34f * ((tongueCycle - 0.65f) / 0.35f)
        }
        val base = Offset(head.x + dirX * headRadius * 0.9f, head.y + dirY * headRadius * 0.9f)
        val tip = Offset(base.x + dirX * tongueLen, base.y + dirY * tongueLen)
        val forkOffset = cell * 0.12f
        val forkBack = tongueLen * 0.28f
        val leftFork = Offset(
            tip.x + dirX * forkBack + perpX * forkOffset,
            tip.y + dirY * forkBack + perpY * forkOffset
        )
        val rightFork = Offset(
            tip.x + dirX * forkBack - perpX * forkOffset,
            tip.y + dirY * forkBack - perpY * forkOffset
        )
        drawLine(SnakeColors.SnakeTongue, base, tip, strokeWidth = cell * 0.08f, cap = StrokeCap.Round)
        drawLine(SnakeColors.SnakeTongue, tip, leftFork, strokeWidth = cell * 0.065f, cap = StrokeCap.Round)
        drawLine(SnakeColors.SnakeTongue, tip, rightFork, strokeWidth = cell * 0.065f, cap = StrokeCap.Round)
    }

    // Soft emerald glow behind head
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SnakeColors.SnakeHead.copy(alpha = 0.32f), Color.Transparent),
            center = head,
            radius = headRadius * 1.75f
        ),
        radius = headRadius * 1.75f,
        center = head
    )

    // 3D sculpted head sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SnakeColors.SnakeHeadLight,
                SnakeColors.SnakeHead,
                SnakeColors.SnakeBodyStart
            ),
            center = head + Offset(-headRadius * 0.25f, -headRadius * 0.25f),
            radius = headRadius * 1.4f
        ),
        radius = headRadius,
        center = head
    )

    // Eyes positioned cleanly toward snout
    val eyeForward = headRadius * 0.26f
    val eyeSpread = headRadius * 0.44f
    val eye1 = Offset(head.x + dirX * eyeForward + perpX * eyeSpread, head.y + dirY * eyeForward + perpY * eyeSpread)
    val eye2 = Offset(head.x + dirX * eyeForward - perpX * eyeSpread, head.y + dirY * eyeForward - perpY * eyeSpread)
    val eyeRadius = cell * 0.145f

    if (isGameOver) {
        // Knocked-out X eyes
        val xSize = eyeRadius * 0.85f
        for (eye in listOf(eye1, eye2)) {
            drawLine(
                SnakeColors.SnakeEyePupil,
                Offset(eye.x - xSize, eye.y - xSize),
                Offset(eye.x + xSize, eye.y + xSize),
                strokeWidth = cell * 0.075f,
                cap = StrokeCap.Round
            )
            drawLine(
                SnakeColors.SnakeEyePupil,
                Offset(eye.x + xSize, eye.y - xSize),
                Offset(eye.x - xSize, eye.y + xSize),
                strokeWidth = cell * 0.075f,
                cap = StrokeCap.Round
            )
        }
    } else {
        // Compute pupil gaze toward apple (or forward if no apple)
        val lookAngle = if (foodCenter != null) {
            atan2(foodCenter.y - head.y, foodCenter.x - head.x)
        } else {
            atan2(dirY, dirX)
        }
        val pupilShift = Offset(
            cos(lookAngle) * eyeRadius * 0.34f,
            sin(lookAngle) * eyeRadius * 0.34f
        )

        for (eye in listOf(eye1, eye2)) {
            drawCircle(color = SnakeColors.SnakeEyeSclera, radius = eyeRadius, center = eye)
            drawCircle(
                color = SnakeColors.SnakeEyePupil,
                radius = eyeRadius * 0.56f,
                center = eye + pupilShift
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = eyeRadius * 0.20f,
                center = eye + pupilShift + Offset(-eyeRadius * 0.16f, -eyeRadius * 0.16f)
            )
        }
    }
}

@Composable
private fun BoardOverlay(
    state: SnakeGameState,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC2060A12))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(SnakeColors.Surface.copy(alpha = 0.92f))
                .border(1.dp, SnakeColors.Border, RoundedCornerShape(18.dp))
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (state.status) {
                GameStatus.READY -> {
                    Text(
                        text = "SNAKE",
                        color = SnakeColors.SnakeHead,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Desliza en el tablero o usa el pad",
                        color = SnakeColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onStartOrResume,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SnakeColors.SnakeBodyStart,
                            contentColor = SnakeColors.BackgroundDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "JUGAR",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                GameStatus.PAUSED -> {
                    Text(
                        text = "PAUSA",
                        color = SnakeColors.TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onStartOrResume,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SnakeColors.SnakeBodyStart,
                                contentColor = SnakeColors.BackgroundDeep
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Continuar", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onRestart,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reiniciar", color = SnakeColors.TextPrimary)
                        }
                    }
                }

                GameStatus.GAME_OVER, GameStatus.WON -> {
                    val isWin = state.status == GameStatus.WON
                    Text(
                        text = if (isWin) "¡VICTORIA!" else "FIN DEL JUEGO",
                        color = if (isWin) SnakeColors.Gold else SnakeColors.FoodCore,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Puntaje: ${state.score}",
                        color = SnakeColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.isNewRecord && state.score > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "★ Nuevo récord ★",
                            color = SnakeColors.Gold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onRestart,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SnakeColors.SnakeBodyStart,
                            contentColor = SnakeColors.BackgroundDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Jugar de nuevo",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                GameStatus.RUNNING -> Unit
            }
        }
    }
}
