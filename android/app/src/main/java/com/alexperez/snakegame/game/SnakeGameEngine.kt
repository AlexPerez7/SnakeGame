package com.alexperez.snakegame.game

import kotlin.random.Random

/**
 * Pure Kotlin game engine for Snake supporting horizontal rectangular grids,
 * 3 game modes (Portal, Solid Walls, Labyrinth with obstacles), timed golden bonus fruit,
 * and a streak combo multiplier.
 */
class SnakeGameEngine(
    private val gridWidth: Int = SnakeGameState.DEFAULT_GRID_WIDTH,
    private val gridHeight: Int = SnakeGameState.DEFAULT_GRID_HEIGHT,
    private val initialDelayMs: Long = SnakeGameState.INITIAL_TICK_DELAY_MS,
    private val minDelayMs: Long = SnakeGameState.MIN_TICK_DELAY_MS,
    private val speedStepMs: Long = SnakeGameState.SPEED_STEP_MS,
    private val random: Random = Random.Default
) {
    constructor(
        gridSize: Int,
        initialDelayMs: Long = SnakeGameState.INITIAL_TICK_DELAY_MS,
        minDelayMs: Long = SnakeGameState.MIN_TICK_DELAY_MS,
        speedStepMs: Long = SnakeGameState.SPEED_STEP_MS,
        random: Random = Random.Default
    ) : this(
        gridWidth = gridSize,
        gridHeight = gridSize,
        initialDelayMs = initialDelayMs,
        minDelayMs = minDelayMs,
        speedStepMs = speedStepMs,
        random = random
    )

    private val directionQueue = ArrayDeque<Direction>()
    private var state: SnakeGameState = createInitialState(highScore = 0, gameMode = GameMode.PORTAL)

    val currentState: SnakeGameState
        get() = state

    fun reset(
        highScore: Int = state.highScore,
        gameMode: GameMode = state.gameMode,
        autoStart: Boolean = false
    ): SnakeGameState {
        directionQueue.clear()
        val preservedHigh = if (gameMode == state.gameMode) {
            maxOf(highScore, state.highScore)
        } else {
            highScore
        }
        state = createInitialState(
            highScore = preservedHigh,
            gameMode = gameMode,
            initialStatus = if (autoStart) GameStatus.RUNNING else GameStatus.READY
        )
        return state
    }

    fun start(): SnakeGameState {
        if (state.status == GameStatus.READY || state.status == GameStatus.PAUSED) {
            state = state.copy(status = GameStatus.RUNNING)
        } else if (state.status == GameStatus.GAME_OVER || state.status == GameStatus.WON) {
            return reset(highScore = state.highScore, gameMode = state.gameMode, autoStart = true)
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

    fun setGameMode(gameMode: GameMode, modeHighScore: Int): SnakeGameState {
        if (state.gameMode == gameMode) return state
        return reset(highScore = modeHighScore, gameMode = gameMode, autoStart = false)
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
                x = Math.floorMod(rawNextX, gridWidth),
                y = Math.floorMod(rawNextY, gridHeight)
            )
        } else {
            if (rawNextX !in 0 until gridWidth || rawNextY !in 0 until gridHeight) {
                state = state.copy(
                    previousSnake = state.snake,
                    direction = activeDirection,
                    status = GameStatus.GAME_OVER,
                    lastEatenFood = null,
                    lastEatenWasBonus = false
                )
                return TickResult(state, GameEvent.GAME_OVER)
            }
            GridPoint(rawNextX, rawNextY)
        }

        // Obstacle collision (Labyrinth mode)
        if (nextHead in state.obstacles) {
            state = state.copy(
                previousSnake = state.snake,
                direction = activeDirection,
                status = GameStatus.GAME_OVER,
                lastEatenFood = null,
                lastEatenWasBonus = false
            )
            return TickResult(state, GameEvent.GAME_OVER)
        }

        val ateRegularFood = state.food == nextHead
        val ateBonusFood = state.bonusFood?.position == nextHead
        val grew = ateRegularFood || ateBonusFood

        val occupiedBody = if (grew) state.snake else state.snake.dropLast(1)
        if (nextHead in occupiedBody) {
            state = state.copy(
                previousSnake = state.snake,
                direction = activeDirection,
                status = GameStatus.GAME_OVER,
                lastEatenFood = null,
                lastEatenWasBonus = false
            )
            return TickResult(state, GameEvent.GAME_OVER)
        }

        val updatedSnake = buildList(state.snake.size + if (grew) 1 else 0) {
            add(nextHead)
            addAll(if (grew) state.snake else state.snake.dropLast(1))
        }

        val nextTickCount = state.tickCount + 1L

        // Decrement active bonus fruit countdown if not eaten on this tick
        val tickedBonus = if (ateBonusFood) {
            null
        } else {
            state.bonusFood?.let { current ->
                val remaining = current.ticksRemaining - 1
                if (remaining > 0) current.copy(ticksRemaining = remaining) else null
            }
        }

        if (!grew) {
            val nextComboTicks = (state.comboTicksRemaining - 1).coerceAtLeast(0)
            val nextComboCount = if (nextComboTicks > 0) state.comboCount else 0
            state = state.copy(
                snake = updatedSnake,
                previousSnake = state.snake,
                direction = activeDirection,
                bonusFood = tickedBonus,
                lastEatenFood = null,
                lastEatenWasBonus = false,
                comboCount = nextComboCount,
                comboTicksRemaining = nextComboTicks,
                tickCount = nextTickCount
            )
            return TickResult(state, GameEvent.NONE)
        }

        // Compute streak combo multiplier (1..4)
        val nextComboCount = if (state.comboTicksRemaining > 0) {
            (state.comboCount + 1).coerceAtMost(SnakeGameState.MAX_COMBO)
        } else {
            1
        }
        val basePoints = if (ateBonusFood) SnakeGameState.BONUS_BASE_POINTS else 1
        val pointsAwarded = basePoints * nextComboCount
        val newScore = state.score + pointsAwarded
        val beatRecord = newScore > state.highScore
        val newHighScore = if (beatRecord) newScore else state.highScore
        val newApplesEaten = if (ateRegularFood) state.applesEaten + 1 else state.applesEaten
        val nextDelay = if (ateRegularFood) {
            (state.tickDelayMs - speedStepMs).coerceAtLeast(minDelayMs)
        } else {
            state.tickDelayMs
        }

        val nextFood = if (ateRegularFood) {
            spawnFreeCell(
                snake = updatedSnake,
                obstacles = state.obstacles,
                extraBlocked = tickedBonus?.position
            )
        } else {
            state.food
        }

        // Spawn a timed Golden Bonus Fruit every 5 regular apples if none is active
        val nextBonus = if (
            ateRegularFood &&
            newApplesEaten % SnakeGameState.BONUS_SPAWN_EVERY_APPLES == 0 &&
            tickedBonus == null &&
            nextFood != null
        ) {
            spawnFreeCell(
                snake = updatedSnake,
                obstacles = state.obstacles,
                extraBlocked = nextFood
            )?.let { bonusPos ->
                BonusFood(
                    position = bonusPos,
                    ticksRemaining = SnakeGameState.BONUS_LIFETIME_TICKS,
                    maxTicks = SnakeGameState.BONUS_LIFETIME_TICKS
                )
            }
        } else {
            tickedBonus
        }

        val boardFilled = nextFood == null
        val newStatus = if (boardFilled) GameStatus.WON else GameStatus.RUNNING
        val event = when {
            boardFilled -> GameEvent.WON
            ateBonusFood -> GameEvent.ATE_BONUS
            else -> GameEvent.ATE_FOOD
        }

        state = state.copy(
            snake = updatedSnake,
            previousSnake = state.snake,
            direction = activeDirection,
            food = nextFood,
            bonusFood = nextBonus,
            lastEatenFood = nextHead,
            lastEatenWasBonus = ateBonusFood,
            lastScorePopup = ScorePopup(
                position = nextHead,
                points = pointsAwarded,
                isBonus = ateBonusFood,
                combo = nextComboCount,
                tickId = nextTickCount
            ),
            applesEaten = newApplesEaten,
            comboCount = nextComboCount,
            comboTicksRemaining = SnakeGameState.COMBO_WINDOW_TICKS,
            score = newScore,
            highScore = newHighScore,
            tickDelayMs = nextDelay,
            tickCount = nextTickCount,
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
        gameMode: GameMode,
        initialStatus: GameStatus = GameStatus.READY
    ): SnakeGameState {
        val centerY = gridHeight / 2
        val headX = (gridWidth / 2).coerceAtLeast(2)
        val initialSnake = listOf(
            GridPoint(headX, centerY),
            GridPoint(headX - 1, centerY),
            GridPoint(headX - 2, centerY)
        )
        val obstacles = if (gameMode == GameMode.LABYRINTH) {
            buildLabyrinthObstacles(gridWidth, gridHeight, initialSnake)
        } else {
            emptySet()
        }
        return SnakeGameState(
            gridWidth = gridWidth,
            gridHeight = gridHeight,
            gameMode = gameMode,
            obstacles = obstacles,
            snake = initialSnake,
            previousSnake = initialSnake,
            direction = Direction.RIGHT,
            food = spawnFreeCell(snake = initialSnake, obstacles = obstacles),
            bonusFood = null,
            lastEatenFood = null,
            lastEatenWasBonus = false,
            lastScorePopup = null,
            applesEaten = 0,
            comboCount = 0,
            comboTicksRemaining = 0,
            score = 0,
            highScore = highScore,
            tickDelayMs = initialDelayMs,
            tickCount = 0L,
            status = initialStatus,
            isNewRecord = false
        )
    }

    private fun spawnFreeCell(
        snake: List<GridPoint>,
        obstacles: Set<GridPoint>,
        extraBlocked: GridPoint? = null
    ): GridPoint? {
        val blocked = HashSet<GridPoint>(snake.size + obstacles.size + 1)
        blocked.addAll(snake)
        blocked.addAll(obstacles)
        if (extraBlocked != null) blocked.add(extraBlocked)

        val totalCells = gridWidth * gridHeight
        if (blocked.size >= totalCells) return null

        val freeCells = ArrayList<GridPoint>(totalCells - blocked.size)
        for (y in 0 until gridHeight) {
            for (x in 0 until gridWidth) {
                val point = GridPoint(x, y)
                if (point !in blocked) {
                    freeCells.add(point)
                }
            }
        }
        return freeCells[random.nextInt(freeCells.size)]
    }

    companion object {
        private const val MAX_BUFFERED_INPUTS = 2

        /**
         * Generates a symmetric, dead-end-free 16-bit arena layout with wide corridors
         * and a guaranteed clear spawn runway in the center.
         */
        fun buildLabyrinthObstacles(
            width: Int,
            height: Int,
            spawnSnake: List<GridPoint>
        ): Set<GridPoint> {
            if (width < 12 || height < 10) return emptySet()

            val points = linkedSetOf<GridPoint>()
            val leftX = 4
            val rightX = width - 5
            val topY = 3
            val bottomY = height - 4

            // 4 symmetric L-shaped stone corner fortresses (wide 3-4 tile outer & inner corridors)
            for (dx in 0..2) {
                points.add(GridPoint(leftX + dx, topY))
                points.add(GridPoint(rightX - dx, topY))
                points.add(GridPoint(leftX + dx, bottomY))
                points.add(GridPoint(rightX - dx, bottomY))
            }
            for (dy in 1..2) {
                points.add(GridPoint(leftX, topY + dy))
                points.add(GridPoint(rightX, topY + dy))
                points.add(GridPoint(leftX, bottomY - dy))
                points.add(GridPoint(rightX, bottomY - dy))
            }

            // 2 short central top/bottom tactical dividers (keeps center spawn row completely open)
            val midLeft = (width / 2) - 1
            val midRight = width / 2
            points.add(GridPoint(midLeft, topY + 1))
            points.add(GridPoint(midRight, topY + 1))
            points.add(GridPoint(midLeft, bottomY - 1))
            points.add(GridPoint(midRight, bottomY - 1))

            // Safety guard: never overlap the initial snake or its immediate front runway
            val protected = spawnSnake.toHashSet()
            val head = spawnSnake.first()
            for (ahead in 1..4) {
                protected.add(GridPoint((head.x + ahead).coerceAtMost(width - 1), head.y))
            }
            points.removeAll(protected)
            return points
        }
    }
}
