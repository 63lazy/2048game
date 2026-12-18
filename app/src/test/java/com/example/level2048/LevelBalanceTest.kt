package com.example.level2048

import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln
import kotlin.random.Random

class LevelBalanceTest {

    enum class FailReason {
        NONE,
        OUT_OF_MOVES,
        NO_VALID_MOVES
    }

    data class PlayResult(
        val won: Boolean,
        val movesUsed: Int,
        val bonusMoves: Int,
        val remainingMoves: Int,
        val maxTile: Int,
        val failReason: FailReason
    )

    private class SimSlideResult(
        val board: IntArray,
        val changed: Boolean,
        val mergeCount: Int,
        val iceBrokenCount: Int,
        val iceBrokenValue: Int,
        val maxMergedValue: Int
    )

    companion object {
        private const val GAMES_PER_LEVEL = 30
        private const val SEED_BASE = 20261218L

        // Cell encoding in IntArray(16) for fast lookahead:
        // 0 = EMPTY, -1 = OBSTACLE, < -1 = FROZEN(-value), > 0 = NORMAL(value)
        private const val CELL_EMPTY = 0
        private const val CELL_OBSTACLE = -1

        // 4 corner distance gradients: prefer gathering high tiles toward ONE corner rather than splitting across corners
        private val CORNER_WEIGHTS: Array<DoubleArray> = arrayOf(
            doubleArrayOf(
                6.0, 4.5, 3.2, 2.2,
                4.5, 3.0, 2.0, 1.2,
                3.2, 2.0, 1.0, 0.5,
                2.2, 1.2, 0.5, 0.0
            ),
            doubleArrayOf(
                2.2, 3.2, 4.5, 6.0,
                1.2, 2.0, 3.0, 4.5,
                0.5, 1.0, 2.0, 3.2,
                0.0, 0.5, 1.2, 2.2
            ),
            doubleArrayOf(
                2.2, 1.2, 0.5, 0.0,
                3.2, 2.0, 1.0, 0.5,
                4.5, 3.0, 2.0, 1.2,
                6.0, 4.5, 3.2, 2.2
            ),
            doubleArrayOf(
                0.0, 0.5, 1.2, 2.2,
                0.5, 1.0, 2.0, 3.2,
                1.2, 2.0, 3.0, 4.5,
                2.2, 3.2, 4.5, 6.0
            )
        )
    }

    @Test
    fun simulateAllLevelsBalance() {
        val levelWinRates = mutableMapOf<Int, Double>()

        println("==============================================================================================================")
        println("Level2048 M4.1 Heuristic AI Balance Simulation ($GAMES_PER_LEVEL games per level)")
        println("--------------------------------------------------------------------------------------------------------------")
        println(
            String.format(
                Locale.US,
                "%-4s | %-6s | %-5s | %-5s | %-13s | %-8s | %-8s | %-8s | %-17s | %-8s",
                "关卡", "名称", "目标", "步限", "胜率", "均消耗步", "均奖励步", "均剩余步", "失败分布(耗尽/卡死)", "最高方块"
            )
        )
        println("--------------------------------------------------------------------------------------------------------------")

        for (level in LevelRepository.levels) {
            val results = mutableListOf<PlayResult>()
            for (i in 0 until GAMES_PER_LEVEL) {
                val rng = Random(SEED_BASE + level.id * 1000L + i)
                results.add(playOneGame(level, rng))
            }

            val wins = results.filter { it.won }
            val losses = results.filter { !it.won }
            val winCount = wins.size
            val winRate = winCount * 100.0 / GAMES_PER_LEVEL
            levelWinRates[level.id] = winRate

            val avgMovesUsed = if (wins.isNotEmpty()) wins.map { it.movesUsed }.average() else 0.0
            val avgBonusMoves = if (wins.isNotEmpty()) wins.map { it.bonusMoves }.average() else 0.0
            val avgRemainingMoves = if (wins.isNotEmpty()) wins.map { it.remainingMoves }.average() else 0.0

            val outOfMovesCount = losses.count { it.failReason == FailReason.OUT_OF_MOVES }
            val noValidMovesCount = losses.count { it.failReason == FailReason.NO_VALID_MOVES }
            val maxTileOverall = results.maxOf { it.maxTile }
            val avgLossMaxTile = if (losses.isNotEmpty()) losses.map { it.maxTile }.average() else 0.0

            val failDistStr = if (losses.isEmpty()) {
                "0 / 0"
            } else {
                "$outOfMovesCount / $noValidMovesCount (均${avgLossMaxTile.toInt()})"
            }

            println(
                String.format(
                    Locale.US,
                    "%-4d | %-6s | %-5d | %-5d | %2d/30(%5.1f%%) | %-8.1f | %-8.1f | %-8.1f | %-17s | %-8d",
                    level.id,
                    level.name,
                    level.targetValue,
                    level.maxMoves,
                    winCount,
                    winRate,
                    avgMovesUsed,
                    avgBonusMoves,
                    avgRemainingMoves,
                    failDistStr,
                    maxTileOverall
                )
            )
        }
        println("==============================================================================================================")

        // Verify levels 7-10 achieve stable wins (>= 30%)
        for (levelId in 7..10) {
            val rate = levelWinRates[levelId] ?: 0.0
            assertTrue(
                "Level $levelId win rate ${String.format(Locale.US, "%.1f%%", rate)} is below 30.0% threshold",
                rate >= 30.0
            )
        }
    }

