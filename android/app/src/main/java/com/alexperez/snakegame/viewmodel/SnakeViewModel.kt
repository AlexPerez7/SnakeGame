package com.alexperez.snakegame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
    private val engine = SnakeGameEngine()

    private val _gameState = MutableStateFlow(
        engine.reset(
            highScore = preferences.getHighScore(),
            wrapWalls = preferences.isWrapWallsEnabled(),
            autoStart = false
        )
    )
    val gameState: StateFlow<SnakeGameState> = _gameState.asStateFlow()

    private val _showDPad = MutableStateFlow(preferences.isDPadVisible())
    val showDPad: StateFlow<Boolean> = _showDPad.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var gameLoopJob: Job? = null

    fun onDirectionInput(direction: Direction) {
        val wasRunning = _gameState.value.status == GameStatus.RUNNING
        val updated = engine.enqueueDirection(direction)
        _gameState.value = updated
        if (!wasRunning && updated.status == GameStatus.RUNNING) {
            ensureGameLoopRunning()
        }
    }

    fun startOrResume() {
        val updated = engine.start()
        _gameState.value = updated
        if (updated.status == GameStatus.RUNNING) {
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
        val updated = engine.reset(
            highScore = maxOf(preferences.getHighScore(), _gameState.value.highScore),
            wrapWalls = _gameState.value.wrapWalls,
            autoStart = autoStart
        )
        _gameState.value = updated
        if (autoStart) {
            ensureGameLoopRunning()
        }
    }

    fun toggleWrapWalls() {
        val newValue = !_gameState.value.wrapWalls
        preferences.setWrapWallsEnabled(newValue)
        _gameState.value = engine.setWrapWalls(newValue)
    }

    fun toggleDPad() {
        val newValue = !_showDPad.value
        preferences.setDPadVisible(newValue)
        _showDPad.value = newValue
    }

    private fun ensureGameLoopRunning() {
        if (gameLoopJob?.isActive == true) return
        gameLoopJob = viewModelScope.launch {
            while (isActive && _gameState.value.status == GameStatus.RUNNING) {
                delay(_gameState.value.tickDelayMs)
                if (_gameState.value.status != GameStatus.RUNNING) break

                val result = engine.tick()
                _gameState.value = result.state

                if (result.state.highScore > preferences.getHighScore()) {
                    preferences.saveHighScore(result.state.highScore)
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
        super.onCleared()
    }
}
