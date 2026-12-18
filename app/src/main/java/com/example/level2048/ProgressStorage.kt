package com.example.level2048

import android.content.Context
import android.content.SharedPreferences

class ProgressStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("level2048_progress", Context.MODE_PRIVATE)

    fun loadUnlockedMaxLevel(): Int {
        return prefs.getInt(KEY_UNLOCKED_MAX_LEVEL, 1)
    }

    fun saveUnlockedMaxLevel(level: Int) {
        prefs.edit().putInt(KEY_UNLOCKED_MAX_LEVEL, level).apply()
    }

    fun loadCompletedLevels(): Set<Int> {
        val stringSet = prefs.getStringSet(KEY_COMPLETED_LEVELS, emptySet()) ?: emptySet()
        return stringSet.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun saveCompletedLevels(levels: Set<Int>) {
        val stringSet = levels.map { it.toString() }.toSet()
        prefs.edit().putStringSet(KEY_COMPLETED_LEVELS, stringSet).apply()
    }

    fun loadBestScores(): Map<Int, Int> {
        val map = mutableMapOf<Int, Int>()
        for (level in LevelRepository.levels) {
            val score = prefs.getInt("best_score_${level.id}", 0)
            if (score > 0) {
                map[level.id] = score
            }
        }
        return map
    }

    fun saveBestScore(levelId: Int, score: Int) {
        prefs.edit().putInt("best_score_$levelId", score).apply()
    }

    fun loadUnlockedCodex(): Set<Int> {
        val stringSet = prefs.getStringSet(KEY_UNLOCKED_CODEX, emptySet()) ?: emptySet()
        return stringSet.mapNotNull { it.toIntOrNull() }.toSet() + 2
    }

    fun saveUnlockedCodex(values: Set<Int>) {
        val stringSet = (values + 2).map { it.toString() }.toSet()
        prefs.edit().putStringSet(KEY_UNLOCKED_CODEX, stringSet).apply()
    }

    companion object {
        private const val KEY_UNLOCKED_MAX_LEVEL = "unlocked_max_level"
        private const val KEY_COMPLETED_LEVELS = "completed_levels"
        private const val KEY_UNLOCKED_CODEX = "unlocked_codex"
    }
}