    private fun playOneGame(level: LevelConfig, rng: Random): PlayResult {
        var state = GameEngine.newGame(level)
        while (state.status == GameStatus.PLAYING) {
            val bestDir = chooseBestDirection(state, rng)
            val nextState = GameEngine.move(state, bestDir)
            if (nextState == state) {
                val fallback = Direction.entries.firstOrNull { GameEngine.move(state, it) != state }
                    ?: break
                state = GameEngine.move(state, fallback)
            } else {
                state = nextState
            }
        }

        val maxTile = state.board.flatten()
            .filter { it.type == CellType.NORMAL }
            .maxOfOrNull { it.value } ?: 0

        val failReason = when {
            state.status == GameStatus.WON -> FailReason.NONE
            state.remainingMoves <= 0 -> FailReason.OUT_OF_MOVES
            else -> FailReason.NO_VALID_MOVES
        }

        return PlayResult(
            won = state.status == GameStatus.WON,
            movesUsed = state.movesUsed,
            bonusMoves = state.bonusMoves,
            remainingMoves = state.remainingMoves,
            maxTile = maxTile,
            failReason = failReason
        )
    }

    private fun chooseBestDirection(state: GameState, rng: Random): Direction {
        val board = encodeBoard(state.board)
        val target = state.level.targetValue
        var bestDir = Direction.LEFT
        var bestScore = Double.NEGATIVE_INFINITY

        for (dir in Direction.entries) {
            val step1 = simulateSlide(board, dir)
            if (!step1.changed) continue

            // 1. Immediate win check
            if (step1.maxMergedValue >= target || hasTargetTile(step1.board, target)) {
                return dir
            }

            val step1Reward = evaluateStepReward(step1, state.comboCount, state.remainingMoves)
            val nextCombo = if (step1.mergeCount > 0) state.comboCount + 1 else 0

            // 2. 2-step lookahead over empty cells
            val lookaheadScore = evaluateSecondStepExpectation(
                boardAfterStep1 = step1.board,
                target = target,
                currentCombo = nextCombo,
                remainingMoves = (state.remainingMoves - 1 + if (nextCombo > 0 && nextCombo % 3 == 0) 2 else 0).coerceAtLeast(0),
                rng = rng
            )

            val totalScore = step1Reward + lookaheadScore + rng.nextDouble() * 1e-4
            if (totalScore > bestScore) {
                bestScore = totalScore
                bestDir = dir
            }
        }

        return bestDir
    }

