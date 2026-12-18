package com.example.level2048

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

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

    var iceBurstSeq by remember { mutableIntStateOf(0) }
    var iceBurstParticles by remember { mutableStateOf<List<IceShardParticle>>(emptyList()) }
    val iceBurstProgress = remember { Animatable(0f) }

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
        iceBurstParticles = emptyList()
    }

    LaunchedEffect(iceBurstSeq) {
        if (iceBurstSeq > 0) {
            iceBurstProgress.snapTo(0f)
            iceBurstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = LinearEasing)
            )
            iceBurstParticles = emptyList()
        }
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
        iceBurstParticles = emptyList()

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

            // Middle: 4x4 Grid Board (Double-layer warm wood frame + recessed slot + particle overlay)
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = boardShakeX.value
                        translationY = boardShakeY.value
                    }
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFC5B6A4), shape = RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color(0xFFB3A28E), shape = RoundedCornerShape(16.dp))
                    .padding(6.dp)
                    .background(Color(0xFFD8CFC4), shape = RoundedCornerShape(11.dp))
                    .border(1.dp, Color(0xFFC9BEB0), shape = RoundedCornerShape(11.dp))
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

                                            if (isIceBroken) {
                                                iceBurstParticles = createIceShardBurst(feedback.mergedCells)
                                                iceBurstSeq++
                                            }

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

                // Ice shatter crystal particle overlay (non-intercepting Canvas above grid)
                if (iceBurstParticles.isNotEmpty() && iceBurstProgress.value < 1f) {
                    IceCrystalBurstOverlay(
                        particles = iceBurstParticles,
                        progress = iceBurstProgress.value,
                        modifier = Modifier.fillMaxSize()
                    )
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
                        onSecondaryClick = onBackToMenu,
                        showCelebrationParticles = true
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

    val shape = RoundedCornerShape(7.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        contentAlignment = Alignment.Center
    ) {
        when (cell.type) {
            CellType.EMPTY -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE0D6C8), shape = shape)
                )
            }
            CellType.OBSTACLE -> {
                CobblestoneTile(modifier = Modifier.fillMaxSize())
            }
            CellType.FROZEN -> {
                val baseColor = Color(0xFFDCE9EE)
                val bevelColor = Color(0xFFB1CCD7)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bevelColor, shape = shape)
                        .padding(bottom = 3.dp)
                        .background(baseColor, shape = shape)
                        .border(BorderStroke(1.5.dp, Color(0xFF7FA9BA)), shape = shape),
                    contentAlignment = Alignment.Center
                ) {
                    FrostTextureCanvas(modifier = Modifier.fillMaxSize())
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "❄",
                            fontSize = 11.sp,
                            lineHeight = 12.sp,
                            color = Color(0xFF4A7C91)
                        )
                        Text(
                            text = "${cell.value}",
                            fontSize = if (cell.value >= 100) 15.sp else 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C5668),
                            maxLines = 1
                        )
                    }
                }
            }
            CellType.NORMAL -> {
                val bgColor = getNormalTileBgColor(cell.value)
                val bevelColor = darkenColor(bgColor, 0.18f)
                val topHighlight = Color.White.copy(alpha = if (cell.value <= 4) 0.45f else 0.25f)
                val plantName = PlantCodex.getByValue(cell.value)?.name
                val textColor = getNormalTileTextColor(cell.value)

                // 3D wooden block body with bottom shadow edge & top highlight rim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = bevelColor, shape = shape)
                        .padding(bottom = 3.dp)
                        .background(color = bgColor, shape = shape)
                        .border(BorderStroke(1.dp, topHighlight), shape = shape),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle botanical badge in top-right corner without obstructing center value
                    if (plantName != null) {
                        PlantArtIcon(
                            value = cell.value,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                                .size(14.dp),
                            alpha = if (cell.value <= 4) 0.28f else 0.30f
                        )
                    }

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
}

