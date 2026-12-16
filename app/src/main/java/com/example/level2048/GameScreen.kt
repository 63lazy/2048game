package com.example.level2048

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var gameState by remember { mutableStateOf(GameEngine.newGame()) }
    val currentGameState by rememberUpdatedState(gameState)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Section: Title, Scores, Restart Button
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2048",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScoreBox(label = "SCORE", score = gameState.score)
                    ScoreBox(label = "BEST", score = gameState.bestScore)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        gameState = GameEngine.newGame(bestScore = gameState.bestScore)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8F7A66)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "重新开始",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Middle Section: 4x4 Board with Gesture Control and Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(Color(0xFFBBADA0), shape = RoundedCornerShape(12.dp))
                .padding(8.dp)
                .pointerInput(Unit) {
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
                                    gameState = GameEngine.move(currentGameState, direction)
                                    hasMovedInCurrentDrag = true
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // 4x4 Grid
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
                            val value = gameState.board[r][c]
                            TileCell(
                                value = value,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Game Over Overlay
            if (gameState.isGameOver) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.75f), shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "游戏结束",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "最终得分: ${gameState.score}",
                            fontSize = 20.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                gameState = GameEngine.newGame(bestScore = gameState.bestScore)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF8F7A66)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "再来一局",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // Bottom space placeholder
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ScoreBox(label: String, score: Int) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFBBADA0)
        ),
        shape = RoundedCornerShape(6.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEEE4DA)
            )
            Text(
                text = "$score",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun TileCell(value: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                color = getTileColor(value),
                shape = RoundedCornerShape(6.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (value > 0) {
            Text(
                text = "$value",
                fontSize = getTileFontSize(value),
                fontWeight = FontWeight.Bold,
                color = getTileTextColor(value)
            )
        }
    }
}

private fun getTileColor(value: Int): Color {
    return when (value) {
        0 -> Color(0xFFCDC1B4).copy(alpha = 0.35f)
        2 -> Color(0xFFEEE4DA)
        4 -> Color(0xFFEDE0C8)
        8 -> Color(0xFFF2B179)
        16 -> Color(0xFFF59563)
        32 -> Color(0xFFF67C60)
        64 -> Color(0xFFF65E3B)
        128 -> Color(0xFFEDCF72)
        256 -> Color(0xFFEDCC61)
        512 -> Color(0xFFEDC850)
        1024 -> Color(0xFFEDC53F)
        2048 -> Color(0xFFEDC22E)
        else -> Color(0xFF3C3A32)
    }
}

private fun getTileTextColor(value: Int): Color {
    return if (value == 2 || value == 4) {
        Color(0xFF776E65)
    } else {
        Color.White
    }
}

private fun getTileFontSize(value: Int) = when {
    value < 100 -> 26.sp
    value < 1000 -> 20.sp
    else -> 16.sp
}