    private fun evaluateSecondStepExpectation(
        boardAfterStep1: IntArray,
        target: Int,
        currentCombo: Int,
        remainingMoves: Int,
        rng: Random
    ): Double {
        val emptyIndices = mutableListOf<Int>()
        for (i in 0 until 16) {
            if (boardAfterStep1[i] == CELL_EMPTY) {
                emptyIndices.add(i)
            }
        }

        if (emptyIndices.isEmpty()) {
            return evaluateBoard(boardAfterStep1, target)
        }

        val sampledIndices = if (emptyIndices.size <= 7) {
            emptyIndices
        } else {
            emptyIndices.shuffled(rng).take(7)
        }

        var sumBest = 0.0
        for (pos in sampledIndices) {
            val spawned = boardAfterStep1.copyOf()
            spawned[pos] = 2

            var bestStep2 = Double.NEGATIVE_INFINITY
            var anyMove = false

            for (dir2 in Direction.entries) {
                val step2 = simulateSlide(spawned, dir2)
                if (!step2.changed) continue
                anyMove = true

                if (step2.maxMergedValue >= target || hasTargetTile(step2.board, target)) {
                    bestStep2 = maxOf(bestStep2, 10_000_000.0)
                    continue
                }

                val step2Reward = evaluateStepReward(step2, currentCombo, remainingMoves) * 0.6
                val boardScore = evaluateBoard(step2.board, target)
                bestStep2 = maxOf(bestStep2, step2Reward + boardScore)
            }

            if (!anyMove) {
                sumBest += -10_000_000.0
            } else {
                sumBest += bestStep2
            }
        }

        return sumBest / sampledIndices.size
    }

    private fun evaluateStepReward(slide: SimSlideResult, previousCombo: Int, remainingMoves: Int): Double {
        var reward = 0.0

        // High priority: breaking frozen tiles
        if (slide.iceBrokenCount > 0) {
            reward += 1800.0 * slide.iceBrokenCount + log2(slide.iceBrokenValue.coerceAtLeast(2)) * 280.0
        }

        // Combo maintenance & +2 move bonus
        val moveUrgency = if (remainingMoves <= 20) 2.2 else 1.0
        if (slide.mergeCount > 0) {
            val nextCombo = previousCombo + 1
            reward += 50.0 + slide.mergeCount * 35.0
            if (nextCombo % 3 == 0) {
                reward += 220.0 * moveUrgency
            } else if (nextCombo % 3 == 2) {
                reward += 60.0 * moveUrgency
            }
        } else if (previousCombo % 3 == 2) {
            reward -= 45.0 * moveUrgency
        }

        return reward
    }

