package com.example.level2048

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.level2048.ui.theme.Level2048Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Level2048Theme {
                val progressStorage = remember { ProgressStorage(applicationContext) }
                val analyticsTracker = remember { AnalyticsTracker(applicationContext) }

                var currentLevelId by remember { mutableStateOf<Int?>(null) }
                var unlockedMaxLevel by remember { mutableIntStateOf(progressStorage.loadUnlockedMaxLevel()) }
                var completedLevels by remember { mutableStateOf(progressStorage.loadCompletedLevels()) }
                var bestScores by remember { mutableStateOf(progressStorage.loadBestScores()) }
                var unlockedCodex by remember { mutableStateOf(progressStorage.loadUnlockedCodex()) }
                var isDemoUnlockAll by remember { mutableStateOf(false) }

                BackHandler(enabled = currentLevelId != null) {
                    currentLevelId = null
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val activeLevelId = currentLevelId
                    if (activeLevelId == null) {
                        LevelSelectScreen(
                            unlockedMaxLevel = unlockedMaxLevel,
                            completedLevels = completedLevels,
                            bestScores = bestScores,
                            unlockedCodex = unlockedCodex,
                            isDemoUnlockAll = isDemoUnlockAll,
                            analyticsTracker = analyticsTracker,
                            onToggleDemoUnlock = {
                                isDemoUnlockAll = !isDemoUnlockAll
                            },
                            onSelectLevel = { level ->
                                currentLevelId = level.id
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        key(activeLevelId) {
                            val totalLevels = LevelRepository.levels.size
                            val levelConfig = LevelRepository.getLevel(activeLevelId)
                            val currentBestScore = bestScores[activeLevelId] ?: 0

                            GameScreen(
                                level = levelConfig,
                                bestScore = currentBestScore,
                                hasNextLevel = activeLevelId < totalLevels,
                                unlockedCodex = unlockedCodex,
                                analyticsTracker = analyticsTracker,
                                onCodexUnlock = { newValues ->
                                    val updated = unlockedCodex + newValues
                                    if (updated != unlockedCodex) {
                                        unlockedCodex = updated
                                        progressStorage.saveUnlockedCodex(updated)
                                    }
                                },
                                onScoreUpdate = { score ->
                                    val oldBest = bestScores[activeLevelId] ?: 0
                                    if (score > oldBest) {
                                        bestScores = bestScores + (activeLevelId to score)
                                        progressStorage.saveBestScore(activeLevelId, score)
                                    }
                                },
                                onLevelWon = {
                                    val newCompleted = completedLevels + activeLevelId
                                    val newUnlocked = maxOf(unlockedMaxLevel, (activeLevelId + 1).coerceAtMost(totalLevels))
                                    completedLevels = newCompleted
                                    unlockedMaxLevel = newUnlocked
                                    progressStorage.saveCompletedLevels(newCompleted)
                                    progressStorage.saveUnlockedMaxLevel(newUnlocked)
                                },
                                onNextLevel = {
                                    if (activeLevelId < totalLevels) {
                                        currentLevelId = activeLevelId + 1
                                    }
                                },
                                onBackToMenu = {
                                    currentLevelId = null
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
