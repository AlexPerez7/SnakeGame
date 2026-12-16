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
    val gridSize: Int = DEFAULT_GRID_SIZE,
    val snake: List<GridPoint> = emptyList(),
    val direction: Direction = Direction.RIGHT,
    val food: GridPoint? = null,
    val score: Int = 0,
    val highScore: Int = 0,
    val tickDelayMs: Long = INITIAL_TICK_DELAY_MS,
    val status: GameStatus = GameStatus.READY,
    val wrapWalls: Boolean = true,
    val isNewRecord: Boolean = false
) {
    val speedLevel: Int
        get() = (((INITIAL_TICK_DELAY_MS - tickDelayMs) / SPEED_STEP_MS).toInt() + 1).coerceAtLeast(1)

    companion object {
        const val DEFAULT_GRID_SIZE = 20
        const val INITIAL_TICK_DELAY_MS = 160L
        const val MIN_TICK_DELAY_MS = 65L
        const val SPEED_STEP_MS = 5L
    }
}

data class TickResult(
    val state: SnakeGameState,
    val event: GameEvent
)
