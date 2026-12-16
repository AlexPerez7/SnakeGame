package com.alexperez.snakegame.game

import kotlin.random.Random

/**
 * Pure Kotlin game engine for Snake.
 * Keeps gameplay deterministic and unit-testable outside the Android framework.
 */
class SnakeGameEngine(
    private val gridSize: Int = SnakeGameState.DEFAULT_GRID_SIZE,
    private val initialDelayMs: Long = SnakeGameState.INITIAL_TICK_DELAY_MS,
    private val minDelayMs: Long = SnakeGameState.MIN_TICK_DELAY_MS,
    private val speedStepMs: Long = SnakeGameState.SPEED_STEP_MS,
    private val random: Random = Random.Default
) {
    private val directionQueue = ArrayDeque<Direction>()
    private var state: SnakeGameState = createInitialState(highScore = 0, wrapWalls = true)

    val currentState: SnakeGameState
        get() = state

    fun reset(
        highScore: Int = state.highScore,
        wrapWalls: Boolean = state.wrapWalls,
        autoStart: Boolean = false
    ): SnakeGameState {
        directionQueue.clear()
        state = createInitialState(
            highScore = maxOf(highScore, state.highScore),
            wrapWalls = wrapWalls,
            initialStatus = if (autoStart) GameStatus.RUNNING else GameStatus.READY
        )
        return state
    }

    fun start(): SnakeGameState {
        if (state.status == GameStatus.READY || state.status == GameStatus.PAUSED) {
            state = state.copy(status = GameStatus.RUNNING)
        } else if (state.status == GameStatus.GAME_OVER || state.status == GameStatus.WON) {
            return reset(highScore = state.highScore, wrapWalls = state.wrapWalls, autoStart = true)
        }
        return state
    }

    fun pause(): SnakeGameState {
        if (state.status == GameStatus.RUNNING) {
            state = state.copy(status = GameStatus.PAUSED)
        }
        return state
    }

    fun togglePause(): SnakeGameState = when (state.status) {
        GameStatus.RUNNING -> pause()
        GameStatus.PAUSED, GameStatus.READY -> start()
        GameStatus.GAME_OVER, GameStatus.WON -> start()
    }

    fun setWrapWalls(wrapWalls: Boolean): SnakeGameState {
        if (state.wrapWalls == wrapWalls) return state
        state = state.copy(wrapWalls = wrapWalls)
        return state
    }

    fun enqueueDirection(requested: Direction): SnakeGameState {
        if (state.status == GameStatus.READY) {
            state = state.copy(status = GameStatus.RUNNING)
        }
        if (state.status != GameStatus.RUNNING) return state

        val referenceDirection = directionQueue.lastOrNull() ?: state.direction
        if (requested == referenceDirection || requested.isOpposite(referenceDirection)) {
            return state
        }
        if (directionQueue.size < MAX_BUFFERED_INPUTS) {
            directionQueue.addLast(requested)
        }
        return state
    }

    fun tick(): TickResult {
        if (state.status != GameStatus.RUNNING) {
            return TickResult(state, GameEvent.NONE)
        }

        val activeDirection = directionQueue.removeFirstOrNull() ?: state.direction
        val currentHead = state.snake.first()
        val rawNextX = currentHead.x + activeDirection.dx
        val rawNextY = currentHead.y + activeDirection.dy

        val nextHead = if (state.wrapWalls) {
            GridPoint(
                x = Math.floorMod(rawNextX, gridSize),
                y = Math.floorMod(rawNextY, gridSize)
            )
        } else {
            if (rawNextX !in 0 until gridSize || rawNextY !in 0 until gridSize) {
                state = state.copy(
                    direction = activeDirection,
                    status = GameStatus.GAME_OVER
                )
                return TickResult(state, GameEvent.GAME_OVER)
            }
            GridPoint(rawNextX, rawNextY)
        }

        val ateFood = state.food == nextHead
        // If not eating, the tail vacates its cell on this tick so moving into it is valid.
        val occupiedBody = if (ateFood) state.snake else state.snake.dropLast(1)
        if (nextHead in occupiedBody) {
            state = state.copy(
                direction = activeDirection,
                status = GameStatus.GAME_OVER
            )
            return TickResult(state, GameEvent.GAME_OVER)
        }

        val updatedSnake = buildList(state.snake.size + if (ateFood) 1 else 0) {
            add(nextHead)
            addAll(if (ateFood) state.snake else state.snake.dropLast(1))
        }

        if (!ateFood) {
            state = state.copy(
                snake = updatedSnake,
                direction = activeDirection
            )
            return TickResult(state, GameEvent.NONE)
        }

        val newScore = state.score + 1
        val beatRecord = newScore > state.highScore
        val newHighScore = if (beatRecord) newScore else state.highScore
        val nextDelay = (state.tickDelayMs - speedStepMs).coerceAtLeast(minDelayMs)
        val nextFood = spawnFood(updatedSnake)

        val newStatus = if (nextFood == null) GameStatus.WON else GameStatus.RUNNING
        val event = if (nextFood == null) GameEvent.WON else GameEvent.ATE_FOOD

        state = state.copy(
            snake = updatedSnake,
            direction = activeDirection,
            food = nextFood,
            score = newScore,
            highScore = newHighScore,
            tickDelayMs = nextDelay,
            status = newStatus,
            isNewRecord = state.isNewRecord || beatRecord
        )
        return TickResult(state, event)
    }

    internal fun setStateForTesting(customState: SnakeGameState) {
        directionQueue.clear()
        state = customState
    }

    private fun createInitialState(
        highScore: Int,
        wrapWalls: Boolean,
        initialStatus: GameStatus = GameStatus.READY
    ): SnakeGameState {
        val centerY = gridSize / 2
        val headX = (gridSize / 2).coerceAtLeast(2)
        val initialSnake = listOf(
            GridPoint(headX, centerY),
            GridPoint(headX - 1, centerY),
            GridPoint(headX - 2, centerY)
        )
        return SnakeGameState(
            gridSize = gridSize,
            snake = initialSnake,
            direction = Direction.RIGHT,
            food = spawnFood(initialSnake),
            score = 0,
            highScore = highScore,
            tickDelayMs = initialDelayMs,
            status = initialStatus,
            wrapWalls = wrapWalls,
            isNewRecord = false
        )
    }

    private fun spawnFood(occupied: List<GridPoint>): GridPoint? {
        val occupiedSet = occupied.toHashSet()
        val totalCells = gridSize * gridSize
        if (occupiedSet.size >= totalCells) return null

        val freeCells = ArrayList<GridPoint>(totalCells - occupiedSet.size)
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                val point = GridPoint(x, y)
                if (point !in occupiedSet) {
                    freeCells.add(point)
                }
            }
        }
        return freeCells[random.nextInt(freeCells.size)]
    }

    companion object {
        private const val MAX_BUFFERED_INPUTS = 2
    }
}
