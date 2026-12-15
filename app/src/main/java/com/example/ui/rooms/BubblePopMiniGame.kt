package com.example.ui.rooms

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.YellowWaterBright
import com.example.ui.theme.YellowWaterDeep
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay

private enum class BubbleKind {
  YELLOW_BUBBLE,
  GOLD_CHOCO,
  BOMB,
}

private data class FloatingBubble(
  val id: Int,
  val kind: BubbleKind,
  val xFraction: Float,
  var yPx: Float,
  val speedPx: Float,
  val sizeDp: Float,
)

@Composable
fun BubblePopMiniGame(
  onPopSound: () -> Unit,
  onGoldSound: () -> Unit,
  onBombSound: () -> Unit,
  onClose: (score: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var score by remember { mutableIntStateOf(0) }
  var timeLeft by remember { mutableIntStateOf(20) }
  var isFinished by remember { mutableStateOf(false) }
  var restartKey by remember { mutableIntStateOf(0) }
  val bubbles = remember { mutableStateListOf<FloatingBubble>() }

  BackHandler {
    onClose(score.coerceAtLeast(0))
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFFB2EBF2), YellowWaterBright.copy(alpha = 0.72f))
        )
      )
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    val density = LocalDensity.current
    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }

    LaunchedEffect(restartKey) {
      score = 0
      timeLeft = 20
      isFinished = false
      bubbles.clear()
      while (timeLeft > 0) {
        delay(1000L)
        timeLeft--
      }
      isFinished = true
    }

    LaunchedEffect(restartKey, isFinished) {
      var nextId = 1
      var tick = 0
      while (!isFinished) {
        delay(24L)
        tick++
        if (tick % 13 == 0) {
          val roll = Random.nextFloat()
          val kind = when {
            roll < 0.18f -> BubbleKind.BOMB
            roll < 0.34f -> BubbleKind.GOLD_CHOCO
            else -> BubbleKind.YELLOW_BUBBLE
          }
          val sizeDp = if (kind == BubbleKind.GOLD_CHOCO) 64f else 70f
          bubbles.add(
            FloatingBubble(
              id = nextId++,
              kind = kind,
              xFraction = Random.nextFloat() * 0.76f + 0.08f,
              yPx = maxHeightPx + 40f,
              speedPx = with(density) { (4.0f + Random.nextFloat() * 3.8f).dp.toPx() },
              sizeDp = sizeDp,
            )
          )
        }

        val toRemove = mutableListOf<FloatingBubble>()
        for (i in bubbles.indices) {
          val b = bubbles[i]
          val ny = b.yPx - b.speedPx
          bubbles[i] = b.copy(yPx = ny)
          if (ny < -with(density) { 100.dp.toPx() }) {
            toRemove.add(bubbles[i])
          }
        }
        bubbles.removeAll(toRemove)
      }
    }

    // Floating Tappable Bubbles
    Box(modifier = Modifier.fillMaxSize()) {
      bubbles.forEach { b ->
        val sizePx = with(density) { b.sizeDp.dp.toPx() }
        Box(
          modifier = Modifier
            .size(b.sizeDp.dp)
            .offset {
              IntOffset(
                x = (b.xFraction * (maxWidthPx - sizePx)).roundToInt(),
                y = b.yPx.roundToInt(),
              )
            }
            .clip(CircleShape)
            .clickable(
              interactionSource = remember(b.id) { MutableInteractionSource() },
              indication = null,
            ) {
              if (!isFinished) {
                bubbles.remove(b)
                when (b.kind) {
                  BubbleKind.YELLOW_BUBBLE -> {
                    score += 1
                    onPopSound()
                  }
                  BubbleKind.GOLD_CHOCO -> {
                    score += 3
                    onGoldSound()
                  }
                  BubbleKind.BOMB -> {
                    score = (score - 2).coerceAtLeast(0)
                    onBombSound()
                  }
                }
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          when (b.kind) {
            BubbleKind.YELLOW_BUBBLE -> {
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                  brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.85f), YellowWaterBright, YellowWaterDeep)
                  ),
                )
                drawCircle(
                  color = Color.White.copy(alpha = 0.7f),
                  radius = size.minDimension * 0.14f,
                  center = Offset(size.width * 0.34f, size.height * 0.30f),
                )
              }
            }
            BubbleKind.GOLD_CHOCO -> {
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = PearlAmber.copy(alpha = 0.85f))
              }
              Text(text = "💩", fontSize = 30.sp)
            }
            BubbleKind.BOMB -> {
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = Color(0xFF2B2D42).copy(alpha = 0.9f))
              }
              Text(text = "💣", fontSize = 30.sp)
            }
          }
        }
      }
    }

    // Top HUD
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 4.dp,
      ) {
        Text(
          text = stringResource(R.string.minigame_score, score),
          style = MaterialTheme.typography.titleMedium,
          color = PearlDeepCocoa,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }

      Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 4.dp,
      ) {
        Text(
          text = stringResource(R.string.minigame_time, timeLeft),
          style = MaterialTheme.typography.titleMedium,
          color = PearlDeepCocoa,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }

      IconButton(
        onClick = { onClose(score.coerceAtLeast(0)) },
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.9f))
          .testTag("bubble_game_close"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.minigame_close),
          tint = PearlDeepCocoa,
        )
      }
    }

    if (isFinished) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = Color.White,
          shadowElevation = 10.dp,
          modifier = Modifier.padding(24.dp),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.minigame_finish_title),
              style = MaterialTheme.typography.headlineMedium,
              color = PearlDeepCocoa,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.minigame_bubbles_reward, score, score * 2),
              style = MaterialTheme.typography.bodyLarge,
              color = PearlDeepCocoa,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Button(
                onClick = { restartKey++ },
                colors = ButtonDefaults.buttonColors(
                  containerColor = PearlAmber,
                  contentColor = PearlDeepCocoa,
                ),
              ) {
                Text(stringResource(R.string.minigame_play_again))
              }
              Button(
                onClick = { onClose(score.coerceAtLeast(0)) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = PearlDeepCocoa,
                  contentColor = Color.White,
                ),
              ) {
                Text(stringResource(R.string.minigame_close))
              }
            }
          }
        }
      }
    }
  }
}
