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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun LevelSelectScreen(
    unlockedMaxLevel: Int,
    completedLevels: Set<Int>,
    bestScores: Map<Int, Int>,
    isDemoUnlockAll: Boolean,
    analyticsTracker: AnalyticsTracker,
    onToggleDemoUnlock: () -> Unit,
    onSelectLevel: (LevelConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val levels = LevelRepository.levels
    val totalLevels = levels.size
    val unlockedCount = unlockedMaxLevel.coerceAtMost(totalLevels)
    val completedCount = completedLevels.size

    var showDashboardDialog by remember { mutableStateOf(false) }
    var statsList by remember { mutableStateOf<List<LevelAnalytics>>(emptyList()) }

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

                    // Action Pill Buttons (Top Right)
                    Row(
                        modifier = Modifier.align(Alignment.TopEnd),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Dashboard Pill Button
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFFFDF9), shape = RoundedCornerShape(20.dp))
                                .border(1.dp, Color(0xFFE8DFD3), shape = RoundedCornerShape(20.dp))
                                .clickable {
                                    statsList = analyticsTracker.getAllStats()
                                    showDashboardDialog = true
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "数据看板",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4A3F35)
                            )
                        }

                        // Demo Unlock Pill Button
                        Box(
                            modifier = Modifier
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
                                .padding(horizontal = 9.dp, vertical = 5.dp),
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
                                text = "$unlockedCount / $totalLevels",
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
                                text = "$completedCount / $totalLevels",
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

        // Dashboard Dialog
        if (showDashboardDialog) {
            val totalStarts = statsList.sumOf { it.starts }
            val totalWins = statsList.sumOf { it.wins }
            val totalWinRateStr = if (totalStarts > 0) {
                String.format(Locale.US, "%.1f%%", totalWins * 100f / totalStarts)
            } else "0.0%"
            val totalMerges = statsList.sumOf { it.merges }
            val totalIceBroken = statsList.sumOf { it.iceBroken }
            val totalUndos = statsList.sumOf { it.undosUsed }

            AlertDialog(
                onDismissRequest = { showDashboardDialog = false },
                containerColor = Color(0xFFFFFDF9),
                title = {
                    Text(
                        text = "数据看板 · 闯关统计",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4A3F35)
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Overview Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF6F0)),
                            border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "数据总览",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4A3F35)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "总开局: $totalStarts", fontSize = 12.sp, color = Color(0xFF8C7E70))
                                    Text(text = "总通关: $totalWins", fontSize = 12.sp, color = Color(0xFF8C7E70))
                                    Text(text = "总胜率: $totalWinRateStr", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7A9E7E))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "累计合并: $totalMerges", fontSize = 12.sp, color = Color(0xFF8C7E70))
                                    Text(text = "累计破冰: $totalIceBroken", fontSize = 12.sp, color = Color(0xFF5C8D9E))
                                    Text(text = "累计撤回: $totalUndos", fontSize = 12.sp, color = Color(0xFFC97B63))
                                }
                            }
                        }

                        Text(
                            text = "分关明细",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A3F35)
                        )

                        // Scrollable List of per-level stats
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (stat in statsList) {
                                val level = LevelRepository.getLevel(stat.levelId)
                                val winRateStr = String.format(Locale.US, "%.1f%%", stat.winRatePercent)
                                val avgMovesStr = String.format(Locale.US, "%.1f", stat.avgRemainingMoves)

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                                    border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "第 ${stat.levelId} 关 · ${level.name}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF4A3F35)
                                            )
                                            Text(
                                                text = "胜率 $winRateStr",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF7A9E7E)
                                            )
                                        }
                                        Text(
                                            text = "尝试: ${stat.starts} | 通关: ${stat.wins} | 失败: ${stat.fails} | 重开: ${stat.restarts}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF8C7E70)
                                        )
                                        Text(
                                            text = "均余步数: $avgMovesStr | 破冰: ${stat.iceBroken} | 撤回: ${stat.undosUsed}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF8C7E70)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    OutlinedButton(
                        onClick = {
                            analyticsTracker.clearAll()
                            statsList = analyticsTracker.getAllStats()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC95B48)),
                        border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "清空统计", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showDashboardDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8F7A66)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "关闭", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            )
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
