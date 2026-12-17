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

enum class GameMode(val label: String) {
    PORTAL("PORTAL"),
    WALLS("MUROS"),
    LABYRINTH("LABERINTO");

    fun next(): GameMode = when (this) {
        PORTAL -> WALLS
        WALLS -> LABYRINTH
        LABYRINTH -> PORTAL
    }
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
    ATE_BONUS,
    GAME_OVER,
    WON
}

data class BonusFood(
    val position: GridPoint,
    val ticksRemaining: Int,
    val maxTicks: Int
) {
    val progress: Float
        get() = (ticksRemaining.toFloat() / maxTicks.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

data class ScorePopup(
    val position: GridPoint,
    val points: Int,
    val isBonus: Boolean,
    val combo: Int,
    val tickId: Long
)

data class SnakeGameState(
    val gridWidth: Int = DEFAULT_GRID_WIDTH,
    val gridHeight: Int = DEFAULT_GRID_HEIGHT,
    val gameMode: GameMode = GameMode.PORTAL,
    val obstacles: Set<GridPoint> = emptySet(),
    val snake: List<GridPoint> = emptyList(),
    val previousSnake: List<GridPoint> = emptyList(),
    val direction: Direction = Direction.RIGHT,
    val food: GridPoint? = null,
    val bonusFood: BonusFood? = null,
    val lastEatenFood: GridPoint? = null,
    val lastEatenWasBonus: Boolean = false,
    val lastScorePopup: ScorePopup? = null,
    val applesEaten: Int = 0,
    val comboCount: Int = 0,
    val comboTicksRemaining: Int = 0,
    val score: Int = 0,
    val highScore: Int = 0,
    val tickDelayMs: Long = INITIAL_TICK_DELAY_MS,
    val tickCount: Long = 0L,
    val status: GameStatus = GameStatus.READY,
    val isNewRecord: Boolean = false
) {
    val wrapWalls: Boolean
        get() = gameMode == GameMode.PORTAL

    val speedLevel: Int
        get() = (((INITIAL_TICK_DELAY_MS - tickDelayMs) / SPEED_STEP_MS).toInt() + 1).coerceAtLeast(1)

    val speedProgress: Float
        get() {
            val range = (INITIAL_TICK_DELAY_MS - MIN_TICK_DELAY_MS).coerceAtLeast(1L)
            return ((INITIAL_TICK_DELAY_MS - tickDelayMs).toFloat() / range.toFloat()).coerceIn(0f, 1f)
        }

    val comboProgress: Float
        get() = if (comboCount <= 1 || comboTicksRemaining <= 0) {
            0f
        } else {
            (comboTicksRemaining.toFloat() / COMBO_WINDOW_TICKS.toFloat()).coerceIn(0f, 1f)
        }

    companion object {
        const val DEFAULT_GRID_WIDTH = 24
        const val DEFAULT_GRID_HEIGHT = 18
        const val INITIAL_TICK_DELAY_MS = 155L
        const val MIN_TICK_DELAY_MS = 65L
        const val SPEED_STEP_MS = 5L
        const val COMBO_WINDOW_TICKS = 32
        const val MAX_COMBO = 4
        const val BONUS_SPAWN_EVERY_APPLES = 5
        const val BONUS_LIFETIME_TICKS = 44
        const val BONUS_BASE_POINTS = 3
    }
}

data class TickResult(
    val state: SnakeGameState,
    val event: GameEvent
)
