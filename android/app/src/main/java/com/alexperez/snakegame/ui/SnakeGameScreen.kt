package com.alexperez.snakegame.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.BorderOuter
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.game.GameEvent
import com.alexperez.snakegame.game.GameStatus
import com.alexperez.snakegame.ui.components.DirectionalPad
import com.alexperez.snakegame.ui.components.GameBoard
import com.alexperez.snakegame.ui.theme.SnakeColors
import com.alexperez.snakegame.viewmodel.SnakeViewModel

@Composable
fun SnakeGameScreen(
    viewModel: SnakeViewModel = viewModel()
) {
    val state by viewModel.gameState.collectAsStateWithLifecycle()
    val showDPad by viewModel.showDPad.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusRequester = remember { FocusRequester() }

    // Pause automatically when the app goes to background.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.pauseIfRunning()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Haptic feedback for key game events.
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                GameEvent.ATE_FOOD ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                GameEvent.GAME_OVER, GameEvent.WON ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                GameEvent.NONE -> Unit
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SnakeColors.Background)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (keyEvent.key) {
                    Key.DirectionUp, Key.W -> {
                        viewModel.onDirectionInput(Direction.UP)
                        true
                    }
                    Key.DirectionDown, Key.S -> {
                        viewModel.onDirectionInput(Direction.DOWN)
                        true
                    }
                    Key.DirectionLeft, Key.A -> {
                        viewModel.onDirectionInput(Direction.LEFT)
                        true
                    }
                    Key.DirectionRight, Key.D -> {
                        viewModel.onDirectionInput(Direction.RIGHT)
                        true
                    }
                    Key.Spacebar -> {
                        viewModel.togglePause()
                        true
                    }
                    Key.R -> {
                        viewModel.restart(autoStart = true)
                        true
                    }
                    else -> false
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar: Title + quick action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SNAKE",
                    color = SnakeColors.SnakeHead,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.togglePause() }) {
                        Icon(
                            imageVector = if (state.status == GameStatus.RUNNING) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = if (state.status == GameStatus.RUNNING) "Pausar" else "Reanudar",
                            tint = SnakeColors.TextPrimary
                        )
                    }
                    IconButton(onClick = { viewModel.restart(autoStart = false) }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reiniciar",
                            tint = SnakeColors.TextPrimary
                        )
                    }
                }
            }

            // Scoreboard row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    label = "Puntaje",
                    value = state.score.toString(),
                    accentColor = SnakeColors.SnakeHead,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Récord",
                    value = state.highScore.toString(),
                    accentColor = SnakeColors.Gold,
                    icon = Icons.Rounded.EmojiEvents,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Vel.",
                    value = "x${state.speedLevel}",
                    accentColor = SnakeColors.TextPrimary,
                    icon = Icons.Rounded.Speed,
                    modifier = Modifier.weight(0.85f)
                )
            }

            // Mode & control chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeToggleChip(
                    label = if (state.wrapWalls) "Bordes: Infinitos" else "Bordes: Sólidos",
                    icon = if (state.wrapWalls) Icons.Rounded.AllInclusive else Icons.Rounded.BorderOuter,
                    activeColor = if (state.wrapWalls) SnakeColors.WallWrapBorder else SnakeColors.WallSolidBorder,
                    onClick = { viewModel.toggleWrapWalls() },
                    modifier = Modifier.weight(1f)
                )
                ModeToggleChip(
                    label = if (showDPad) "Pad: Visible" else "Pad: Oculto",
                    icon = Icons.Rounded.Gamepad,
                    activeColor = if (showDPad) SnakeColors.SnakeHead else SnakeColors.TextSecondary,
                    onClick = { viewModel.toggleDPad() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Main game board
        GameBoard(
            state = state,
            onSwipeDirection = { viewModel.onDirectionInput(it) },
            onStartOrResume = { viewModel.startOrResume() },
            onRestart = { viewModel.restart(autoStart = true) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        // Optional Directional Pad
        AnimatedVisibility(visible = showDPad) {
            DirectionalPad(
                isRunning = state.status == GameStatus.RUNNING,
                onDirectionClick = { viewModel.onDirectionInput(it) },
                onCenterClick = { viewModel.togglePause() },
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (!showDPad) {
            Text(
                text = "Desliza en el tablero para mover la serpiente",
                color = SnakeColors.TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(SnakeColors.Surface)
            .border(1.dp, SnakeColors.Border, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label.uppercase(),
                color = SnakeColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = accentColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ModeToggleChip(
    label: String,
    icon: ImageVector,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(SnakeColors.Surface)
            .border(1.dp, activeColor.copy(alpha = 0.5f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = activeColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = SnakeColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
