package com.example.level2048

import kotlin.random.Random

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

enum class GameStatus {
    PLAYING, WON, LOST
}

data class GameState(
    val level: LevelConfig,
    val board: List<List<Cell>>,
    val score: Int,
    val bestScore: Int,
    val movesUsed: Int,
    val status: GameStatus
) {
    val remainingMoves: Int get() = (level.maxMoves - movesUsed).coerceAtLeast(0)
}

object GameEngine {

    fun newGame(level: LevelConfig, bestScore: Int = 0): GameState {
        val emptyBoard = MutableList(4) { MutableList(4) { Cell(CellType.EMPTY, 0) } }

        // Place preset cells
        for ((pos, cell) in level.presetCells) {
            val (r, c) = pos
            if (r in 0..3 && c in 0..3) {
                emptyBoard[r][c] = cell
            }
        }

        // Spawn initial random tiles in remaining EMPTY positions
        val initialBoard = spawnRandomTile(emptyBoard, level.initialRandomCount)

        return GameState(
            level = level,
            board = initialBoard,
            score = 0,
            bestScore = bestScore,
            movesUsed = 0,
            status = GameStatus.PLAYING
        )
    }

    fun move(state: GameState, direction: Direction): GameState {
        if (state.status != GameStatus.PLAYING) return state

        val (movedBoard, gainedScore) = slideBoard(state.board, direction)

        // Invalid slide防呆: if board unchanged, return original state
        if (movedBoard == state.board) {
            return state
        }

        val newMovesUsed = state.movesUsed + 1
        val newScore = state.score + gainedScore
        val newBestScore = maxOf(state.bestScore, newScore)

        // Step 1: Check win condition first
        val hasWon = movedBoard.any { row ->
            row.any { cell -> cell.type == CellType.NORMAL && cell.value >= state.level.targetValue }
        }

        if (hasWon) {
            return GameState(
                level = state.level,
                board = movedBoard,
                score = newScore,
                bestScore = newBestScore,
                movesUsed = newMovesUsed,
                status = GameStatus.WON
            )
        }

        // Step 2: Spawn 1 new random tile
        val finalBoard = spawnRandomTile(movedBoard, 1)

        // Step 3: Check loss condition
        val isLost = newMovesUsed >= state.level.maxMoves || !canMove(finalBoard)
        val status = if (isLost) GameStatus.LOST else GameStatus.PLAYING

        return GameState(
            level = state.level,
            board = finalBoard,
            score = newScore,
            bestScore = newBestScore,
            movesUsed = newMovesUsed,
            status = status
        )
    }

    fun canMove(board: List<List<Cell>>): Boolean {
        for (dir in Direction.entries) {
            val (testBoard, _) = slideBoard(board, dir)
            if (testBoard != board) return true
        }
        return false
    }

    private fun slideBoard(board: List<List<Cell>>, direction: Direction): Pair<List<List<Cell>>, Int> {
        var totalGainedScore = 0

        val transformedBoard: List<List<Cell>> = when (direction) {
            Direction.LEFT -> {
                board.map { row ->
                    val (resRow, score) = slideLineLeft(row)
                    totalGainedScore += score
                    resRow
                }
            }
            Direction.RIGHT -> {
                board.map { row ->
                    val (resRow, score) = slideLineLeft(row.reversed())
                    totalGainedScore += score
                    resRow.reversed()
                }
            }
            Direction.UP -> {
                val newMatrix = MutableList(4) { MutableList(4) { Cell(CellType.EMPTY, 0) } }
                for (c in 0 until 4) {
                    val colLine = List(4) { r -> board[r][c] }
                    val (resCol, score) = slideLineLeft(colLine)
                    totalGainedScore += score
                    for (r in 0 until 4) {
                        newMatrix[r][c] = resCol[r]
                    }
                }
                newMatrix
            }
            Direction.DOWN -> {
                val newMatrix = MutableList(4) { MutableList(4) { Cell(CellType.EMPTY, 0) } }
                for (c in 0 until 4) {
                    val colLine = List(4) { r -> board[r][c] }.reversed()
                    val (resCol, score) = slideLineLeft(colLine)
                    totalGainedScore += score
                    val unreversed = resCol.reversed()
                    for (r in 0 until 4) {
                        newMatrix[r][c] = unreversed[r]
                    }
                }
                newMatrix
            }
        }

        return Pair(transformedBoard, totalGainedScore)
    }

    private fun slideLineLeft(line: List<Cell>): Pair<List<Cell>, Int> {
        val res = MutableList(4) { Cell(CellType.EMPTY, 0) }
        val merged = BooleanArray(4)
        var gainedScore = 0

        for (i in 0..3) {
            if (line[i].type == CellType.EMPTY) continue
            if (line[i].type == CellType.OBSTACLE || line[i].type == CellType.FROZEN) {
                res[i] = line[i]
            } else if (line[i].type == CellType.NORMAL) {
                var pos = i - 1
                while (pos >= 0 && res[pos].type == CellType.EMPTY) {
                    pos--
                }
                if (pos >= 0 && !merged[pos] &&
                    (res[pos].type == CellType.NORMAL || res[pos].type == CellType.FROZEN) &&
                    res[pos].value == line[i].value
                ) {
                    res[pos] = Cell(CellType.NORMAL, line[i].value * 2)
                    merged[pos] = true
                    gainedScore += line[i].value * 2
                } else {
                    res[pos + 1] = line[i]
                }
            }
        }

        return Pair(res, gainedScore)
    }

    private fun spawnRandomTile(board: List<List<Cell>>, count: Int): List<List<Cell>> {
        val emptyPositions = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                if (board[r][c].type == CellType.EMPTY) {
                    emptyPositions.add(Pair(r, c))
                }
            }
        }

        if (emptyPositions.isEmpty() || count <= 0) return board

        val currentBoard = board.map { it.toMutableList() }.toMutableList()
        val available = emptyPositions.toMutableList()

        repeat(minOf(count, available.size)) {
            val randomIndex = Random.nextInt(available.size)
            val (r, c) = available.removeAt(randomIndex)
            val valToSpawn = if (Random.nextDouble() < 0.9) 2 else 4
            currentBoard[r][c] = Cell(CellType.NORMAL, valToSpawn)
        }

        return currentBoard
    }
}
