package com.example.ui.rooms

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.PearlState
import com.example.ui.components.PearlCharacterView
import com.example.ui.theme.DaySkyBottom
import com.example.ui.theme.DaySkyTop
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.MeterRed
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.PearlOrange

@Composable
fun LivingRoomScene(
  state: PearlState,
  onMicPermissionResult: (Boolean) -> Unit,
  onStartVoiceListening: () -> Unit,
  onStopVoiceAndRepeat: () -> Unit,
  onSpeakJoke: () -> Unit,
  onOpenMiniGame: () -> Unit,
  onPokePearl: () -> Unit,
  onPetPearl: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    onMicPermissionResult(granted)
    if (granted) {
      onStartVoiceListening()
    }
  }

  LaunchedEffect(Unit) {
    val granted = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO,
    ) == PackageManager.PERMISSION_GRANTED
    onMicPermissionResult(granted)
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompactHeight = maxHeight < 640.dp
    val charSize = if (isCompactHeight) 200.dp else 252.dp

    // Cozy Living Room Backdrop
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val wallBase = Color(state.wallStyle.primaryColor)
      val rugAccent = Color(state.wallStyle.secondaryColor)
      // Wall gradient from equipped wall style
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(wallBase, wallBase.copy(alpha = 0.85f)),
          startY = 0f,
          endY = h * 0.72f,
        )
      )

      // Subtle vertical wallpaper stripes
      val stripeWidth = 42.dp.toPx()
      var x = 0f
      while (x < w) {
        drawRect(
          color = Color.White.copy(alpha = 0.14f),
          topLeft = Offset(x, 0f),
          size = Size(stripeWidth * 0.45f, h * 0.72f),
        )
        x += stripeWidth
      }

      // Window with sunny sky
      val winW = w * 0.34f
      val winH = h * 0.20f
      val winLeft = w * 0.08f
      val winTop = h * 0.16f
      drawRoundRect(
        brush = Brush.verticalGradient(listOf(DaySkyTop, DaySkyBottom)),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
      )
      // Window frame & mullions
      drawRoundRect(
        color = Color(0xFF8D5B32),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.dp.toPx()),
      )
      drawLine(
        color = Color(0xFF8D5B32),
        start = Offset(winLeft + winW / 2f, winTop),
        end = Offset(winLeft + winW / 2f, winTop + winH),
        strokeWidth = 4.dp.toPx(),
      )
      drawLine(
        color = Color(0xFF8D5B32),
        start = Offset(winLeft, winTop + winH / 2f),
        end = Offset(winLeft + winW, winTop + winH / 2f),
        strokeWidth = 4.dp.toPx(),
      )

      // Framed wall art on right
      val artLeft = w * 0.68f
      val artTop = h * 0.19f
      drawRoundRect(
        color = Color(0xFF8D5B32),
        topLeft = Offset(artLeft, artTop),
        size = Size(w * 0.20f, h * 0.12f),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
      )
      drawRoundRect(
        color = Color(0xFFFFF8EC),
        topLeft = Offset(artLeft + 5.dp.toPx(), artTop + 5.dp.toPx()),
        size = Size(w * 0.20f - 10.dp.toPx(), h * 0.12f - 10.dp.toPx()),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
      )
      drawCircle(
        color = PearlAmber,
        radius = 12.dp.toPx(),
        center = Offset(artLeft + w * 0.10f, artTop + h * 0.06f),
      )

      // Sofa styled from equipped FurnitureItem
      val sofaPrimary = Color(state.sofaStyle.primaryColor)
      val sofaAccent = Color(state.sofaStyle.secondaryColor)
      drawRoundRect(
        color = sofaPrimary,
        topLeft = Offset(w * 0.10f, h * 0.54f),
        size = Size(w * 0.80f, h * 0.20f),
        cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
      )
      drawRoundRect(
        color = sofaAccent,
        topLeft = Offset(w * 0.06f, h * 0.60f),
        size = Size(w * 0.11f, h * 0.15f),
        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
      )
      drawRoundRect(
        color = sofaAccent,
        topLeft = Offset(w * 0.83f, h * 0.60f),
        size = Size(w * 0.11f, h * 0.15f),
        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
      )

      // Wooden floor
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFD49B63), Color(0xFFB37840)),
          startY = h * 0.72f,
          endY = h,
        ),
        topLeft = Offset(0f, h * 0.72f),
        size = Size(w, h * 0.28f),
      )

      // Cozy round rug under Pearl
      drawOval(
        color = rugAccent.copy(alpha = 0.85f),
        topLeft = Offset(w * 0.14f, h * 0.70f),
        size = Size(w * 0.72f, h * 0.12f),
      )
      drawOval(
        color = Color(0xFFFFF8EC).copy(alpha = 0.55f),
        topLeft = Offset(w * 0.20f, h * 0.715f),
        size = Size(w * 0.60f, h * 0.09f),
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Bottom,
    ) {
      Spacer(modifier = Modifier.weight(1f))

      // Mood Pill above Pearl
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.86f),
        shadowElevation = 2.dp,
      ) {
        Text(
          text = state.moodLabel,
          style = MaterialTheme.typography.labelSmall,
          color = PearlDeepCocoa,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
      }

      PearlCharacterView(
        state = state,
        characterSize = charSize,
        onPoke = onPokePearl,
        onPet = onPetPearl,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(R.string.living_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = PearlDeepCocoa.copy(alpha = 0.82f),
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Action Buttons Row: Hold-to-Talk Mic, Joke, Mini-game
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Joke (TTS) button
        FilledTonalButton(
          onClick = onSpeakJoke,
          shape = RoundedCornerShape(22.dp),
          colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = Color.White.copy(alpha = 0.92f),
            contentColor = PearlDeepCocoa,
          ),
          modifier = Modifier
            .height(52.dp)
            .testTag("button_joke"),
        ) {
          Icon(
            imageVector = Icons.Filled.RecordVoiceOver,
            contentDescription = stringResource(R.string.action_joke),
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_joke),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        // Big Hold-to-Talk Mic Button
        val micScale by animateFloatAsState(
          targetValue = if (state.isListening) 1.15f else 1f,
          animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
          label = "mic_scale",
        )
        val micColor by animateColorAsState(
          targetValue = when {
            state.isListening -> MeterRed
            state.isRepeating -> MeterGreen
            else -> PearlOrange
          },
          label = "mic_color",
        )

        Surface(
          shape = CircleShape,
          color = micColor,
          shadowElevation = 8.dp,
          modifier = Modifier
            .size(68.dp)
            .scale(micScale)
            .testTag("button_talk_mic")
            .pointerInput(state.hasMicPermission) {
              detectTapGestures(
                onPress = {
                  if (!state.hasMicPermission) {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    return@detectTapGestures
                  }
                  onStartVoiceListening()
                  tryAwaitRelease()
                  onStopVoiceAndRepeat()
                },
              )
            },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (state.isListening || state.isRepeating) Icons.Filled.GraphicEq else Icons.Filled.Mic,
              contentDescription = stringResource(R.string.cd_mic),
              tint = Color.White,
              modifier = Modifier.size(32.dp),
            )
          }
        }

        // Mini-game Button
        Button(
          onClick = onOpenMiniGame,
          shape = RoundedCornerShape(22.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = PearlAmber,
            contentColor = PearlDeepCocoa,
          ),
          modifier = Modifier
            .height(52.dp)
            .testTag("button_minigame"),
        ) {
          Icon(
            imageVector = Icons.Filled.SportsEsports,
            contentDescription = stringResource(R.string.action_minigame),
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_minigame),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      // Status caption under Mic button
      Text(
        text = when {
          state.isListening -> stringResource(R.string.action_talk_listening)
          state.isRepeating -> stringResource(R.string.action_talk_repeating)
          else -> stringResource(R.string.action_talk_hold)
        },
        style = MaterialTheme.typography.labelSmall,
        color = PearlDeepCocoa.copy(alpha = 0.78f),
        modifier = Modifier.padding(bottom = 8.dp),
      )
    }
  }
}
