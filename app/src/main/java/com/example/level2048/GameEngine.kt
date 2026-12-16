package com.example.level2048

import kotlin.random.Random

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

data class GameState(
    val board: List<List<Int>>,
    val score: Int,
    val bestScore: Int,
    val isGameOver: Boolean
)

object GameEngine {

    fun newGame(bestScore: Int = 0): GameState {
        val emptyBoard = List(4) { List(4) { 0 } }
        val boardWithFirst = spawnTile(emptyBoard)
        val initialBoard = spawnTile(boardWithFirst)
        return GameState(
            board = initialBoard,
            score = 0,
            bestScore = bestScore,
            isGameOver = false
        )
    }

    fun move(state: GameState, direction: Direction): GameState {
        if (state.isGameOver) return state

        val (newBoard, addedScore) = slideBoard(state.board, direction)

        // If the board didn't change (no movement and no merges), return original state
        if (newBoard == state.board) {
            return state
        }

        val newScore = state.score + addedScore
        val newBestScore = maxOf(state.bestScore, newScore)
        val boardWithNewTile = spawnTile(newBoard)
        val gameOver = checkGameOver(boardWithNewTile)

        return GameState(
            board = boardWithNewTile,
            score = newScore,
            bestScore = newBestScore,
            isGameOver = gameOver
        )
    }

    private fun slideBoard(board: List<List<Int>>, direction: Direction): Pair<List<List<Int>>, Int> {
        var totalAddedScore = 0

        val transformedBoard: List<List<Int>> = when (direction) {
            Direction.LEFT -> {
                board.map { row ->
                    val (mergedRow, score) = slideAndMergeLine(row)
                    totalAddedScore += score
                    mergedRow
                }
            }
            Direction.RIGHT -> {
                board.map { row ->
                    val (mergedRow, score) = slideAndMergeLine(row.reversed())
                    totalAddedScore += score
                    mergedRow.reversed()
                }
            }
            Direction.UP -> {
                val newMatrix = MutableList(4) { MutableList(4) { 0 } }
                for (col in 0 until 4) {
                    val columnLine = List(4) { row -> board[row][col] }
                    val (mergedCol, score) = slideAndMergeLine(columnLine)
                    totalAddedScore += score
                    for (row in 0 until 4) {
                        newMatrix[row][col] = mergedCol[row]
                    }
                }
                newMatrix
            }
            Direction.DOWN -> {
                val newMatrix = MutableList(4) { MutableList(4) { 0 } }
                for (col in 0 until 4) {
                    val columnLine = List(4) { row -> board[row][col] }.reversed()
                    val (mergedCol, score) = slideAndMergeLine(columnLine)
                    totalAddedScore += score
                    val unreversed = mergedCol.reversed()
                    for (row in 0 until 4) {
                        newMatrix[row][col] = unreversed[row]
                    }
                }
                newMatrix
            }
        }

        return Pair(transformedBoard, totalAddedScore)
    }

    private fun slideAndMergeLine(line: List<Int>): Pair<List<Int>, Int> {
        val nonZeros = line.filter { it != 0 }
        val merged = mutableListOf<Int>()
        var addedScore = 0
        var i = 0

        while (i < nonZeros.size) {
            if (i + 1 < nonZeros.size && nonZeros[i] == nonZeros[i + 1]) {
                val mergedVal = nonZeros[i] * 2
                merged.add(mergedVal)
                addedScore += mergedVal
                i += 2
            } else {
                merged.add(nonZeros[i])
                i += 1
            }
        }

        while (merged.size < line.size) {
            merged.add(0)
        }

        return Pair(merged, addedScore)
    }

    private fun spawnTile(board: List<List<Int>>): List<List<Int>> {
        val emptyPositions = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                if (board[r][c] == 0) {
                    emptyPositions.add(Pair(r, c))
                }
            }
        }

        if (emptyPositions.isEmpty()) return board

        val (r, c) = emptyPositions[Random.nextInt(emptyPositions.size)]
        val tileValue = if (Random.nextDouble() < 0.9) 2 else 4

        return board.mapIndexed { rowIdx, row ->
            row.mapIndexed { colIdx, valAt ->
                if (rowIdx == r && colIdx == c) tileValue else valAt
            }
        }
    }

    private fun checkGameOver(board: List<List<Int>>): Boolean {
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                if (board[r][c] == 0) return false
                if (r + 1 < 4 && board[r][c] == board[r + 1][c]) return false
                if (c + 1 < 4 && board[r][c] == board[r][c + 1]) return false
            }
        }
        return true
    }
}
