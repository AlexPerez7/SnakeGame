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
import androidx.compose.ui.text.font.FontFamily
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
import com.alexperez.snakegame.game.GameMode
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
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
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
                GameEvent.ATE_BONUS, GameEvent.GAME_OVER, GameEvent.WON ->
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
            .background(SnakeColors.ConsoleBg)
            .safeDrawingPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
                    Key.M -> {
                        viewModel.toggleSound()
                        true
                    }
                    else -> false
                }
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT RETRO HUD PANEL
        LeftRetroHudPanel(
            state = state,
            showDPad = showDPad,
            onCycleMode = { viewModel.cycleGameMode() },
            onToggleDPad = { viewModel.toggleDPad() },
            modifier = Modifier
                .width(154.dp)
                .fillMaxHeight()
        )

        // CENTER PIXEL-ART ARENA (24x18 landscape)
        GameBoard(
            state = state,
            onSwipeDirection = { viewModel.onDirectionInput(it) },
            onStartOrResume = { viewModel.startOrResume() },
            onRestart = { viewModel.restart(autoStart = true) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )

        // RIGHT RETRO CONSOLE CONTROLS
        RightRetroControlPanel(
            isRunning = state.status == GameStatus.RUNNING,
            showDPad = showDPad,
            soundEnabled = soundEnabled,
            onDirectionClick = { viewModel.onDirectionInput(it) },
            onTogglePause = { viewModel.togglePause() },
            onRestart = { viewModel.restart(autoStart = false) },
            onToggleSound = { viewModel.toggleSound() },
            modifier = Modifier.fillMaxHeight()
        )
    }
}

@Composable
private fun LeftRetroHudPanel(
    state: SnakeGameState,
    showDPad: Boolean,
    onCycleMode: () -> Unit,
    onToggleDPad: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            if (state.status == GameStatus.RUNNING) {
                                SnakeColors.SnakeLight
                            } else {
                                SnakeColors.Gold
                            }
                        )
                )
                Text(
                    text = "SNAKE",
                    color = SnakeColors.SnakeLight,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
            }

            PixelStatBox(
                label = "PTS",
                value = state.score.toString().padStart(3, '0'),
                accentColor = SnakeColors.SnakeLight
            )

            PixelStatBox(
                label = "MAX",
                value = state.highScore.toString().padStart(3, '0'),
                accentColor = SnakeColors.Gold,
                icon = SnakeIcons.Trophy
            )

            PixelSpeedMeter(
                speedLevel = state.speedLevel,
                progress = state.speedProgress
            )

            // Live combo badge & timer bar when streak >= x2
            AnimatedVisibility(visible = state.comboCount >= 2 && state.comboTicksRemaining > 0) {
                PixelComboBanner(
                    comboCount = state.comboCount,
                    progress = state.comboProgress
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val modeIcon = when (state.gameMode) {
                GameMode.PORTAL -> SnakeIcons.InfiniteWalls
                GameMode.WALLS -> SnakeIcons.SolidWalls
                GameMode.LABYRINTH -> SnakeIcons.Labyrinth
            }
            val modeColor = when (state.gameMode) {
                GameMode.PORTAL -> SnakeColors.PortalCyan
                GameMode.WALLS -> SnakeColors.BrickRed
                GameMode.LABYRINTH -> SnakeColors.Gold
            }
            PixelToggleButton(
                label = state.gameMode.label,
                icon = modeIcon,
                activeColor = modeColor,
                onClick = onCycleMode
            )
            PixelToggleButton(
                label = if (showDPad) "PAD: ON" else "PAD: OFF",
                icon = SnakeIcons.Gamepad,
                activeColor = if (showDPad) SnakeColors.SnakeLight else SnakeColors.TextSecondary,
                onClick = onToggleDPad
            )
        }
    }
}

@Composable
private fun RightRetroControlPanel(
    isRunning: Boolean,
    showDPad: Boolean,
    soundEnabled: Boolean,
    onDirectionClick: (Direction) -> Unit,
    onTogglePause: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelActionKey(
                icon = if (isRunning) SnakeIcons.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pausar" else "Reanudar",
                tint = SnakeColors.SnakeLight,
                onClick = onTogglePause
            )
            PixelActionKey(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Reiniciar",
                tint = SnakeColors.Gold,
                onClick = onRestart
            )
            PixelActionKey(
                icon = if (soundEnabled) SnakeIcons.VolumeOn else SnakeIcons.VolumeOff,
                contentDescription = if (soundEnabled) "Silenciar" else "Activar sonido",
                tint = if (soundEnabled) SnakeColors.PortalCyan else SnakeColors.TextSecondary,
                onClick = onToggleSound
            )
        }

        AnimatedVisibility(visible = showDPad) {
            DirectionalPad(
                isRunning = isRunning,
                onDirectionClick = onDirectionClick,
                onCenterClick = onTogglePause,
                buttonSize = 52.dp
            )
        }
    }
}

@Composable
private fun PixelActionKey(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(SnakeColors.ConsolePanelLight)
            .border(2.dp, SnakeColors.PixelBorderHighlight)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun PixelStatBox(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SnakeColors.ConsolePanel)
            .border(2.dp, SnakeColors.PixelBorderMid)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                color = SnakeColors.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
        Text(
            text = value,
            color = accentColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun PixelComboBanner(
    comboCount: Int,
    progress: Float
) {
    val accent = if (comboCount >= 3) SnakeColors.ComboOrange else SnakeColors.Gold
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SnakeColors.ConsolePanel)
            .border(2.dp, accent)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "COMBO",
                color = accent,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            Text(
                text = "x$comboCount",
                color = SnakeColors.BonusGlint,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(SnakeColors.PixelBorderDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(accent)
            )
        }
    }
}

@Composable
private fun PixelSpeedMeter(
    speedLevel: Int,
    progress: Float
) {
    val totalBlocks = 8
    val activeBlocks = (1 + (progress * (totalBlocks - 1)).toInt()).coerceIn(1, totalBlocks)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SnakeColors.ConsolePanel)
            .border(2.dp, SnakeColors.PixelBorderMid)
            .padding(horizontal = 9.dp, vertical = 6.dp),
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
                    tint = SnakeColors.SnakeLight,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "VEL",
                    color = SnakeColors.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "x$speedLevel",
                color = SnakeColors.TextPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (i in 0 until totalBlocks) {
                val lit = i < activeBlocks
                val blockColor = when {
                    !lit -> SnakeColors.PixelBorderDark
                    i < 4 -> SnakeColors.SnakeMid
                    i < 6 -> SnakeColors.Gold
                    else -> SnakeColors.AppleMid
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(blockColor)
                )
            }
        }
    }
}

@Composable
private fun PixelToggleButton(
    label: String,
    icon: ImageVector,
    activeColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SnakeColors.ConsolePanel)
            .border(2.dp, activeColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = activeColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            color = SnakeColors.TextPrimary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
