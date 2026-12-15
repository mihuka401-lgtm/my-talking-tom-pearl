package com.example.ui.rooms

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PearlState
import com.example.ui.components.PearlCharacterView
import com.example.ui.theme.DaySkyBottom
import com.example.ui.theme.DaySkyTop
import com.example.ui.theme.NightSkyBottom
import com.example.ui.theme.NightSkyTop
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa

@Composable
fun BedroomScene(
  state: PearlState,
  onToggleLamp: () -> Unit,
  onPokePearl: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val wallTop by animateColorAsState(
    targetValue = if (state.isSleeping) Color(0xFF151C3D) else Color(0xFFF3E5F5),
    animationSpec = tween(550),
    label = "wall_top",
  )
  val wallBottom by animateColorAsState(
    targetValue = if (state.isSleeping) Color(0xFF202A5C) else Color(0xFFE1BEE7),
    animationSpec = tween(550),
    label = "wall_bottom",
  )
  val skyTop by animateColorAsState(
    targetValue = if (state.isSleeping) NightSkyTop else DaySkyTop,
    animationSpec = tween(550),
    label = "sky_top",
  )
  val skyBottom by animateColorAsState(
    targetValue = if (state.isSleeping) NightSkyBottom else DaySkyBottom,
    animationSpec = tween(550),
    label = "sky_bottom",
  )
  val darknessOverlay by animateFloatAsState(
    targetValue = if (state.isSleeping) 0.42f else 0f,
    animationSpec = tween(550),
    label = "darkness",
  )

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompactHeight = maxHeight < 640.dp
    val charSize = if (isCompactHeight) 185.dp else 225.dp

    // Bedroom Wall + Starry/Sunny Window + Wooden Floor
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(wallTop, wallBottom),
          startY = 0f,
          endY = h * 0.72f,
        )
      )

      // Bedroom Window
      val winW = w * 0.36f
      val winH = h * 0.19f
      val winLeft = w * 0.10f
      val winTop = h * 0.17f
      drawRoundRect(
        brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
      )

      if (state.isSleeping) {
        // Twinkling stars + Crescent moon
        drawCircle(
          color = Color(0xFFFFF59D),
          radius = 14.dp.toPx(),
          center = Offset(winLeft + winW * 0.72f, winTop + winH * 0.32f),
        )
        drawCircle(
          color = skyTop,
          radius = 11.dp.toPx(),
          center = Offset(winLeft + winW * 0.76f, winTop + winH * 0.28f),
        )
        val starCoords = listOf(0.22f to 0.28f, 0.42f to 0.44f, 0.28f to 0.68f, 0.62f to 0.72f)
        starCoords.forEach { (sx, sy) ->
          drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = 2.5.dp.toPx(),
            center = Offset(winLeft + winW * sx, winTop + winH * sy),
          )
        }
      } else {
        // Warm sun in window
        drawCircle(
          color = Color(0xFFFFD54F),
          radius = 16.dp.toPx(),
          center = Offset(winLeft + winW * 0.72f, winTop + winH * 0.30f),
        )
      }

      drawRoundRect(
        color = if (state.isSleeping) Color(0xFF3949AB) else Color(0xFF795548),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5.dp.toPx()),
      )

      // Floor
      drawRect(
        color = if (state.isSleeping) Color(0xFF231E3D) else Color(0xFF8D6E63),
        topLeft = Offset(0f, h * 0.72f),
        size = Size(w, h * 0.28f),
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

      // Bed + Pearl + Clickable Bedside Lamp
      Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
          .fillMaxWidth()
          .height(charSize + 68.dp),
      ) {
        // Bed Headboard behind Pearl
        Canvas(
          modifier = Modifier
            .fillMaxWidth(0.84f)
            .height(charSize + 36.dp)
            .align(Alignment.BottomCenter)
        ) {
          val w = size.width
          val h = size.height
          // Wooden headboard
          drawRoundRect(
            color = if (state.isSleeping) Color(0xFF3E2B57) else Color(0xFF6D4C41),
            topLeft = Offset(w * 0.06f, h * 0.16f),
            size = Size(w * 0.88f, h * 0.54f),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
          )
          // Soft fluffy pillow
          drawRoundRect(
            color = if (state.isSleeping) Color(0xFFC5CAE9) else Color(0xFFFFFDE7),
            topLeft = Offset(w * 0.18f, h * 0.24f),
            size = Size(w * 0.64f, h * 0.24f),
            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
          )
        }

        // Pearl tucked into bed
        Box(modifier = Modifier.align(Alignment.TopCenter)) {
          PearlCharacterView(
            state = state,
            characterSize = charSize,
            onPoke = onPokePearl,
          )
        }

        // Cozy Quilt Blanket covering lower half + Bed Frame
        Canvas(
          modifier = Modifier
            .fillMaxWidth(0.88f)
            .height(106.dp)
            .align(Alignment.BottomCenter)
        ) {
          val w = size.width
          val h = size.height
          // Blanket styled from equipped FurnitureItem
          val quiltTop = Color(state.bedStyle.primaryColor)
          val quiltBottom = Color(state.bedStyle.secondaryColor)
          drawRoundRect(
            brush = Brush.verticalGradient(
              colors = if (state.isSleeping) {
                listOf(quiltTop.copy(alpha = 0.72f), Color(0xFF1A237E))
              } else {
                listOf(quiltTop, quiltBottom)
              }
            ),
            topLeft = Offset(w * 0.04f, h * 0.05f),
            size = Size(w * 0.92f, h * 0.78f),
            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
          )
          // Blanket folded white top trim
          drawRoundRect(
            color = if (state.isSleeping) Color(0xFFC5CAE9) else Color.White.copy(alpha = 0.9f),
            topLeft = Offset(w * 0.04f, h * 0.03f),
            size = Size(w * 0.92f, 16.dp.toPx()),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
          )
          // Bed wooden base
          drawRoundRect(
            color = if (state.isSleeping) Color(0xFF2E1E44) else Color(0xFF5D4037),
            topLeft = Offset(0f, h * 0.76f),
            size = Size(w, h * 0.22f),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
          )
        }

        // Tappable Bedside Lamp on the right side
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 6.dp, bottom = 30.dp)
            .size(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggleLamp)
            .testTag("bedside_lamp"),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Warm glow halo when lamp is ON
            if (!state.isSleeping) {
              drawCircle(
                color = PearlAmber.copy(alpha = 0.40f),
                radius = w * 0.48f,
                center = Offset(w * 0.5f, h * 0.36f),
              )
            }
            // Lamp stand
            drawRect(
              color = Color(0xFF795548),
              topLeft = Offset(w * 0.45f, h * 0.45f),
              size = Size(w * 0.10f, h * 0.40f),
            )
            drawRoundRect(
              color = Color(0xFF5D4037),
              topLeft = Offset(w * 0.28f, h * 0.82f),
              size = Size(w * 0.44f, h * 0.12f),
              cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            // Lampshade
            val shadeColor = if (state.isSleeping) Color(0xFF5C6BC0) else Color(0xFFFFD54F)
            val shadePath = androidx.compose.ui.graphics.Path().apply {
              moveTo(w * 0.25f, h * 0.16f)
              lineTo(w * 0.75f, h * 0.16f)
              lineTo(w * 0.86f, h * 0.50f)
              lineTo(w * 0.14f, h * 0.50f)
              close()
            }
            drawPath(path = shadePath, color = shadeColor)
          }
        }
      }

      // Soft night dimming scrim over the scene (leaving Pearl's Zzz & lamp controls clear)
      if (darknessOverlay > 0.01f) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(Color.Black.copy(alpha = darknessOverlay))
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(
          if (state.isSleeping) R.string.bedroom_hint_sleep else R.string.bedroom_hint_awake
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = if (state.isSleeping) Color(0xFFE8EAF6) else PearlDeepCocoa,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
          .clip(RoundedCornerShape(14.dp))
          .background(
            if (state.isSleeping) Color(0xFF1A237E).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.85f)
          )
          .padding(horizontal = 12.dp, vertical = 4.dp),
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Primary Lamp Toggle Button
      Row(
        modifier = Modifier.padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.Center,
      ) {
        Button(
          onClick = onToggleLamp,
          shape = RoundedCornerShape(24.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (state.isSleeping) PearlAmber else Color(0xFF3949AB),
            contentColor = if (state.isSleeping) PearlDeepCocoa else Color.White,
          ),
          modifier = Modifier
            .height(54.dp)
            .testTag("button_lamp_toggle"),
        ) {
          Icon(
            imageVector = if (state.isSleeping) Icons.Filled.WbSunny else Icons.Filled.Bedtime,
            contentDescription = stringResource(R.string.cd_lamp),
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(
              if (state.isSleeping) R.string.lamp_turn_on else R.string.lamp_turn_off
            ),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
