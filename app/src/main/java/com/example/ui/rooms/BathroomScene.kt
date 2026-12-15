package com.example.ui.rooms

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PearlState
import com.example.ui.components.PearlCharacterView
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.YellowWaterBright
import com.example.ui.theme.YellowWaterDeep
import com.example.ui.theme.YellowWaterFoam
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BathroomScene(
  state: PearlState,
  onScrubSponge: (Float) -> Unit,
  onRinseYellowWater: () -> Unit,
  onPokePearl: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "yellow_water")
  val wavePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "wave_phase",
  )

  var spongeOffset by remember { mutableStateOf(Offset.Zero) }
  var isDraggingSponge by remember { mutableStateOf(false) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompactHeight = maxHeight < 640.dp
    val charSize = if (isCompactHeight) 190.dp else 230.dp

    // Bathroom Tiled Wall + Showerhead Backdrop
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFE0F7FA), Color(0xFFB2EBF2)),
          startY = 0f,
          endY = h,
        )
      )

      // Ceramic tile grid
      val tile = 44.dp.toPx()
      var y = 0f
      while (y < h * 0.78f) {
        drawLine(
          color = Color.White.copy(alpha = 0.55f),
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = 2.dp.toPx(),
        )
        y += tile
      }
      var x = 0f
      while (x < w) {
        drawLine(
          color = Color.White.copy(alpha = 0.45f),
          start = Offset(x, 0f),
          end = Offset(x, h * 0.78f),
          strokeWidth = 2.dp.toPx(),
        )
        x += tile
      }

      // Bathroom Spa Mirror on left wall
      val mirrorLeft = w * 0.08f
      val mirrorTop = h * 0.17f
      val mirrorW = w * 0.28f
      val mirrorH = h * 0.19f
      drawRoundRect(
        color = Color(0xFFE1F5FE),
        topLeft = Offset(mirrorLeft, mirrorTop),
        size = Size(mirrorW, mirrorH),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
      )
      drawRoundRect(
        color = Color.White.copy(alpha = 0.75f),
        topLeft = Offset(mirrorLeft, mirrorTop),
        size = Size(mirrorW, mirrorH),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx()),
      )
      drawLine(
        color = Color.White.copy(alpha = 0.55f),
        start = Offset(mirrorLeft + mirrorW * 0.25f, mirrorTop + mirrorH * 0.20f),
        end = Offset(mirrorLeft + mirrorW * 0.65f, mirrorTop + mirrorH * 0.65f),
        strokeWidth = 5.dp.toPx(),
      )

      // Chrome Showerhead at top center-right
      val pipeX = w * 0.78f
      drawLine(
        color = Color(0xFF90A4AE),
        start = Offset(w, h * 0.14f),
        end = Offset(pipeX, h * 0.14f),
        strokeWidth = 10.dp.toPx(),
      )
      drawLine(
        color = Color(0xFF78909C),
        start = Offset(pipeX, h * 0.14f),
        end = Offset(pipeX * 0.90f, h * 0.19f),
        strokeWidth = 8.dp.toPx(),
      )
      drawOval(
        color = Color(0xFFCFD8DC),
        topLeft = Offset(pipeX * 0.90f - 24.dp.toPx(), h * 0.18f),
        size = Size(48.dp.toPx(), 16.dp.toPx()),
      )

      // Active Yellow Water Streams pouring from showerhead when rinsing
      if (state.isRinsingYellowWater) {
        val originX = pipeX * 0.90f
        val originY = h * 0.20f
        for (i in -3..3) {
          val streamEndX = w * 0.5f + i * 24.dp.toPx()
          val streamEndY = h * 0.68f
          drawLine(
            brush = Brush.verticalGradient(
              colors = listOf(YellowWaterBright, YellowWaterDeep.copy(alpha = 0.7f)),
              startY = originY,
              endY = streamEndY,
            ),
            start = Offset(originX + i * 5.dp.toPx(), originY),
            end = Offset(streamEndX, streamEndY),
            strokeWidth = 5.dp.toPx(),
          )
        }
      }

      // Bathroom floor
      drawRect(
        color = Color(0xFF80DEEA),
        topLeft = Offset(0f, h * 0.78f),
        size = Size(w, h * 0.22f),
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Bottom,
    ) {
      Spacer(modifier = Modifier.weight(1f))

      // Pearl sitting inside the Bathtub filled with YELLOW WATER!
      Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
          .fillMaxWidth()
          .height(charSize + 56.dp),
      ) {
        // Pearl inside tub (also scrubbable directly when dragging on him!)
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .pointerInput(Unit) {
              detectDragGestures { _, dragAmount ->
                val dist = abs(dragAmount.x) + abs(dragAmount.y)
                if (dist > 1f) onScrubSponge(dist)
              }
            }
        ) {
          PearlCharacterView(
            state = state,
            characterSize = charSize,
            enableTouchInteractions = false,
            onPoke = onPokePearl,
          )
        }

        // Sloshing Yellow Water + White Bathtub Front Foreground
        Canvas(
          modifier = Modifier
            .fillMaxWidth(0.88f)
            .height(126.dp)
            .align(Alignment.BottomCenter)
        ) {
          val w = size.width
          val h = size.height

          // Animated sloshing yellow water behind front rim
          val waterPath = Path().apply {
            moveTo(w * 0.06f, h * 0.20f)
            val segments = 24
            for (i in 0..segments) {
              val px = w * (0.06f + 0.88f * (i / segments.toFloat()))
              val py = h * 0.20f + sin(wavePhase + i * 0.45f) * 6.dp.toPx()
              lineTo(px, py)
            }
            lineTo(w * 0.94f, h * 0.80f)
            lineTo(w * 0.06f, h * 0.80f)
            close()
          }
          drawPath(
            path = waterPath,
            brush = Brush.verticalGradient(
              colors = listOf(YellowWaterBright.copy(alpha = 0.92f), YellowWaterDeep),
              startY = 0f,
              endY = h * 0.8f,
            ),
          )

          // Surface foam & bubbles in the yellow water
          for (i in 0..7) {
            val bx = w * (0.14f + i * 0.10f)
            val by = h * 0.20f + sin(wavePhase + i * 0.9f) * 5.dp.toPx()
            drawCircle(
              color = YellowWaterFoam.copy(alpha = 0.85f),
              radius = (6 + (i % 3) * 3).dp.toPx(),
              center = Offset(bx, by),
            )
          }

          // Floating rubber duck silhouette on yellow water
          val duckX = w * 0.80f
          val duckY = h * 0.14f + sin(wavePhase + 1.2f) * 4.dp.toPx()
          drawOval(
            color = Color(0xFFFFD60A),
            topLeft = Offset(duckX - 14.dp.toPx(), duckY),
            size = Size(28.dp.toPx(), 18.dp.toPx()),
          )
          drawCircle(
            color = Color(0xFFFFD60A),
            radius = 9.dp.toPx(),
            center = Offset(duckX - 6.dp.toPx(), duckY - 3.dp.toPx()),
          )
          drawOval(
            color = Color(0xFFFF6D00),
            topLeft = Offset(duckX - 18.dp.toPx(), duckY - 4.dp.toPx()),
            size = Size(8.dp.toPx(), 5.dp.toPx()),
          )

          // Bathtub body styled from equipped FurnitureItem
          val tubTop = Color(state.bathStyle.primaryColor)
          val tubBottom = Color(state.bathStyle.secondaryColor)
          drawRoundRect(
            brush = Brush.verticalGradient(
              colors = listOf(tubTop, tubBottom),
              startY = h * 0.34f,
              endY = h * 0.96f,
            ),
            topLeft = Offset(w * 0.03f, h * 0.34f),
            size = Size(w * 0.94f, h * 0.62f),
            cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx()),
          )
          // Bathtub top rim
          drawRoundRect(
            color = tubTop,
            topLeft = Offset(0f, h * 0.29f),
            size = Size(w, 16.dp.toPx()),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
          )
          // Gold bathtub faucet knob accent
          drawCircle(
            color = Color(0xFFFFB703),
            radius = 7.dp.toPx(),
            center = Offset(w * 0.5f, h * 0.37f),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(R.string.bath_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = PearlDeepCocoa,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
          .clip(RoundedCornerShape(14.dp))
          .background(Color.White.copy(alpha = 0.85f))
          .padding(horizontal = 12.dp, vertical = 4.dp),
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Washing Controls Row: Draggable/Tap Sponge & Yellow Water Shower Button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Interactive Sponge (tap or drag over Pearl!)
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = Color(0xFFFFE066),
          shadowElevation = 6.dp,
          modifier = Modifier
            .offset {
              if (isDraggingSponge) {
                IntOffset(spongeOffset.x.roundToInt(), spongeOffset.y.roundToInt())
              } else {
                IntOffset.Zero
              }
            }
            .testTag("button_sponge")
            .pointerInput(Unit) {
              detectDragGestures(
                onDragStart = { isDraggingSponge = true },
                onDrag = { change, dragAmount ->
                  change.consume()
                  spongeOffset += dragAmount
                  val dist = abs(dragAmount.x) + abs(dragAmount.y)
                  onScrubSponge(dist)
                },
                onDragEnd = {
                  isDraggingSponge = false
                  spongeOffset = Offset.Zero
                },
                onDragCancel = {
                  isDraggingSponge = false
                  spongeOffset = Offset.Zero
                },
              )
            },
        ) {
          FilledTonalButton(
            onClick = { onScrubSponge(110f) },
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = Color.Transparent,
              contentColor = PearlDeepCocoa,
            ),
            modifier = Modifier.height(52.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.CleaningServices,
              contentDescription = stringResource(R.string.cd_sponge),
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.tool_sponge),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        // Yellow Water Shower Button
        Button(
          onClick = onRinseYellowWater,
          shape = RoundedCornerShape(22.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = YellowWaterDeep,
            contentColor = PearlDeepCocoa,
          ),
          modifier = Modifier
            .height(52.dp)
            .testTag("button_yellow_shower"),
        ) {
          Icon(
            imageVector = Icons.Filled.Shower,
            contentDescription = stringResource(R.string.cd_shower),
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.tool_shower),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
