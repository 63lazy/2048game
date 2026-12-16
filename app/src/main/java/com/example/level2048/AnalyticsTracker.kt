package com.example.level2048

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

data class LevelAnalytics(
    val levelId: Int,
    val starts: Int = 0,
    val wins: Int = 0,
    val fails: Int = 0,
    val restarts: Int = 0,
    val totalRemainingMovesOnWin: Int = 0,
    val merges: Int = 0,
    val iceBroken: Int = 0,
    val undosUsed: Int = 0
) {
    val winRatePercent: Float get() = if (starts > 0) wins * 100f / starts else 0f
    val avgRemainingMoves: Float get() = if (wins > 0) totalRemainingMovesOnWin.toFloat() / wins else 0f
}

class AnalyticsTracker(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("level2048_analytics", Context.MODE_PRIVATE)

    fun trackLevelStart(levelId: Int) {
        increment("level_${levelId}_starts", 1)
        Log.d(TAG, "Level $levelId started")
    }

    fun trackMoveResult(levelId: Int, mergeCount: Int, iceBrokenCount: Int) {
        if (mergeCount > 0) {
            increment("level_${levelId}_merges", mergeCount)
        }
        if (iceBrokenCount > 0) {
            increment("level_${levelId}_iceBroken", iceBrokenCount)
        }
        Log.d(TAG, "Level $levelId move: merges+=$mergeCount, iceBroken+=$iceBrokenCount")
    }

    fun trackUndoUsed(levelId: Int) {
        increment("level_${levelId}_undosUsed", 1)
        Log.d(TAG, "Level $levelId undo used")
    }

    fun trackLevelRestart(levelId: Int) {
        increment("level_${levelId}_restarts", 1)
        Log.d(TAG, "Level $levelId restarted mid-game")
    }

    fun trackLevelWin(levelId: Int, remainingMoves: Int, score: Int) {
        increment("level_${levelId}_wins", 1)
        if (remainingMoves > 0) {
            increment("level_${levelId}_totalRemainingMovesOnWin", remainingMoves)
        }
        Log.d(TAG, "Level $levelId won: remainingMoves=$remainingMoves, score=$score")
    }

    fun trackLevelFail(levelId: Int, reason: String) {
        increment("level_${levelId}_fails", 1)
        Log.d(TAG, "Level $levelId failed: reason=$reason")
    }

    fun getAllStats(): List<LevelAnalytics> {
        return LevelRepository.levels.map { level ->
            val id = level.id
            LevelAnalytics(
                levelId = id,
                starts = prefs.getInt("level_${id}_starts", 0),
                wins = prefs.getInt("level_${id}_wins", 0),
                fails = prefs.getInt("level_${id}_fails", 0),
                restarts = prefs.getInt("level_${id}_restarts", 0),
                totalRemainingMovesOnWin = prefs.getInt("level_${id}_totalRemainingMovesOnWin", 0),
                merges = prefs.getInt("level_${id}_merges", 0),
                iceBroken = prefs.getInt("level_${id}_iceBroken", 0),
                undosUsed = prefs.getInt("level_${id}_undosUsed", 0)
            )
        }
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        Log.d(TAG, "All analytics data cleared")
    }

    private fun increment(key: String, delta: Int) {
        val current = prefs.getInt(key, 0)
        prefs.edit().putInt(key, current + delta).apply()
    }

    companion object {
        private const val TAG = "Level2048Analytics"
    }
}
