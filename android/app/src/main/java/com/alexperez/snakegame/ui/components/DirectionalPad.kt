package com.alexperez.snakegame.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.ui.theme.SnakeColors

/**
 * Chunky retro handheld cross D-Pad with zero-latency touch-down input (fires immediately on
 * finger contact instead of waiting for release).
 */
@Composable
fun DirectionalPad(
    isRunning: Boolean,
    onDirectionClick: (Direction) -> Unit,
    onCenterClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 54.dp
) {
    val haptic = LocalHapticFeedback.current
    val spacing = 4.dp

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .background(SnakeColors.PixelBorderDark)
                .border(2.dp, SnakeColors.PixelBorderMid)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                RetroDPadKey(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Arriba",
                    buttonSize = buttonSize,
                    onPressDown = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDirectionClick(Direction.UP)
                    }
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RetroDPadKey(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Izquierda",
                        buttonSize = buttonSize,
                        onPressDown = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDirectionClick(Direction.LEFT)
                        }
                    )

                    RetroCenterKey(
                        isRunning = isRunning,
                        buttonSize = buttonSize,
                        onPressDown = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCenterClick()
                        }
                    )

                    RetroDPadKey(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Derecha",
                        buttonSize = buttonSize,
                        onPressDown = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDirectionClick(Direction.RIGHT)
                        }
                    )
                }

                RetroDPadKey(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Abajo",
                    buttonSize = buttonSize,
                    onPressDown = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDirectionClick(Direction.DOWN)
                    }
                )
            }
        }
    }
}

@Composable
private fun RetroCenterKey(
    isRunning: Boolean,
    buttonSize: Dp,
    onPressDown: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val latestOnPressDown by rememberUpdatedState(onPressDown)

    Box(
        modifier = Modifier
            .size(buttonSize)
            .graphicsLayer {
                val scale = if (isPressed) 0.92f else 1f
                scaleX = scale
                scaleY = scale
            }
            .background(SnakeColors.ConsolePanel)
            .border(
                width = 2.dp,
                color = if (isPressed) SnakeColors.SnakeHighlight else SnakeColors.SnakeDark
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    latestOnPressDown()
                    waitForUpOrCancellation()
                    isPressed = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isRunning) SnakeIcons.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isRunning) "Pausar" else "Reanudar",
            tint = SnakeColors.SnakeLight,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun RetroDPadKey(
    icon: ImageVector,
    contentDescription: String,
    buttonSize: Dp,
    onPressDown: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val latestOnPressDown by rememberUpdatedState(onPressDown)

    Box(
        modifier = Modifier
            .size(buttonSize)
            .graphicsLayer {
                translationY = if (isPressed) 2f else 0f
            }
            .background(if (isPressed) SnakeColors.SnakeDark else SnakeColors.ConsolePanelLight)
            .border(
                width = 2.dp,
                color = if (isPressed) SnakeColors.SnakeHighlight else SnakeColors.PixelBorderHighlight
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    latestOnPressDown()
                    waitForUpOrCancellation()
                    isPressed = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPressed) SnakeColors.SnakeHighlight else SnakeColors.TextPrimary,
            modifier = Modifier.size(30.dp)
        )
    }
}
