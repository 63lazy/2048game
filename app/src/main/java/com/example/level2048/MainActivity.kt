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
                var currentLevelId by remember { mutableStateOf<Int?>(null) }
                var unlockedMaxLevel by remember { androidx.compose.runtime.mutableIntStateOf(1) }
                var completedLevels by remember { mutableStateOf(setOf<Int>()) }
                var bestScores by remember { mutableStateOf(mapOf<Int, Int>()) }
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
                            isDemoUnlockAll = isDemoUnlockAll,
                            onToggleDemoUnlock = {
                                isDemoUnlockAll = !isDemoUnlockAll
                            },
                            onSelectLevel = { level ->
                                currentLevelId = level.id
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        val levelConfig = LevelRepository.getLevel(activeLevelId)
                        val currentBestScore = bestScores[activeLevelId] ?: 0

                        GameScreen(
                            level = levelConfig,
                            bestScore = currentBestScore,
                            hasNextLevel = activeLevelId < 6,
                            onScoreUpdate = { score ->
                                val oldBest = bestScores[activeLevelId] ?: 0
                                if (score > oldBest) {
                                    bestScores = bestScores + (activeLevelId to score)
                                }
                            },
                            onLevelWon = {
                                completedLevels = completedLevels + activeLevelId
                                unlockedMaxLevel = maxOf(unlockedMaxLevel, (activeLevelId + 1).coerceAtMost(6))
                            },
                            onNextLevel = {
                                if (activeLevelId < 6) {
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
