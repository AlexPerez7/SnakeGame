package com.alexperez.snakegame.game

data class GridPoint(
    val x: Int,
    val y: Int
)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: Direction): Boolean =
        (this == UP && other == DOWN) ||
            (this == DOWN && other == UP) ||
            (this == LEFT && other == RIGHT) ||
            (this == RIGHT && other == LEFT)
}

enum class GameStatus {
    READY,
    RUNNING,
    PAUSED,
    GAME_OVER,
    WON
}

enum class GameEvent {
    NONE,
    ATE_FOOD,
    GAME_OVER,
    WON
}

data class SnakeGameState(
    val gridWidth: Int = DEFAULT_GRID_WIDTH,
    val gridHeight: Int = DEFAULT_GRID_HEIGHT,
    val snake: List<GridPoint> = emptyList(),
    val previousSnake: List<GridPoint> = emptyList(),
    val direction: Direction = Direction.RIGHT,
    val food: GridPoint? = null,
    val lastEatenFood: GridPoint? = null,
    val score: Int = 0,
    val highScore: Int = 0,
    val tickDelayMs: Long = INITIAL_TICK_DELAY_MS,
    val tickCount: Long = 0L,
    val status: GameStatus = GameStatus.READY,
    val wrapWalls: Boolean = true,
    val isNewRecord: Boolean = false
) {
    val speedLevel: Int
        get() = (((INITIAL_TICK_DELAY_MS - tickDelayMs) / SPEED_STEP_MS).toInt() + 1).coerceAtLeast(1)

    val speedProgress: Float
        get() {
            val range = (INITIAL_TICK_DELAY_MS - MIN_TICK_DELAY_MS).coerceAtLeast(1L)
            return ((INITIAL_TICK_DELAY_MS - tickDelayMs).toFloat() / range.toFloat()).coerceIn(0f, 1f)
        }

    companion object {
        const val DEFAULT_GRID_WIDTH = 24
        const val DEFAULT_GRID_HEIGHT = 18
        const val INITIAL_TICK_DELAY_MS = 155L
        const val MIN_TICK_DELAY_MS = 65L
        const val SPEED_STEP_MS = 5L
    }
}

data class TickResult(
    val state: SnakeGameState,
    val event: GameEvent
)