    private fun evaluateBoard(board: IntArray, target: Int): Double {
        var emptyCount = 0
        var maxVal = 0
        var frozenPenalty = 0.0

        for (i in 0 until 16) {
            val v = board[i]
            if (v == CELL_EMPTY) {
                emptyCount++
            } else if (v > 0 && v > maxVal) {
                maxVal = v
            } else if (v < -1) {
                // Remaining frozen tiles restrict board mobility
                frozenPenalty += 950.0 + log2(-v) * 140.0
            }
        }

        // 1. Empty space reward
        val emptyScore = when (emptyCount) {
            0 -> -4500.0
            1 -> -1300.0
            2 -> -200.0
            else -> ln(emptyCount.toDouble()) * 950.0 + emptyCount * 150.0
        }

        // 2. Single-corner anchor gradient (best across the 4 corners, penalizing corners directly blocked by an obstacle pocket)
        val cornerIndices = intArrayOf(0, 3, 12, 15)
        val cornerAdj1 = intArrayOf(1, 2, 13, 14)
        val cornerAdj2 = intArrayOf(4, 7, 8, 11)
        var bestCornerGradient = Double.NEGATIVE_INFINITY
        for (cIdx in 0 until 4) {
            val weights = CORNER_WEIGHTS[cIdx]
            var g = 0.0
            for (i in 0 until 16) {
                val v = board[i]
                if (v > 0) {
                    val lv = log2(v)
                    g += lv * lv * weights[i] * 8.0
                }
            }
            // Severed corner (adjacent to an OBSTACLE) cannot slide cleanly in both axes
            if (board[cornerAdj1[cIdx]] == CELL_OBSTACLE || board[cornerAdj2[cIdx]] == CELL_OBSTACLE) {
                g *= 0.65
            } else if (board[cornerIndices[cIdx]] < 0) {
                g *= 0.85
            }
            if (g > bestCornerGradient) bestCornerGradient = g
        }

        // 3. Line-of-sight monotonicity, smoothness, mergeability, and ice alignment
        var monoLeft = 0.0
        var monoRight = 0.0
        var monoUp = 0.0
        var monoDown = 0.0
        var smoothnessPenalty = 0.0
        var potentialMerges = 0.0
        var iceLineOfSightBonus = 0.0

        // Rows
        for (r in 0 until 4) {
            var prevNormalVal = 0
            var prevRaw = CELL_EMPTY
            for (c in 0 until 4) {
                val cur = board[r * 4 + c]
                if (cur == CELL_EMPTY) continue
                if (cur == CELL_OBSTACLE) {
                    prevNormalVal = 0
                    prevRaw = CELL_OBSTACLE
                    continue
                }
                if (cur < -1) {
                    val frozenVal = -cur
                    if (prevNormalVal == frozenVal) {
                        iceLineOfSightBonus += log2(frozenVal) * 320.0
                    }
                    prevNormalVal = 0
                    prevRaw = cur
                    continue
                }
                if (prevRaw < -1 && -prevRaw == cur) {
                    iceLineOfSightBonus += log2(cur) * 320.0
                }
                if (prevNormalVal > 0) {
                    val a = log2(prevNormalVal)
                    val b = log2(cur)
                    if (a > b) {
                        monoLeft += (a - b) * 180.0
                    } else if (b > a) {
                        monoRight += (b - a) * 180.0
                    } else {
                        potentialMerges += a * 200.0
                    }
                    smoothnessPenalty += abs(a - b) * 95.0
                }
                prevNormalVal = cur
                prevRaw = cur
            }
        }

        // Columns
        for (c in 0 until 4) {
            var prevNormalVal = 0
            var prevRaw = CELL_EMPTY
            for (r in 0 until 4) {
                val cur = board[r * 4 + c]
                if (cur == CELL_EMPTY) continue
                if (cur == CELL_OBSTACLE) {
                    prevNormalVal = 0
                    prevRaw = CELL_OBSTACLE
                    continue
                }
                if (cur < -1) {
                    val frozenVal = -cur
                    if (prevNormalVal == frozenVal) {
                        iceLineOfSightBonus += log2(frozenVal) * 320.0
                    }
                    prevNormalVal = 0
                    prevRaw = cur
                    continue
                }
                if (prevRaw < -1 && -prevRaw == cur) {
                    iceLineOfSightBonus += log2(cur) * 320.0
                }
                if (prevNormalVal > 0) {
                    val a = log2(prevNormalVal)
                    val b = log2(cur)
                    if (a > b) {
                        monoUp += (a - b) * 180.0
                    } else if (b > a) {
                        monoDown += (b - a) * 180.0
                    } else {
                        potentialMerges += a * 200.0
                    }
                    smoothnessPenalty += abs(a - b) * 95.0
                }
                prevNormalVal = cur
                prevRaw = cur
            }
        }

        val monotonicityScore = -(minOf(monoLeft, monoRight) + minOf(monoUp, monoDown))

        // 4. Dead-corner / trapped small tile penalty
        var trappedPenalty = 0.0
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                val curr = board[r * 4 + c]
                if (curr in 2..8) {
                    var blockedSides = 0
                    val neighbors = intArrayOf(
                        if (r > 0) board[(r - 1) * 4 + c] else CELL_OBSTACLE,
                        if (r < 3) board[(r + 1) * 4 + c] else CELL_OBSTACLE,
                        if (c > 0) board[r * 4 + (c - 1)] else CELL_OBSTACLE,
                        if (c < 3) board[r * 4 + (c + 1)] else CELL_OBSTACLE
                    )
                    for (nb in neighbors) {
                        if (nb == CELL_OBSTACLE || nb < -1 || nb >= curr * 16) {
                            blockedSides++
                        }
                    }
                    if (blockedSides >= 3) {
                        trappedPenalty += (blockedSides - 2) * 150.0
                    }
                }
            }
        }

        // 5. Progress toward target
        val progressBonus = if (maxVal > 0) (maxVal.toDouble() / target.toDouble()) * 900.0 else 0.0

        return emptyScore + bestCornerGradient + monotonicityScore + potentialMerges +
            iceLineOfSightBonus + progressBonus - smoothnessPenalty - trappedPenalty - frozenPenalty
    }

    private fun log2(v: Int): Double = ln(v.toDouble()) / ln(2.0)

    private fun encodeBoard(board: List<List<Cell>>): IntArray {
        val arr = IntArray(16)
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                val cell = board[r][c]
                arr[r * 4 + c] = when (cell.type) {
                    CellType.EMPTY -> CELL_EMPTY
                    CellType.OBSTACLE -> CELL_OBSTACLE
                    CellType.FROZEN -> -cell.value
                    CellType.NORMAL -> cell.value
                }
            }
        }
        return arr
    }

    private fun hasTargetTile(board: IntArray, target: Int): Boolean {
        for (v in board) {
            if (v >= target) return true
        }
        return false
    }

    private fun simulateSlide(board: IntArray, direction: Direction): SimSlideResult {
        val out = IntArray(16)
        var changed = false
        var totalMerges = 0
        var totalIceBroken = 0
        var totalIceValue = 0
        var maxMerged = 0

        val line = IntArray(4)
        val res = IntArray(4)
        val merged = BooleanArray(4)

        for (outer in 0 until 4) {
            for (i in 0 until 4) {
                val idx = when (direction) {
                    Direction.LEFT -> outer * 4 + i
                    Direction.RIGHT -> outer * 4 + (3 - i)
                    Direction.UP -> i * 4 + outer
                    Direction.DOWN -> (3 - i) * 4 + outer
                }
                line[i] = board[idx]
                res[i] = CELL_EMPTY
                merged[i] = false
            }

            for (i in 0 until 4) {
                val cur = line[i]
                if (cur == CELL_EMPTY) continue
                if (cur == CELL_OBSTACLE || cur < -1) {
                    res[i] = cur
                } else {
                    var pos = i - 1
                    while (pos >= 0 && res[pos] == CELL_EMPTY) {
                        pos--
                    }
                    if (pos >= 0 && !merged[pos] && (res[pos] > 0 || res[pos] < -1) && abs(res[pos]) == cur) {
                        if (res[pos] < -1) {
                            totalIceBroken++
                            totalIceValue += cur
                        }
                        val mergedVal = cur * 2
                        res[pos] = mergedVal
                        merged[pos] = true
                        totalMerges++
                        if (mergedVal > maxMerged) maxMerged = mergedVal
                    } else {
                        res[pos + 1] = cur
                    }
                }
            }

            for (i in 0 until 4) {
                val idx = when (direction) {
                    Direction.LEFT -> outer * 4 + i
                    Direction.RIGHT -> outer * 4 + (3 - i)
                    Direction.UP -> i * 4 + outer
                    Direction.DOWN -> (3 - i) * 4 + outer
                }
                out[idx] = res[i]
                if (res[i] != board[idx]) {
                    changed = true
                }
            }
        }

        return SimSlideResult(
            board = out,
            changed = changed,
            mergeCount = totalMerges,
            iceBrokenCount = totalIceBroken,
            iceBrokenValue = totalIceValue,
            maxMergedValue = maxMerged
        )
    }
}
