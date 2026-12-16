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
                snake = listOf(GridPoint(7, 2), GridPoint(6, 2), GridPoint(5, 2)),
                direction = Direction.RIGHT,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING,
                wrapWalls = true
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
                snake = listOf(GridPoint(7, 2), GridPoint(6, 2), GridPoint(5, 2)),
                direction = Direction.RIGHT,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING,
                wrapWalls = false
            )
        )

        val result = engine.tick()
        assertEquals(GameStatus.GAME_OVER, result.state.status)
        assertEquals(GameEvent.GAME_OVER, result.event)
    }

    @Test
    fun eatingFoodGrowsSnakeRecordsLastEatenFoodAndAccelerates() {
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
                snake = listOf(GridPoint(3, 3), GridPoint(2, 3), GridPoint(1, 3)),
                direction = Direction.RIGHT,
                food = GridPoint(4, 3),
                score = 0,
                highScore = 0,
                tickDelayMs = 155L,
                status = GameStatus.RUNNING,
                wrapWalls = true
            )
        )

        val result = engine.tick()
        assertEquals(GameEvent.ATE_FOOD, result.event)
        assertEquals(4, result.state.snake.size)
        assertEquals(GridPoint(4, 3), result.state.lastEatenFood)
        assertEquals(1, result.state.score)
        assertEquals(1, result.state.highScore)
        assertTrue(result.state.isNewRecord)
        assertEquals(150L, result.state.tickDelayMs)
        assertNotNull(result.state.food)
        assertFalse(result.state.food!! in result.state.snake)
    }

    @Test
    fun selfCollisionTriggersGameOver() {
        val engine = SnakeGameEngine(gridSize = 8, random = Random(1))
        engine.setStateForTesting(
            SnakeGameState(
                gridWidth = 8,
                gridHeight = 8,
                snake = listOf(
                    GridPoint(3, 3),
                    GridPoint(4, 3),
                    GridPoint(4, 4),
                    GridPoint(3, 4),
                    GridPoint(2, 4)
                ),
                direction = Direction.DOWN,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING,
                wrapWalls = true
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
                snake = listOf(
                    GridPoint(2, 2),
                    GridPoint(3, 2),
                    GridPoint(3, 3),
                    GridPoint(2, 3)
                ),
                direction = Direction.DOWN,
                food = GridPoint(0, 0),
                status = GameStatus.RUNNING,
                wrapWalls = true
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
                snake = listOf(
                    GridPoint(0, 0),
                    GridPoint(0, 1),
                    GridPoint(1, 1)
                ),
                direction = Direction.RIGHT,
                food = GridPoint(1, 0),
                score = 2,
                highScore = 2,
                status = GameStatus.RUNNING,
                wrapWalls = false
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
