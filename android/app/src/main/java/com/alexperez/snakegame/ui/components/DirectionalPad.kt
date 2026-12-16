package com.alexperez.snakegame.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.ui.theme.SnakeColors

@Composable
fun DirectionalPad(
    isRunning: Boolean,
    onDirectionClick: (Direction) -> Unit,
    onCenterClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 54.dp
) {
    val haptic = LocalHapticFeedback.current
    val spacing = 6.dp

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            SnakeColors.SurfaceElevated.copy(alpha = 0.7f),
                            SnakeColors.Surface.copy(alpha = 0.9f)
                        )
                    )
                )
                .border(1.5.dp, SnakeColors.Border, CircleShape)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                DPadButton(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Arriba",
                    buttonSize = buttonSize,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDirectionClick(Direction.UP)
                    }
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DPadButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Izquierda",
                        buttonSize = buttonSize,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDirectionClick(Direction.LEFT)
                        }
                    )

                    val centerInteraction = remember { MutableInteractionSource() }
                    val centerPressed by centerInteraction.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .size(buttonSize * 0.88f)
                            .graphicsLayer {
                                val scale = if (centerPressed) 0.90f else 1f
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        SnakeColors.SurfaceElevated,
                                        SnakeColors.BackgroundMid
                                    )
                                )
                            )
                            .border(
                                width = 1.5.dp,
                                color = SnakeColors.SnakeHead.copy(alpha = if (centerPressed) 0.9f else 0.45f),
                                shape = CircleShape
                            )
                            .clickable(
                                interactionSource = centerInteraction,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCenterClick()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isRunning) SnakeIcons.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isRunning) "Pausar" else "Reanudar",
                            tint = SnakeColors.SnakeHead,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    DPadButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Derecha",
                        buttonSize = buttonSize,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDirectionClick(Direction.RIGHT)
                        }
                    )
                }

                DPadButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Abajo",
                    buttonSize = buttonSize,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDirectionClick(Direction.DOWN)
                    }
                )
            }
        }
    }
}

@Composable
private fun DPadButton(
    icon: ImageVector,
    contentDescription: String,
    buttonSize: Dp,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .size(buttonSize)
            .graphicsLayer {
                val scale = if (isPressed) 0.91f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = if (isPressed) {
                        listOf(
                            SnakeColors.SnakeBodyStart.copy(alpha = 0.35f),
                            SnakeColors.Surface
                        )
                    } else {
                        listOf(
                            SnakeColors.SurfaceElevated,
                            SnakeColors.Surface
                        )
                    }
                )
            )
            .border(
                width = 1.5.dp,
                color = if (isPressed) SnakeColors.SnakeHead else SnakeColors.Border,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPressed) SnakeColors.SnakeHeadLight else SnakeColors.TextPrimary,
            modifier = Modifier.size(30.dp)
        )
    }
}
