package com.example.ui.rooms

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChocolateTreat
import com.example.ui.components.ChocolatePoopArtwork
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay

private data class FallingChocolate(
  val id: Int,
  val treat: ChocolateTreat,
  val xFraction: Float,
  var yPx: Float,
  val speedPxPerTick: Float,
)

@Composable
fun ChocolateCatchMiniGame(
  onCatchSound: () -> Unit,
  onClose: (caughtCount: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var score by remember { mutableIntStateOf(0) }
  var timeLeft by remember { mutableIntStateOf(20) }
  var isFinished by remember { mutableStateOf(false) }
  var restartKey by remember { mutableIntStateOf(0) }
  var playerXFraction by remember { mutableFloatStateOf(0.5f) }
  val fallingItems = remember { mutableStateListOf<FallingChocolate>() }

  BackHandler {
    onClose(score)
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFFFFF3DC), Color(0xFFFFD59E))
        )
      )
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    val density = LocalDensity.current
    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }
    val catcherSizePx = with(density) { 96.dp.toPx() }
    val chocolateSizePx = with(density) { 54.dp.toPx() }
    val catcherY = maxHeightPx - with(density) { 130.dp.toPx() }

    // Timer loop
    LaunchedEffect(restartKey) {
      score = 0
      timeLeft = 20
      isFinished = false
      fallingItems.clear()
      while (timeLeft > 0) {
        delay(1000L)
        timeLeft--
      }
      isFinished = true
    }

    // Physics & spawning loop
    LaunchedEffect(restartKey, isFinished) {
      var nextId = 1
      var tick = 0
      while (!isFinished) {
        delay(24L)
        tick++
        if (tick % 20 == 0) {
          val treat = ChocolateTreat.entries.random()
          fallingItems.add(
            FallingChocolate(
              id = nextId++,
              treat = treat,
              xFraction = Random.nextFloat() * 0.80f + 0.10f,
              yPx = -chocolateSizePx,
              speedPxPerTick = with(density) { (4.5f + Random.nextFloat() * 3.5f).dp.toPx() },
            )
          )
        }

        val playerCenterX = playerXFraction * (maxWidthPx - catcherSizePx) + catcherSizePx / 2f
        val toRemove = mutableListOf<FallingChocolate>()
        for (i in fallingItems.indices) {
          val item = fallingItems[i]
          val newY = item.yPx + item.speedPxPerTick
          fallingItems[i] = item.copy(yPx = newY)

          val itemCenterX = item.xFraction * maxWidthPx
          val itemBottom = newY + chocolateSizePx
          val caught = itemBottom >= catcherY &&
            newY <= catcherY + catcherSizePx * 0.7f &&
            abs(itemCenterX - playerCenterX) < catcherSizePx * 0.58f

          if (caught) {
            score += if (item.treat == ChocolateTreat.GOLD) 2 else 1
            onCatchSound()
            toRemove.add(fallingItems[i])
          } else if (newY > maxHeightPx) {
            toRemove.add(fallingItems[i])
          }
        }
        fallingItems.removeAll(toRemove)
      }
    }

    // Playable drag field
    Box(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectDragGestures { change, dragAmount ->
            change.consume()
            val deltaFrac = dragAmount.x / (maxWidthPx - catcherSizePx).coerceAtLeast(1f)
            playerXFraction = (playerXFraction + deltaFrac).coerceIn(0f, 1f)
          }
        }
    ) {
      // Falling 💩 Chocolates
      fallingItems.forEach { item ->
        ChocolatePoopArtwork(
          treat = item.treat,
          modifier = Modifier
            .size(54.dp)
            .offset {
              IntOffset(
                x = (item.xFraction * maxWidthPx - chocolateSizePx / 2f).roundToInt(),
                y = item.yPx.roundToInt(),
              )
            },
        )
      }

      // Catcher (Pearl!)
      Box(
        modifier = Modifier
          .size(96.dp)
          .offset {
            IntOffset(
              x = (playerXFraction * (maxWidthPx - catcherSizePx)).roundToInt(),
              y = catcherY.roundToInt(),
            )
          }
          .clip(RoundedCornerShape(26.dp))
          .border(3.dp, PearlAmber, RoundedCornerShape(26.dp))
      ) {
        Image(
          painter = painterResource(id = R.drawable.pearl_character),
          contentDescription = stringResource(R.string.cd_pearl_character),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    // Top HUD for mini-game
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
        onClick = { onClose(score) },
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(Color.White.copy(alpha = 0.9f))
          .testTag("minigame_close_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.minigame_close),
          tint = PearlDeepCocoa,
        )
      }
    }

    // End-of-round Summary Card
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
              text = stringResource(R.string.minigame_finish_reward, score, score * 3),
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
                onClick = { onClose(score) },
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