@Composable
private fun CobblestoneTile(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = w * 0.14f

        // Bottom 3D stone shadow base
        drawRoundRect(
            color = Color(0xFF564E48),
            topLeft = Offset(0f, h * 0.04f),
            size = Size(w, h * 0.96f),
            cornerRadius = CornerRadius(r, r)
        )
        // Main cobblestone body
        drawRoundRect(
            color = Color(0xFF6E655F),
            topLeft = Offset.Zero,
            size = Size(w, h * 0.93f),
            cornerRadius = CornerRadius(r, r)
        )
        // Rounded upper stone facet
        val facet = Path().apply {
            moveTo(w * 0.20f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.12f)
            quadraticBezierTo(w * 0.88f, h * 0.24f, w * 0.84f, h * 0.64f)
            quadraticBezierTo(w * 0.56f, h * 0.78f, w * 0.18f, h * 0.70f)
            quadraticBezierTo(w * 0.12f, h * 0.40f, w * 0.20f, h * 0.14f)
            close()
        }
        drawPath(facet, Color(0xFF7D746D))

        // Top-left stone bevel highlight
        drawArc(
            color = Color(0xFF998E86),
            startAngle = 195f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.14f),
            size = Size(w * 0.55f, h * 0.42f),
            style = Stroke(width = (w * 0.03f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )

        // Subtle stone grain fissure & speckles
        drawLine(
            color = Color(0xFF524A44),
            start = Offset(w * 0.28f, h * 0.56f),
            end = Offset(w * 0.46f, h * 0.47f),
            strokeWidth = (w * 0.025f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF524A44),
            start = Offset(w * 0.46f, h * 0.47f),
            end = Offset(w * 0.58f, h * 0.52f),
            strokeWidth = (w * 0.022f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
        drawCircle(Color(0xFF5A524C), radius = w * 0.024f, center = Offset(w * 0.68f, h * 0.30f))
        drawCircle(Color(0xFF5A524C), radius = w * 0.018f, center = Offset(w * 0.33f, h * 0.32f))
    }
}

@Composable
private fun FrostTextureCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Translucent diagonal ice sheen
        val sheen = Path().apply {
            moveTo(w * 0.10f, 0f)
            lineTo(w * 0.42f, 0f)
            lineTo(0f, h * 0.42f)
            lineTo(0f, h * 0.10f)
            close()
        }
        drawPath(sheen, Color.White.copy(alpha = 0.42f))

        val sheen2 = Path().apply {
            moveTo(w * 0.62f, 0f)
            lineTo(w * 0.78f, 0f)
            lineTo(0f, h * 0.78f)
            lineTo(0f, h * 0.62f)
            close()
        }
        drawPath(sheen2, Color.White.copy(alpha = 0.24f))

        // Delicate 6-armed snowflake watermark behind the ice number
        val cx = w * 0.77f
        val cy = h * 0.74f
        val arm = min(w, h) * 0.15f
        val flakeColor = Color(0xFF6A9BB0).copy(alpha = 0.45f)
        val strokeW = (w * 0.022f).coerceAtLeast(1f)
        for (i in 0 until 6) {
            val angle = i * (PI / 3.0)
            val ex = cx + (cos(angle) * arm).toFloat()
            val ey = cy + (sin(angle) * arm).toFloat()
            drawLine(flakeColor, Offset(cx, cy), Offset(ex, ey), strokeWidth = strokeW, cap = StrokeCap.Round)
        }
    }
}

private data class IceShardParticle(
    val startXRatio: Float,
    val startYRatio: Float,
    val vxRatio: Float,
    val vyRatio: Float,
    val sizeDp: Float,
    val rotationDeg: Float,
    val spinDeg: Float,
    val color: Color
)

private fun createIceShardBurst(mergedCells: Set<Pair<Int, Int>>): List<IceShardParticle> {
    val origins = if (mergedCells.isNotEmpty()) mergedCells.toList() else listOf(Pair(1, 1))
    val colors = listOf(
        Color(0xFFFFFFFF),
        Color(0xFFE4F5FC),
        Color(0xFFB3E0F2),
        Color(0xFF7FA9BA)
    )
    val totalCount = 16
    val list = ArrayList<IceShardParticle>(totalCount)
    for (i in 0 until totalCount) {
        val (r, c) = origins[i % origins.size]
        val baseAngle = (i.toFloat() / totalCount) * (2f * PI.toFloat()) + (Random.nextFloat() - 0.5f) * 0.4f
        val speed = 0.16f + Random.nextFloat() * 0.22f
        list.add(
            IceShardParticle(
                startXRatio = (c + 0.5f) / 4f,
                startYRatio = (r + 0.5f) / 4f,
                vxRatio = cos(baseAngle) * speed,
                vyRatio = sin(baseAngle) * speed - 0.08f,
                sizeDp = 5f + Random.nextFloat() * 5f,
                rotationDeg = Random.nextFloat() * 360f,
                spinDeg = (Random.nextFloat() - 0.5f) * 320f,
                color = colors[i % colors.size]
            )
        )
    }
    return list
}

