package com.example.level2048

import kotlin.random.Random

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

enum class GameStatus {
    PLAYING, WON, LOST
}

data class MoveFeedback(
    val mergeCount: Int = 0,
    val iceBrokenCount: Int = 0,
    val mergedCells: Set<Pair<Int, Int>> = emptySet(),
    val maxMergedValue: Int = 0,
    val currentCombo: Int = 0,
    val comboBonusMoves: Int = 0,
    val mergedValues: Set<Int> = emptySet()
)

data class GameState(
    val level: LevelConfig,
    val board: List<List<Cell>>,
    val score: Int,
    val bestScore: Int,
    val movesUsed: Int,
    val status: GameStatus,
    val moveSeq: Int = 0,
    val lastFeedback: MoveFeedback = MoveFeedback(),
    val comboCount: Int = 0,
    val bonusMoves: Int = 0
) {
    val remainingMoves: Int get() = (level.maxMoves + bonusMoves - movesUsed).coerceAtLeast(0)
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
            status = GameStatus.PLAYING,
            moveSeq = 0,
            lastFeedback = MoveFeedback(),
            comboCount = 0,
            bonusMoves = 0
        )
    }

    fun move(state: GameState, direction: Direction): GameState {
        if (state.status != GameStatus.PLAYING) return state

        val slideRes = slideBoard(state.board, direction)

        // Invalid slide防呆: if board unchanged, return original state
        if (slideRes.board == state.board) {
            return state
        }

        val newMovesUsed = state.movesUsed + 1
        val newScore = state.score + slideRes.score
        val newBestScore = maxOf(state.bestScore, newScore)
        val newMoveSeq = state.moveSeq + 1

        val newCombo = if (slideRes.feedback.mergeCount > 0) state.comboCount + 1 else 0
        val gainedBonus = if (newCombo > 0 && newCombo % 3 == 0) 2 else 0
        val newBonusMoves = state.bonusMoves + gainedBonus
        val updatedFeedback = slideRes.feedback.copy(
            currentCombo = newCombo,
            comboBonusMoves = gainedBonus
        )

        // Step 1: Check win condition first
        val hasWon = slideRes.board.any { row ->
            row.any { cell -> cell.type == CellType.NORMAL && cell.value >= state.level.targetValue }
        }

        if (hasWon) {
            return GameState(
                level = state.level,
                board = slideRes.board,
                score = newScore,
                bestScore = newBestScore,
                movesUsed = newMovesUsed,
                status = GameStatus.WON,
                moveSeq = newMoveSeq,
                lastFeedback = updatedFeedback,
                comboCount = newCombo,
                bonusMoves = newBonusMoves
            )
        }

        // Step 2: Spawn 1 new random tile
        val finalBoard = spawnRandomTile(slideRes.board, 1)

        // Step 3: Check loss condition after updating bonusMoves and movesUsed
        val newRemainingMoves = (state.level.maxMoves + newBonusMoves - newMovesUsed).coerceAtLeast(0)
        val isLost = newRemainingMoves <= 0 || !canMove(finalBoard)
        val status = if (isLost) GameStatus.LOST else GameStatus.PLAYING

        return GameState(
            level = state.level,
            board = finalBoard,
            score = newScore,
            bestScore = newBestScore,
            movesUsed = newMovesUsed,
            status = status,
            moveSeq = newMoveSeq,
            lastFeedback = updatedFeedback,
            comboCount = newCombo,
            bonusMoves = newBonusMoves
        )
    }

    fun canMove(board: List<List<Cell>>): Boolean {
        for (dir in Direction.entries) {
            val slideRes = slideBoard(board, dir)
            if (slideRes.board != board) return true
        }
        return false
    }

    private data class SlideResult(
        val board: List<List<Cell>>,
        val score: Int,
        val feedback: MoveFeedback
    )

    private data class LineResult(
        val line: List<Cell>,
        val score: Int,
        val mergedIndices: Set<Int>,
        val mergeCount: Int,
        val iceBrokenCount: Int,
        val maxMergedValue: Int,
        val mergedValues: Set<Int>
    )

    private fun slideBoard(board: List<List<Cell>>, direction: Direction): SlideResult {
        var totalGainedScore = 0
        var totalMergeCount = 0
        var totalIceBrokenCount = 0
        var maxMergedValue = 0
        val mergedCells = mutableSetOf<Pair<Int, Int>>()
        val totalMergedValues = mutableSetOf<Int>()

        val transformedBoard: List<List<Cell>> = when (direction) {
            Direction.LEFT -> {
                board.mapIndexed { r, row ->
                    val lineRes = slideLineLeft(row)
                    totalGainedScore += lineRes.score
                    totalMergeCount += lineRes.mergeCount
                    totalIceBrokenCount += lineRes.iceBrokenCount
                    maxMergedValue = maxOf(maxMergedValue, lineRes.maxMergedValue)
                    totalMergedValues.addAll(lineRes.mergedValues)
                    for (c in lineRes.mergedIndices) {
                        mergedCells.add(Pair(r, c))
                    }
                    lineRes.line
                }
            }
            Direction.RIGHT -> {
                board.mapIndexed { r, row ->
                    val lineRes = slideLineLeft(row.reversed())
                    totalGainedScore += lineRes.score
                    totalMergeCount += lineRes.mergeCount
                    totalIceBrokenCount += lineRes.iceBrokenCount
                    maxMergedValue = maxOf(maxMergedValue, lineRes.maxMergedValue)
                    totalMergedValues.addAll(lineRes.mergedValues)
                    for (c in lineRes.mergedIndices) {
                        mergedCells.add(Pair(r, 3 - c))
                    }
                    lineRes.line.reversed()
                }
            }
            Direction.UP -> {
                val newMatrix = MutableList(4) { MutableList(4) { Cell(CellType.EMPTY, 0) } }
                for (col in 0 until 4) {
                    val colLine = List(4) { r -> board[r][col] }
                    val lineRes = slideLineLeft(colLine)
                    totalGainedScore += lineRes.score
                    totalMergeCount += lineRes.mergeCount
                    totalIceBrokenCount += lineRes.iceBrokenCount
                    maxMergedValue = maxOf(maxMergedValue, lineRes.maxMergedValue)
                    totalMergedValues.addAll(lineRes.mergedValues)
                    for (r in lineRes.mergedIndices) {
                        mergedCells.add(Pair(r, col))
                    }
                    for (r in 0 until 4) {
                        newMatrix[r][col] = lineRes.line[r]
                    }
                }
                newMatrix
            }
            Direction.DOWN -> {
                val newMatrix = MutableList(4) { MutableList(4) { Cell(CellType.EMPTY, 0) } }
                for (col in 0 until 4) {
                    val colLine = List(4) { r -> board[r][col] }.reversed()
                    val lineRes = slideLineLeft(colLine)
                    totalGainedScore += lineRes.score
                    totalMergeCount += lineRes.mergeCount
                    totalIceBrokenCount += lineRes.iceBrokenCount
                    maxMergedValue = maxOf(maxMergedValue, lineRes.maxMergedValue)
                    totalMergedValues.addAll(lineRes.mergedValues)
                    for (r in lineRes.mergedIndices) {
                        mergedCells.add(Pair(3 - r, col))
                    }
                    val unreversed = lineRes.line.reversed()
                    for (r in 0 until 4) {
                        newMatrix[r][col] = unreversed[r]
                    }
                }
                newMatrix
            }
        }

        val feedback = MoveFeedback(
            mergeCount = totalMergeCount,
            iceBrokenCount = totalIceBrokenCount,
            mergedCells = mergedCells,
            maxMergedValue = maxMergedValue,
            mergedValues = totalMergedValues
        )

        return SlideResult(transformedBoard, totalGainedScore, feedback)
    }

    private fun slideLineLeft(line: List<Cell>): LineResult {
        val res = MutableList(4) { Cell(CellType.EMPTY, 0) }
        val merged = BooleanArray(4)
        val mergedIndices = mutableSetOf<Int>()
        val mergedValues = mutableSetOf<Int>()
        var gainedScore = 0
        var mergeCount = 0
        var iceBrokenCount = 0
        var maxMergedValue = 0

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
                    if (res[pos].type == CellType.FROZEN) {
                        iceBrokenCount++
                    }
                    val mergedVal = line[i].value * 2
                    res[pos] = Cell(CellType.NORMAL, mergedVal)
                    merged[pos] = true
                    mergedIndices.add(pos)
                    mergedValues.add(mergedVal)
                    gainedScore += mergedVal
                    mergeCount++
                    maxMergedValue = maxOf(maxMergedValue, mergedVal)
                } else {
                    res[pos + 1] = line[i]
                }
            }
        }

        return LineResult(
            line = res,
            score = gainedScore,
            mergedIndices = mergedIndices,
            mergeCount = mergeCount,
            iceBrokenCount = iceBrokenCount,
            maxMergedValue = maxMergedValue,
            mergedValues = mergedValues
        )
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
