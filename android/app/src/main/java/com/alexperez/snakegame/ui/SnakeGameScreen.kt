package com.alexperez.snakegame.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.text.style.TextOverflow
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
import com.alexperez.snakegame.game.SnakeGameState
import com.alexperez.snakegame.ui.components.DirectionalPad
import com.alexperez.snakegame.ui.components.GameBoard
import com.alexperez.snakegame.ui.components.SnakeIcons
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

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SnakeColors.BackgroundDeep,
                        SnakeColors.BackgroundMid,
                        SnakeColors.BackgroundDeep
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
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
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT HUD PANEL: Branding, scores, speed gauge, mode toggles
        LeftHudPanel(
            state = state,
            showDPad = showDPad,
            onToggleWalls = { viewModel.toggleWrapWalls() },
            onToggleDPad = { viewModel.toggleDPad() },
            modifier = Modifier
                .width(150.dp)
                .fillMaxHeight()
        )

        // CENTER ARENA: Dominant landscape 24x18 game board
        GameBoard(
            state = state,
            onSwipeDirection = { viewModel.onDirectionInput(it) },
            onStartOrResume = { viewModel.startOrResume() },
            onRestart = { viewModel.restart(autoStart = true) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )

        // RIGHT CONSOLE PANEL: Quick actions + ergonomic right-thumb D-Pad
        RightControlPanel(
            isRunning = state.status == GameStatus.RUNNING,
            showDPad = showDPad,
            onDirectionClick = { viewModel.onDirectionInput(it) },
            onTogglePause = { viewModel.togglePause() },
            onRestart = { viewModel.restart(autoStart = false) },
            modifier = Modifier.fillMaxHeight()
        )
    }
}

@Composable
private fun LeftHudPanel(
    state: SnakeGameState,
    showDPad: Boolean,
    onToggleWalls: () -> Unit,
    onToggleDPad: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Neon arcade title badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.status == GameStatus.RUNNING) {
                                SnakeColors.SnakeHead
                            } else {
                                SnakeColors.Gold
                            }
                        )
                )
                Text(
                    text = "SNAKE",
                    color = SnakeColors.SnakeHead,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
            }

            // Score & Record cards
            HudStatCard(
                label = "Puntaje",
                value = state.score.toString(),
                accentColor = SnakeColors.SnakeHead
            )

            HudStatCard(
                label = "Récord",
                value = state.highScore.toString(),
                accentColor = SnakeColors.Gold,
                icon = SnakeIcons.Trophy
            )

            // Speed progress gauge
            SpeedCard(
                speedLevel = state.speedLevel,
                progress = state.speedProgress
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Compact mode & control toggles
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            CompactToggleChip(
                label = if (state.wrapWalls) "Infinitos" else "Sólidos",
                icon = if (state.wrapWalls) SnakeIcons.InfiniteWalls else SnakeIcons.SolidWalls,
                activeColor = if (state.wrapWalls) SnakeColors.WallWrapBorder else SnakeColors.WallSolidBorder,
                onClick = onToggleWalls
            )
            CompactToggleChip(
                label = if (showDPad) "Pad: Sí" else "Pad: No",
                icon = SnakeIcons.Gamepad,
                activeColor = if (showDPad) SnakeColors.SnakeHead else SnakeColors.TextSecondary,
                onClick = onToggleDPad
            )
        }
    }
}

@Composable
private fun RightControlPanel(
    isRunning: Boolean,
    showDPad: Boolean,
    onDirectionClick: (Direction) -> Unit,
    onTogglePause: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Quick action pills (Pause / Restart)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ConsoleActionButton(
                icon = if (isRunning) SnakeIcons.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pausar" else "Reanudar",
                tint = SnakeColors.SnakeHead,
                onClick = onTogglePause
            )
            ConsoleActionButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Reiniciar",
                tint = SnakeColors.TextPrimary,
                onClick = onRestart
            )
        }

        AnimatedVisibility(visible = showDPad) {
            DirectionalPad(
                isRunning = isRunning,
                onDirectionClick = onDirectionClick,
                onCenterClick = onTogglePause,
                buttonSize = 54.dp
            )
        }
    }
}

@Composable
private fun ConsoleActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(SnakeColors.SurfaceElevated, SnakeColors.Surface)
                )
            )
            .border(1.2.dp, SnakeColors.Border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun HudStatCard(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(SnakeColors.Surface, SnakeColors.SurfaceElevated.copy(alpha = 0.7f))
                )
            )
            .border(1.dp, SnakeColors.Border, shape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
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
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }
        Text(
            text = value,
            color = accentColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun SpeedCard(
    speedLevel: Int,
    progress: Float
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SnakeColors.Surface)
            .border(1.dp, SnakeColors.Border, shape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = SnakeIcons.Speed,
                    contentDescription = null,
                    tint = SnakeColors.SnakeHead,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "VEL.",
                    color = SnakeColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
            Text(
                text = "x$speedLevel",
                color = SnakeColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Visual gradient speed bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(SnakeColors.BackgroundDeep)
        ) {
            val fillFraction = (0.12f + progress * 0.88f).coerceIn(0.12f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(fillFraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                SnakeColors.SnakeBodyStart,
                                SnakeColors.Gold,
                                SnakeColors.FoodCore
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun CompactToggleChip(
    label: String,
    icon: ImageVector,
    activeColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SnakeColors.Surface)
            .border(1.dp, activeColor.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = activeColor,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            color = SnakeColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