@Composable
private fun IceCrystalBurstOverlay(
    particles: List<IceShardParticle>,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val t = progress.coerceIn(0f, 1f)
        val alpha = (1f - t * t).coerceIn(0f, 1f)
        val gravity = 0.28f
        val w = size.width
        val h = size.height

        for (p in particles) {
            val px = (p.startXRatio + p.vxRatio * t) * w
            val py = (p.startYRatio + p.vyRatio * t + 0.5f * gravity * t * t) * h
            val s = p.sizeDp.dp.toPx() * (1f - t * 0.35f)
            val rot = p.rotationDeg + p.spinDeg * t

            rotate(degrees = rot, pivot = Offset(px, py)) {
                val diamond = Path().apply {
                    moveTo(px, py - s)
                    lineTo(px + s * 0.62f, py)
                    lineTo(px, py + s)
                    lineTo(px - s * 0.62f, py)
                    close()
                }
                drawPath(diamond, p.color.copy(alpha = alpha))
            }
        }
    }
}

private data class VictoryPetal(
    val xRatio: Float,
    val yOffset: Float,
    val speedY: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val sizeDp: Float,
    val spinSpeed: Float,
    val isGoldMote: Boolean,
    val color: Color
)

@Composable
private fun VictoryCelebrationParticles(modifier: Modifier = Modifier) {
    val petals = remember {
        val colors = listOf(
            Color(0xFFF6CAD6),
            Color(0xFFE89BAE),
            Color(0xFFFCE4EC),
            Color(0xFFFFE484),
            Color(0xFFF3C853)
        )
        List(26) { idx ->
            val isGold = idx % 3 == 0
            VictoryPetal(
                xRatio = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speedY = 0.14f + Random.nextFloat() * 0.14f,
                swayAmp = 0.025f + Random.nextFloat() * 0.03f,
                swayFreq = 1.5f + Random.nextFloat() * 1.8f,
                phase = Random.nextFloat() * (2f * PI.toFloat()),
                sizeDp = if (isGold) (3.5f + Random.nextFloat() * 2.5f) else (6f + Random.nextFloat() * 4.5f),
                spinSpeed = 40f + Random.nextFloat() * 60f,
                isGoldMote = isGold,
                color = if (isGold) colors[3 + (idx % 2)] else colors[idx % 3]
            )
        }
    }

    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    var startMillis by remember { mutableLongStateOf(-1L) }

    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameMillis { frameMs ->
                if (startMillis < 0L) startMillis = frameMs
                elapsedSeconds = (frameMs - startMillis) / 1000f
            }
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (p in petals) {
            val yFrac = (p.yOffset + elapsedSeconds * p.speedY) % 1.15f - 0.07f
            val xFrac = p.xRatio + sin(elapsedSeconds * p.swayFreq + p.phase) * p.swayAmp
            val px = xFrac * w
            val py = yFrac * h
            val sz = p.sizeDp.dp.toPx()

            if (p.isGoldMote) {
                val pulse = 0.45f + 0.35f * sin(elapsedSeconds * 3f + p.phase)
                drawCircle(
                    color = p.color.copy(alpha = pulse.coerceIn(0.2f, 0.85f)),
                    radius = sz,
                    center = Offset(px, py)
                )
            } else {
                rotate(degrees = elapsedSeconds * p.spinSpeed + p.phase * 57f, pivot = Offset(px, py)) {
                    drawOval(
                        color = p.color.copy(alpha = 0.82f),
                        topLeft = Offset(px - sz * 0.6f, py - sz * 0.4f),
                        size = Size(sz * 1.2f, sz * 0.8f)
                    )
                }
            }
        }
    }
}

private fun darkenColor(color: Color, factor: Float): Color {
    val keep = (1f - factor).coerceIn(0f, 1f)
    return Color(
        red = color.red * keep,
        green = color.green * keep,
        blue = color.blue * keep,
        alpha = color.alpha
    )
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
    onSecondaryClick: () -> Unit,
    showCelebrationParticles: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f), shape = RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (showCelebrationParticles) {
            VictoryCelebrationParticles(modifier = Modifier.fillMaxSize())
        }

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
