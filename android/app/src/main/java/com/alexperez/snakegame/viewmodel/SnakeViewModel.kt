package com.alexperez.snakegame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alexperez.snakegame.audio.RetroSoundEngine
import com.alexperez.snakegame.data.GamePreferences
import com.alexperez.snakegame.game.Direction
import com.alexperez.snakegame.game.GameEvent
import com.alexperez.snakegame.game.GameStatus
import com.alexperez.snakegame.game.SnakeGameEngine
import com.alexperez.snakegame.game.SnakeGameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SnakeViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = GamePreferences(application)
    private val soundEngine = RetroSoundEngine().apply {
        enabled = preferences.isSoundEnabled()
    }
    private val engine = SnakeGameEngine()

    private val initialMode = preferences.getGameMode()
    private val _gameState = MutableStateFlow(
        engine.reset(
            highScore = preferences.getHighScore(initialMode),
            gameMode = initialMode,
            autoStart = false
        )
    )
    val gameState: StateFlow<SnakeGameState> = _gameState.asStateFlow()

    private val _showDPad = MutableStateFlow(preferences.isDPadVisible())
    val showDPad: StateFlow<Boolean> = _showDPad.asStateFlow()

    private val _soundEnabled = MutableStateFlow(preferences.isSoundEnabled())
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var gameLoopJob: Job? = null

    fun onDirectionInput(direction: Direction) {
        val wasRunning = _gameState.value.status == GameStatus.RUNNING
        val wasReady = _gameState.value.status == GameStatus.READY
        val updated = engine.enqueueDirection(direction)
        _gameState.value = updated
        if (!wasRunning && updated.status == GameStatus.RUNNING) {
            if (wasReady) soundEngine.playStart()
            ensureGameLoopRunning()
        }
    }

    fun startOrResume() {
        val prevStatus = _gameState.value.status
        val updated = engine.start()
        _gameState.value = updated
        if (updated.status == GameStatus.RUNNING) {
            if (prevStatus != GameStatus.RUNNING) soundEngine.playStart()
            ensureGameLoopRunning()
        }
    }

    fun togglePause() {
        val updated = engine.togglePause()
        _gameState.value = updated
        if (updated.status == GameStatus.RUNNING) {
            ensureGameLoopRunning()
        } else {
            stopGameLoop()
        }
    }

    fun pauseIfRunning() {
        if (_gameState.value.status == GameStatus.RUNNING) {
            _gameState.value = engine.pause()
            stopGameLoop()
        }
    }

    fun restart(autoStart: Boolean = true) {
        stopGameLoop()
        val mode = _gameState.value.gameMode
        val updated = engine.reset(
            highScore = maxOf(preferences.getHighScore(mode), _gameState.value.highScore),
            gameMode = mode,
            autoStart = autoStart
        )
        _gameState.value = updated
        if (autoStart) {
            soundEngine.playStart()
            ensureGameLoopRunning()
        }
    }

    fun cycleGameMode() {
        stopGameLoop()
        val nextMode = _gameState.value.gameMode.next()
        preferences.setGameMode(nextMode)
        val modeHigh = preferences.getHighScore(nextMode)
        _gameState.value = engine.setGameMode(nextMode, modeHigh)
    }

    fun toggleDPad() {
        val newValue = !_showDPad.value
        preferences.setDPadVisible(newValue)
        _showDPad.value = newValue
    }

    fun toggleSound() {
        val newValue = !_soundEnabled.value
        preferences.setSoundEnabled(newValue)
        soundEngine.enabled = newValue
        _soundEnabled.value = newValue
        if (newValue) {
            soundEngine.playStart()
        }
    }

    private fun ensureGameLoopRunning() {
        if (gameLoopJob?.isActive == true) return
        gameLoopJob = viewModelScope.launch {
            while (isActive && _gameState.value.status == GameStatus.RUNNING) {
                delay(_gameState.value.tickDelayMs)
                if (_gameState.value.status != GameStatus.RUNNING) break

                val result = engine.tick()
                _gameState.value = result.state

                val mode = result.state.gameMode
                if (result.state.highScore > preferences.getHighScore(mode)) {
                    preferences.saveHighScore(mode, result.state.highScore)
                }

                when (result.event) {
                    GameEvent.ATE_FOOD -> soundEngine.playEat(result.state.comboCount)
                    GameEvent.ATE_BONUS -> soundEngine.playBonus()
                    GameEvent.GAME_OVER -> soundEngine.playGameOver()
                    GameEvent.WON -> soundEngine.playWin()
                    GameEvent.NONE -> Unit
                }

                if (result.event != GameEvent.NONE) {
                    _events.tryEmit(result.event)
                }

                if (result.state.status != GameStatus.RUNNING) {
                    break
                }
            }
        }
    }

    private fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    override fun onCleared() {
        stopGameLoop()
        soundEngine.release()
        super.onCleared()
    }
}
