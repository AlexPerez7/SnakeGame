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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.game.GameStatus
import com.alexperez.snakegame.game.SnakeGameState
import com.alexperez.snakegame.ui.theme.SnakeColors
import kotlin.math.abs

@Composable
fun GameBoard(
    state: SnakeGameState,
    onSwipeDirection: (Direction) -> Unit,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardShape = RoundedCornerShape(16.dp)
    val borderColor = if (state.wrapWalls) {
        SnakeColors.WallWrapBorder.copy(alpha = 0.45f)
    } else {
        SnakeColors.WallSolidBorder.copy(alpha = 0.7f)
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val boardSide = minOf(maxWidth, maxHeight)

        Box(
            modifier = Modifier
                .size(boardSide)
                .clip(boardShape)
                .background(SnakeColors.Surface)
                .border(width = 2.dp, color = borderColor, shape = boardShape)
            .pointerInput(Unit) {
                var accumulatedX = 0f
                var accumulatedY = 0f
                val thresholdPx = 36.dp.toPx()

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
            val gridCount = state.gridSize
            val cellWidth = size.width / gridCount
            val cellHeight = size.height / gridCount

            // Subtle grid lines
            for (i in 1 until gridCount) {
                val x = i * cellWidth
                val y = i * cellHeight
                drawLine(
                    color = SnakeColors.GridLine,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                drawLine(
                    color = SnakeColors.GridLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }

            // Draw food (apple)
            state.food?.let { food ->
                val cx = (food.x + 0.5f) * cellWidth
                val cy = (food.y + 0.5f) * cellHeight
                val radius = minOf(cellWidth, cellHeight) * 0.38f

                // Soft outer glow
                drawCircle(
                    color = SnakeColors.Food.copy(alpha = 0.22f),
                    radius = radius * 1.45f,
                    center = Offset(cx, cy)
                )
                // Main apple body
                drawCircle(
                    color = SnakeColors.Food,
                    radius = radius,
                    center = Offset(cx, cy)
                )
                // Glossy highlight
                drawCircle(
                    color = SnakeColors.FoodHighlight.copy(alpha = 0.7f),
                    radius = radius * 0.28f,
                    center = Offset(cx - radius * 0.3f, cy - radius * 0.3f)
                )
                // Little leaf on top
                drawOval(
                    color = SnakeColors.FoodLeaf,
                    topLeft = Offset(cx + radius * 0.05f, cy - radius * 1.25f),
                    size = Size(radius * 0.55f, radius * 0.35f)
                )
            }

            // Draw snake segments from tail to head
            val totalSegments = state.snake.size
            for (index in totalSegments - 1 downTo 0) {
                val segment = state.snake[index]
                val isHead = index == 0
                val inset = if (isHead) cellWidth * 0.05f else cellWidth * 0.1f
                val cornerRadius = if (isHead) cellWidth * 0.32f else cellWidth * 0.24f

                val fraction = if (totalSegments <= 1) 0f else index.toFloat() / (totalSegments - 1)
                val segmentColor = if (isHead) {
                    SnakeColors.SnakeHead
                } else {
                    lerp(SnakeColors.SnakeBodyStart, SnakeColors.SnakeBodyEnd, fraction)
                }

                val left = segment.x * cellWidth + inset
                val top = segment.y * cellHeight + inset
                val segW = cellWidth - inset * 2f
                val segH = cellHeight - inset * 2f

                drawRoundRect(
                    color = segmentColor,
                    topLeft = Offset(left, top),
                    size = Size(segW, segH),
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                )

                // Directional eyes on head
                if (isHead) {
                    val eyeRadius = minOf(cellWidth, cellHeight) * 0.1f
                    val (eye1, eye2) = when (state.direction) {
                        Direction.RIGHT -> Offset(left + segW * 0.72f, top + segH * 0.28f) to
                            Offset(left + segW * 0.72f, top + segH * 0.72f)
                        Direction.LEFT -> Offset(left + segW * 0.28f, top + segH * 0.28f) to
                            Offset(left + segW * 0.28f, top + segH * 0.72f)
                        Direction.UP -> Offset(left + segW * 0.28f, top + segH * 0.28f) to
                            Offset(left + segW * 0.72f, top + segH * 0.28f)
                        Direction.DOWN -> Offset(left + segW * 0.28f, top + segH * 0.72f) to
                            Offset(left + segW * 0.72f, top + segH * 0.72f)
                    }
                    drawCircle(color = SnakeColors.SnakeEye, radius = eyeRadius, center = eye1)
                    drawCircle(color = SnakeColors.SnakeEye, radius = eyeRadius, center = eye2)
                }
            }
        }

        // Status overlay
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

@Composable
private fun BoardOverlay(
    state: SnakeGameState,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0D1117))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (state.status) {
                GameStatus.READY -> {
                    Text(
                        text = "SNAKE",
                        color = SnakeColors.SnakeHead,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Desliza en el tablero o usa las flechas para empezar",
                        color = SnakeColors.TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onStartOrResume,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SnakeColors.SnakeBodyStart,
                            contentColor = SnakeColors.Background
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Jugar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }

                GameStatus.PAUSED -> {
                    Text(
                        text = "PAUSA",
                        color = SnakeColors.TextPrimary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onStartOrResume,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SnakeColors.SnakeBodyStart,
                                contentColor = SnakeColors.Background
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
                        text = if (isWin) "¡GANASTE!" else "FIN DEL JUEGO",
                        color = if (isWin) SnakeColors.Gold else SnakeColors.Food,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Puntaje: ${state.score}",
                        color = SnakeColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.isNewRecord && state.score > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "¡Nuevo récord!",
                            color = SnakeColors.Gold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onRestart,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SnakeColors.SnakeBodyStart,
                            contentColor = SnakeColors.Background
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Jugar de nuevo",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                GameStatus.RUNNING -> Unit
            }
        }
    }
}
