package com.alexperez.snakegame.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SnakeGameEngineTest {

    @Test
    fun initialStatePlacesSnakeAndValidFoodInLandscapeGrid() {
        val engine = SnakeGameEngine(random = Random(42))
        val state = engine.currentState

        assertEquals(SnakeGameState.DEFAULT_GRID_WIDTH, state.gridWidth)
        assertEquals(SnakeGameState.DEFAULT_GRID_HEIGHT, state.gridHeight)
        assertEquals(GameMode.PORTAL, state.gameMode)
        assertEquals(GameStatus.READY, state.status)
        assertEquals(3, state.snake.size)
        assertEquals(state.snake, state.previousSnake)
        assertEquals(Direction.RIGHT, state.direction)
        assertEquals(0, state.score)
        assertNotNull(state.food)
        assertFalse(state.food!! in state.snake)
    }

    @Test
    fun directionInputStartsGameAndPreventsImmediateReversal() {
        val engine = SnakeGameEngine(gridSize = 10, random = Random(1))
        val initialHead = engine.currentState.snake.first()

        engine.enqueueDirection(Direction.LEFT)
        assertEquals(GameStatus.RUNNING, engine.currentState.status)

        val result = engine.tick()
        assertEquals(Direction.RIGHT, result.state.direction)
        assertEquals(GridPoint(initialHead.x + 1, initialHead.y), result.state.snake.first())
    }

    @Test
    fun inputBufferExecutesTwoRapidTurnsAcrossConsecutiveTicks() {
        val engine = SnakeGameEngine(gridSize = 10, random = Random(1))
        engine.start()
        val startHead = engine.currentState.snake.first()

        engine.enqueueDirection(Direction.UP)
        engine.enqueueDirection(Direction.LEFT)

        val firstTick = engine.tick().state
        assertEquals(Direction.UP, firstTick.direction)
        assertEquals(GridPoint(startHead.x, startHead.y - 1), firstTick.snake.first())

        val secondTick = engine.tick().state
        assertEquals(Direction.LEFT, secondTick.direction)
        assertEquals(GridPoint(startHead.x - 1, startHead.y - 1), secondTick.snake.first())
    }

    @Test
    fun wrapWallsWrapsAcrossRectangularHorizontalEdges() {
        val engine = SnakeGameEngine(gridWidth = 8, gridHeight = 5, random = Random(1))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 8,
                gridHeight = 5,
                gameMode = GameMode.PORTAL,
                snake = listOf(GridPoint(7, 2), GridPoint(6, 2), GridPoint(5, 2)),
                direction = Direction.RIGHT,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING
            )
        )

        val wrappedRight = engine.tick()
        assertEquals(GameStatus.RUNNING, wrappedRight.state.status)
        assertEquals(GridPoint(0, 2), wrappedRight.state.snake.first())
        assertEquals(GridPoint(7, 2), wrappedRight.state.previousSnake.first())
    }

    @Test
    fun solidWallsCauseGameOverWhenHittingBorder() {
        val engine = SnakeGameEngine(gridWidth = 8, gridHeight = 5, random = Random(1))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 8,
                gridHeight = 5,
                gameMode = GameMode.WALLS,
                snake = listOf(GridPoint(7, 2), GridPoint(6, 2), GridPoint(5, 2)),
                direction = Direction.RIGHT,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING
            )
        )

        val result = engine.tick()
        assertEquals(GameStatus.GAME_OVER, result.state.status)
        assertEquals(GameEvent.GAME_OVER, result.event)
    }

    @Test
    fun eatingFoodGrowsSnakeRecordsPopupAndAccelerates() {
        val engine = SnakeGameEngine(
            gridSize = 10,
            initialDelayMs = 155L,
            minDelayMs = 65L,
            speedStepMs = 5L,
            random = Random(1)
        )
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 10,
                gridHeight = 10,
                gameMode = GameMode.PORTAL,
                snake = listOf(GridPoint(3, 3), GridPoint(2, 3), GridPoint(1, 3)),
                direction = Direction.RIGHT,
                food = GridPoint(4, 3),
                score = 0,
                highScore = 0,
                tickDelayMs = 155L,
                status = GameStatus.RUNNING
            )
        )

        val result = engine.tick()
        assertEquals(GameEvent.ATE_FOOD, result.event)
        assertEquals(4, result.state.snake.size)
        assertEquals(GridPoint(4, 3), result.state.lastEatenFood)
        assertEquals(1, result.state.score)
        assertEquals(1, result.state.highScore)
        assertEquals(1, result.state.comboCount)
        assertEquals(1, result.state.lastScorePopup?.points)
        assertTrue(result.state.isNewRecord)
        assertEquals(150L, result.state.tickDelayMs)
        assertNotNull(result.state.food)
        assertFalse(result.state.food!! in result.state.snake)
    }

    @Test
    fun streakComboMultipliesPointsAndExpiresAfterWindow() {
        val engine = SnakeGameEngine(gridSize = 12, random = Random(1))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 12,
                gridHeight = 12,
                gameMode = GameMode.PORTAL,
                snake = listOf(GridPoint(3, 5), GridPoint(2, 5), GridPoint(1, 5)),
                direction = Direction.RIGHT,
                food = GridPoint(4, 5),
                comboCount = 2,
                comboTicksRemaining = 5,
                score = 3,
                highScore = 3,
                status = GameStatus.RUNNING
            )
        )

        val comboEat = engine.tick()
        assertEquals(3, comboEat.state.comboCount)
        assertEquals(6, comboEat.state.score) // 3 + (1 * 3)
        assertEquals(3, comboEat.state.lastScorePopup?.points)
        assertEquals(SnakeGameState.COMBO_WINDOW_TICKS, comboEat.state.comboTicksRemaining)

        // Advance past combo window without eating -> combo resets to 0
        engine.setStateForTesting(
            comboEat.state.copy(
                food = GridPoint(0, 0),
                comboTicksRemaining = 1
            )
        )
        val expired = engine.tick()
        assertEquals(0, expired.state.comboCount)
        assertEquals(0, expired.state.comboTicksRemaining)
    }

    @Test
    fun goldenBonusFruitSpawnsOnFifthAppleAndAwardsTripleComboPoints() {
        val engine = SnakeGameEngine(gridSize = 12, random = Random(7))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 12,
                gridHeight = 12,
                gameMode = GameMode.PORTAL,
                snake = listOf(GridPoint(3, 5), GridPoint(2, 5), GridPoint(1, 5)),
                direction = Direction.RIGHT,
                food = GridPoint(4, 5),
                applesEaten = 4,
                score = 4,
                highScore = 4,
                status = GameStatus.RUNNING
            )
        )

        val fifthApple = engine.tick()
        assertEquals(5, fifthApple.state.applesEaten)
        val spawnedBonus = fifthApple.state.bonusFood
        assertNotNull(spawnedBonus)
        assertFalse(spawnedBonus!!.position in fifthApple.state.snake)
        assertFalse(spawnedBonus.position == fifthApple.state.food)

        // Place bonus directly ahead with comboCount = 1 -> next eat becomes combo x2 -> 3 * 2 = +6 points
        engine.setStateForTesting(
            fifthApple.state.copy(
                bonusFood = BonusFood(GridPoint(5, 5), ticksRemaining = 10, maxTicks = 44),
                food = GridPoint(0, 0),
                comboCount = 1,
                comboTicksRemaining = 20
            )
        )
        val bonusEat = engine.tick()
        assertEquals(GameEvent.ATE_BONUS, bonusEat.event)
        assertNull(bonusEat.state.bonusFood)
        assertTrue(bonusEat.state.lastEatenWasBonus)
        assertEquals(2, bonusEat.state.comboCount)
        assertEquals(fifthApple.state.score + 6, bonusEat.state.score)
    }

    @Test
    fun labyrinthModeCreatesObstaclesAndTriggersGameOverOnObstacleHit() {
        val engine = SnakeGameEngine(random = Random(3))
        val labState = engine.setGameMode(GameMode.LABYRINTH, modeHighScore = 0)

        assertTrue(labState.obstacles.isNotEmpty())
        assertTrue(labState.snake.none { it in labState.obstacles })
        assertNotNull(labState.food)
        assertFalse(labState.food!! in labState.obstacles)

        val targetObstacle = labState.obstacles.first()
        engine.setStateForTesting(
            labState.copy(
                snake = listOf(
                    GridPoint(targetObstacle.x - 1, targetObstacle.y),
                    GridPoint(targetObstacle.x - 2, targetObstacle.y),
                    GridPoint(targetObstacle.x - 3, targetObstacle.y)
                ),
                direction = Direction.RIGHT,
                status = GameStatus.RUNNING
            )
        )
        val hit = engine.tick()
        assertEquals(GameStatus.GAME_OVER, hit.state.status)
        assertEquals(GameEvent.GAME_OVER, hit.event)
    }

    @Test
    fun selfCollisionTriggersGameOver() {
        val engine = SnakeGameEngine(gridSize = 8, random = Random(1))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 8,
                gridHeight = 8,
                gameMode = GameMode.PORTAL,
                snake = listOf(
                    GridPoint(3, 3),
                    GridPoint(4, 3),
                    GridPoint(4, 4),
                    GridPoint(3, 4),
                    GridPoint(2, 4)
                ),
                direction = Direction.DOWN,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING
            )
        )

        val result = engine.tick()
        assertEquals(GameStatus.GAME_OVER, result.state.status)
        assertEquals(GameEvent.GAME_OVER, result.event)
    }

    @Test
    fun movingIntoVacatedTailCellIsAllowed() {
        val engine = SnakeGameEngine(gridSize = 6, random = Random(1))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 6,
                gridHeight = 6,
                gameMode = GameMode.PORTAL,
                snake = listOf(
                    GridPoint(2, 2),
                    GridPoint(3, 2),
                    GridPoint(3, 3),
                    GridPoint(2, 3)
                ),
                direction = Direction.DOWN,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING
            )
        )

        val result = engine.tick()
        assertEquals(GameStatus.RUNNING, result.state.status)
        assertEquals(GridPoint(2, 3), result.state.snake.first())
    }

    @Test
    fun fillingEntireBoardTriggersWinState() {
        val engine = SnakeGameEngine(gridSize = 2, random = Random(1))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 2,
                gridHeight = 2,
                gameMode = GameMode.WALLS,
                snake = listOf(
                    GridPoint(0, 0),
                    GridPoint(0, 1),
                    GridPoint(1, 1)
                ),
                direction = Direction.RIGHT,
                food = GridPoint(1, 0),
                score = 2,
                highScore = 2,
                status = GameStatus.RUNNING
            )
        )

        val result = engine.tick()
        assertEquals(GameStatus.WON, result.state.status)
        assertEquals(GameEvent.WON, result.event)
        assertNull(result.state.food)
        assertEquals(3, result.state.score)
        assertEquals(3, result.state.highScore)
    }

    @Test
    fun pausePreventsTicksUntilResumed() {
        val engine = SnakeGameEngine(gridSize = 10, random = Random(1))
        engine.start()
        engine.pause()
        val pausedSnake = engine.currentState.snake

        val tickWhilePaused = engine.tick()
        assertEquals(GameStatus.PAUSED, tickWhilePaused.state.status)
        assertEquals(pausedSnake, tickWhilePaused.state.snake)

        engine.togglePause()
        assertEquals(GameStatus.RUNNING, engine.currentState.status)
    }
}
