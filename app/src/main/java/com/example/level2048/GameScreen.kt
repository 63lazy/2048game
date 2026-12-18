package com.example.level2048

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun GameScreen(
    level: LevelConfig,
    bestScore: Int,
    hasNextLevel: Boolean,
    unlockedCodex: Set<Int>,
    analyticsTracker: AnalyticsTracker,
    onCodexUnlock: (List<Int>) -> Unit,
    onScoreUpdate: (Int) -> Unit,
    onLevelWon: () -> Unit,
    onNextLevel: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var gameState by remember { mutableStateOf(GameEngine.newGame(level, bestScore)) }
    var previousState by remember { mutableStateOf<GameState?>(null) }
    var undoRemaining by remember { mutableIntStateOf(1) }
    var hasReportedEndForSession by remember { mutableStateOf(false) }
    var newCodexPlant by remember { mutableStateOf<PlantStage?>(null) }

    val boardShakeX = remember { Animatable(0f) }
    val boardShakeY = remember { Animatable(0f) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var shakeIntensity by remember { mutableFloatStateOf(0f) }

    val currentGameState by rememberUpdatedState(gameState)
    val currentUnlockedCodex by rememberUpdatedState(unlockedCodex)
    val currentOnCodexUnlock by rememberUpdatedState(onCodexUnlock)
    val haptic = LocalHapticFeedback.current

    val resetGame = {
        gameState = GameEngine.newGame(level, gameState.bestScore)
        previousState = null
        undoRemaining = 1
        shakeTrigger = 0
        shakeIntensity = 0f
        newCodexPlant = null
    }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            val intensity = shakeIntensity
            coroutineScope {
                launch {
                    boardShakeX.snapTo(0f)
                    boardShakeX.animateTo(intensity, tween(30))
                    boardShakeX.animateTo(-intensity, tween(30))
                    boardShakeX.animateTo(intensity * 0.6f, tween(30))
                    boardShakeX.animateTo(-intensity * 0.35f, tween(30))
                    boardShakeX.animateTo(0f, tween(40))
                }
                launch {
                    boardShakeY.snapTo(0f)
                    boardShakeY.animateTo(intensity * 0.25f, tween(30))
                    boardShakeY.animateTo(-intensity * 0.25f, tween(30))
                    boardShakeY.animateTo(intensity * 0.15f, tween(30))
                    boardShakeY.animateTo(0f, tween(70))
                }
            }
        }
    }

    LaunchedEffect(level.id) {
        gameState = GameEngine.newGame(level, bestScore)
        previousState = null
        undoRemaining = 1
        shakeTrigger = 0
        shakeIntensity = 0f
        boardShakeX.snapTo(0f)
        boardShakeY.snapTo(0f)
        newCodexPlant = null

        hasReportedEndForSession = false
        analyticsTracker.trackLevelStart(level.id)
    }

    LaunchedEffect(gameState.score) {
        onScoreUpdate(gameState.score)
    }

    LaunchedEffect(gameState.status) {
        if (gameState.status == GameStatus.WON) {
            onLevelWon()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFFFAF6F0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Back, Title, Restart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBackToMenu,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4A3F35)),
                    border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "返回", fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "第 ${level.id} 关 · ${level.name}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A3F35)
                )

                Button(
                    onClick = {
                        if (gameState.status == GameStatus.PLAYING && gameState.movesUsed > 0) {
                            analyticsTracker.trackLevelRestart(level.id)
                        }
                        resetGame()
                        hasReportedEndForSession = false
                        analyticsTracker.trackLevelStart(level.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8F7A66)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "重开", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Info Cards: Target Tile, Remaining Moves, Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoCard(
                    label = "目标方块",
                    value = "${level.targetValue}",
                    valueColor = Color(0xFFC97B63),
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    label = "剩余步数",
                    value = "${gameState.remainingMoves}",
                    valueColor = if (gameState.remainingMoves <= 5) Color(0xFFC95B48) else Color(0xFF4A3F35),
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    label = "当前得分",
                    value = "${gameState.score}",
                    valueColor = Color(0xFF7A9E7E),
                    modifier = Modifier.weight(1f)
                )
            }

            // Micro-tip & Undo Row (Fixed 28.dp height to prevent layout jumps)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val feedback = gameState.lastFeedback
                    val codexPlant = newCodexPlant
                    when {
                        codexPlant != null -> {
                            Text(
                                text = "🌱 图鉴上新：${codexPlant.name} (${codexPlant.value}) 已收录！",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5B8A62),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        gameState.moveSeq > 0 && feedback.comboBonusMoves > 0 -> {
                            Text(
                                text = "🔥 ${feedback.currentCombo}连击！步数 +${feedback.comboBonusMoves}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD96B43)
                            )
                        }
                        gameState.moveSeq > 0 && feedback.iceBrokenCount > 0 -> {
                            Text(
                                text = "❄ 破冰成功！合成 ${feedback.maxMergedValue}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5C8D9E)
                            )
                        }
                        gameState.moveSeq > 0 && feedback.maxMergedValue >= 64 -> {
                            Text(
                                text = "✨ 精彩合成 ${feedback.maxMergedValue}！",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC97B63)
                            )
                        }
                        gameState.comboCount >= 1 -> {
                            Text(
                                text = "🔥 连击 x${gameState.comboCount} (满3加步)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFC97B63)
                            )
                        }
                        else -> {
                            Text(
                                text = level.subtitle,
                                fontSize = 13.sp,
                                color = Color(0xFF8C7E70)
                            )
                        }
                    }
                }

                val canUndo = gameState.status == GameStatus.PLAYING && undoRemaining > 0 && previousState != null
                OutlinedButton(
                    onClick = {
                        val prev = previousState
                        if (prev != null && canUndo) {
                            analyticsTracker.trackUndoUsed(level.id)
                            gameState = prev
                            previousState = null
                            undoRemaining = 0
                            newCodexPlant = null
                        }
                    },
                    enabled = canUndo,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF4A3F35),
                        disabledContentColor = Color(0xFFA89F91)
                    ),
                    border = BorderStroke(1.dp, if (canUndo) Color(0xFFE8DFD3) else Color(0xFFF0EAE1)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        text = "撤回 ($undoRemaining)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Middle: 4x4 Grid Board (Symmetrical Padding & Aspect Ratio)
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = boardShakeX.value
                        translationY = boardShakeY.value
                    }
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFD8CFC4), shape = RoundedCornerShape(12.dp))
                    .padding(8.dp)
                    .pointerInput(level.id) {
                        var totalDragX = 0f
                        var totalDragY = 0f
                        var hasMovedInCurrentDrag = false

                        detectDragGestures(
                            onDragStart = {
                                totalDragX = 0f
                                totalDragY = 0f
                                hasMovedInCurrentDrag = false
                            },
                            onDragEnd = {
                                totalDragX = 0f
                                totalDragY = 0f
                                hasMovedInCurrentDrag = false
                            },
                            onDragCancel = {
                                totalDragX = 0f
                                totalDragY = 0f
                                hasMovedInCurrentDrag = false
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (!hasMovedInCurrentDrag) {
                                    totalDragX += dragAmount.x
                                    totalDragY += dragAmount.y
                                    val threshold = 50f
                                    if (abs(totalDragX) > threshold || abs(totalDragY) > threshold) {
                                        val direction = if (abs(totalDragX) > abs(totalDragY)) {
                                            if (totalDragX > 0) Direction.RIGHT else Direction.LEFT
                                        } else {
                                            if (totalDragY > 0) Direction.DOWN else Direction.UP
                                        }

                                        val nextState = GameEngine.move(currentGameState, direction)
                                        if (nextState != currentGameState) {
                                            previousState = currentGameState
                                            gameState = nextState
                                            hasMovedInCurrentDrag = true

                                            val feedback = nextState.lastFeedback
                                            val newlyUnlockedValues = feedback.mergedValues
                                                .filter { it !in currentUnlockedCodex && PlantCodex.getByValue(it) != null }
                                                .sorted()
                                            if (newlyUnlockedValues.isNotEmpty()) {
                                                currentOnCodexUnlock(newlyUnlockedValues)
                                                newCodexPlant = PlantCodex.getByValue(newlyUnlockedValues.last())
                                            } else {
                                                newCodexPlant = null
                                            }

                                            if (feedback.mergeCount > 0 || feedback.iceBrokenCount > 0) {
                                                analyticsTracker.trackMoveResult(level.id, feedback.mergeCount, feedback.iceBrokenCount)
                                            }

                                            val isIceBroken = feedback.iceBrokenCount > 0
                                            val isWon = nextState.status == GameStatus.WON
                                            val isLost = nextState.status == GameStatus.LOST
                                            val maxVal = feedback.maxMergedValue

                                            if (isWon && !hasReportedEndForSession) {
                                                hasReportedEndForSession = true
                                                analyticsTracker.trackLevelWin(level.id, nextState.remainingMoves, nextState.score)
                                            } else if (isLost && !hasReportedEndForSession) {
                                                hasReportedEndForSession = true
                                                val reason = if (nextState.remainingMoves <= 0) "out_of_moves" else "no_valid_moves"
                                                analyticsTracker.trackLevelFail(level.id, reason)
                                            }

                                            if (isWon || isIceBroken) {
                                                shakeIntensity = 20f
                                                shakeTrigger++
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            } else if (maxVal >= 64) {
                                                shakeIntensity = 14f
                                                shakeTrigger++
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            } else if (feedback.comboBonusMoves > 0) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            } else if (feedback.mergeCount > 0) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // 4x4 Cells
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0 until 4) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until 4) {
                                val cell = gameState.board[r][c]
                                val isMerged = Pair(r, c) in gameState.lastFeedback.mergedCells
                                GameCell(
                                    cell = cell,
                                    isMerged = isMerged,
                                    moveSeq = gameState.moveSeq,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                // Game Dialog Overlays (WON / LOST)
                if (gameState.status == GameStatus.WON) {
                    StatusOverlay(
                        title = "闯关成功！",
                        message = "本关得分: ${gameState.score}  |  消耗步数: ${gameState.movesUsed}",
                        primaryButtonText = if (hasNextLevel) "下一关" else "重玩本关",
                        onPrimaryClick = {
                            if (hasNextLevel) {
                                onNextLevel()
                            } else {
                                resetGame()
                                hasReportedEndForSession = false
                                analyticsTracker.trackLevelStart(level.id)
                            }
                        },
                        secondaryButtonText = "返回选关",
                        onSecondaryClick = onBackToMenu
                    )
                } else if (gameState.status == GameStatus.LOST) {
                    val reason = if (gameState.remainingMoves <= 0) "步数已用尽" else "棋盘已无路可走"
                    StatusOverlay(
                        title = "挑战未成功",
                        message = "$reason\n最终得分: ${gameState.score}",
                        primaryButtonText = "再试一次",
                        onPrimaryClick = {
                            resetGame()
                            hasReportedEndForSession = false
                            analyticsTracker.trackLevelStart(level.id)
                        },
                        secondaryButtonText = "返回选关",
                        onSecondaryClick = onBackToMenu
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
        border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF8C7E70)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@Composable
private fun GameCell(
    cell: Cell,
    isMerged: Boolean,
    moveSeq: Int,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }

    LaunchedEffect(moveSeq) {
        if (isMerged && moveSeq > 0) {
            scale.snapTo(1f)
            scale.animateTo(1.14f, animationSpec = tween(80))
            scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.55f))
        }
    }

    val shape = RoundedCornerShape(6.dp)

    val (bgColor, borderStroke) = when (cell.type) {
        CellType.EMPTY -> Pair(Color(0xFFE0D6C8), null)
        CellType.OBSTACLE -> Pair(Color(0xFF6E655F), null)
        CellType.FROZEN -> Pair(Color(0xFFDCE9EE), BorderStroke(2.dp, Color(0xFF7FA9BA)))
        CellType.NORMAL -> Pair(getNormalTileBgColor(cell.value), null)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .background(color = bgColor, shape = shape)
            .then(
                if (borderStroke != null) Modifier.border(borderStroke, shape) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when (cell.type) {
            CellType.EMPTY -> { /* Render nothing */ }
            CellType.OBSTACLE -> {
                Text(
                    text = "石",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEAE2D6)
                )
            }
            CellType.FROZEN -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "❄",
                        fontSize = 12.sp,
                        color = Color(0xFF4A7C91)
                    )
                    Text(
                        text = "${cell.value}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2C5668)
                    )
                }
            }
            CellType.NORMAL -> {
                val plantName = PlantCodex.getByValue(cell.value)?.name
                val textColor = getNormalTileTextColor(cell.value)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = "${cell.value}",
                        fontSize = getNormalTileFontSize(cell.value),
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        maxLines = 1
                    )
                    if (plantName != null) {
                        Text(
                            text = plantName,
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            color = textColor.copy(alpha = 0.78f),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun getNormalTileBgColor(value: Int): Color {
    return when (value) {
        2 -> Color(0xFFF7F2EA)
        4 -> Color(0xFFEDD5B3)
        8 -> Color(0xFFE4CBB4)
        16 -> Color(0xFFDBB198)
        32 -> Color(0xFFD1977D)
        64 -> Color(0xFFC77D63)
        128 -> Color(0xFFE6C587)
        256 -> Color(0xFFE0B96C)
        512 -> Color(0xFFDAAD52)
        1024 -> Color(0xFFD49B35)
        2048 -> Color(0xFFC2821E)
        else -> Color(0xFF7A9E7E)
    }
}

private fun getNormalTileTextColor(value: Int): Color {
    return if (value == 2 || value == 4) {
        Color(0xFF4A3F35)
    } else {
        Color.White
    }
}

private fun getNormalTileFontSize(value: Int) = when {
    value < 100 -> 24.sp
    value < 1000 -> 18.sp
    else -> 14.sp
}

@Composable
private fun StatusOverlay(
    title: String,
    message: String,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    secondaryButtonText: String,
    onSecondaryClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
            border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A3F35)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    fontSize = 14.sp,
                    color = Color(0xFF8C7E70),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4A3F35)),
                        border = BorderStroke(1.dp, Color(0xFFE8DFD3)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = secondaryButtonText, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onPrimaryClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC97B63)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = primaryButtonText, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
