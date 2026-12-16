package com.example.level2048

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LevelSelectScreen(
    unlockedMaxLevel: Int,
    completedLevels: Set<Int>,
    bestScores: Map<Int, Int>,
    isDemoUnlockAll: Boolean,
    onToggleDemoUnlock: () -> Unit,
    onSelectLevel: (LevelConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val levels = LevelRepository.levels
    val unlockedCount = unlockedMaxLevel.coerceAtMost(6)
    val completedCount = completedLevels.size

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFFFAF6F0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "2048 · 拾光",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A3F35)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "暖木治愈闯关",
                            fontSize = 14.sp,
                            color = Color(0xFF8C7E70)
                        )
                    }

                    // Demo Unlock All Pill Button (Top Right)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(
                                color = if (isDemoUnlockAll) Color(0xFF7A9E7E) else Color(0xFFFFFDF9),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDemoUnlockAll) Color(0xFF7A9E7E) else Color(0xFFE8DFD3),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable(onClick = onToggleDemoUnlock)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isDemoUnlockAll) "全解锁 ON" else "全解锁",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDemoUnlockAll) Color.White else Color(0xFF8C7E70)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Banner Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                    border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "已解锁", fontSize = 12.sp, color = Color(0xFF8C7E70))
                            Text(
                                text = "$unlockedCount / 6",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4A3F35)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(24.dp)
                                .width(1.dp)
                                .background(Color(0xFFE8DFD3))
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "已通关", fontSize = 12.sp, color = Color(0xFF8C7E70))
                            Text(
                                text = "$completedCount / 6",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7A9E7E)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Level Cards List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(levels) { level ->
                    val isUnlocked = level.id <= unlockedMaxLevel || isDemoUnlockAll
                    val isCompleted = completedLevels.contains(level.id)
                    val bestScore = bestScores[level.id] ?: 0

                    LevelCard(
                        level = level,
                        isUnlocked = isUnlocked,
                        isCompleted = isCompleted,
                        bestScore = bestScore,
                        onClick = {
                            if (isUnlocked) {
                                onSelectLevel(level)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: LevelConfig,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    bestScore: Int,
    onClick: () -> Unit
) {
    val cardAlpha = if (isUnlocked) 1f else 0.55f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .clickable(enabled = isUnlocked, onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
        border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "第 ${level.id} 关 · ${level.name}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4A3F35)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = level.subtitle,
                    fontSize = 13.sp,
                    color = Color(0xFF8C7E70)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "目标: ${level.targetValue}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFC97B63)
                    )
                    Text(
                        text = "步数: ${level.maxMoves}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8C7E70)
                    )
                    if (bestScore > 0) {
                        Text(
                            text = "最高分: $bestScore",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF7A9E7E)
                        )
                    }
                }
            }

            // Tag Badge
            val tagText = when {
                isCompleted -> "已通关"
                isUnlocked -> "挑战"
                else -> "未解锁"
            }
            val tagBgColor = when {
                isCompleted -> Color(0xFF7A9E7E)
                isUnlocked -> Color(0xFFC97B63)
                else -> Color(0xFFA89F91)
            }

            Box(
                modifier = Modifier
                    .background(tagBgColor, shape = RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = tagText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
