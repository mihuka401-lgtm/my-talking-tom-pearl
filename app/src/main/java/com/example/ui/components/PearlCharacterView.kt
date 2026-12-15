package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.example.R
import com.example.model.PearlReaction
import com.example.model.PearlState
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.YellowWaterBright
import com.example.ui.theme.YellowWaterFoam
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PearlCharacterView(
  state: PearlState,
  characterSize: Dp = 240.dp,
  enableTouchInteractions: Boolean = true,
  isMouthTargetOpen: Boolean = false,
  onPoke: () -> Unit = {},
  onPet: (Float) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "pearl_idle")
  val breathePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = if (state.isSleeping) 3600 else 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "breathe",
  )

  val particlePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "particles",
  )

  val reactionScaleX by animateFloatAsState(
    targetValue = when {
      state.reaction == PearlReaction.POKED -> 1.13f
      state.reaction == PearlReaction.EATING -> 1.07f
      state.reaction == PearlReaction.COCKTAIL_HYPER_DARK -> 1.06f + sin(breathePhase * 5f) * 0.06f
      state.reaction == PearlReaction.COCKTAIL_GOLDEN ||
        state.reaction == PearlReaction.COCKTAIL_RAINBOW -> 1.08f
      state.reaction == PearlReaction.COCKTAIL_THICK_PASTE -> 0.94f
      state.isRepeating -> 1f + state.talkingAmplitude * 0.08f
      else -> 1f + sin(breathePhase) * 0.015f
    },
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "scaleX",
  )

  val reactionScaleY by animateFloatAsState(
    targetValue = when {
      state.reaction == PearlReaction.POKED -> 0.88f
      state.reaction == PearlReaction.EATING -> 0.94f
      state.reaction == PearlReaction.COCKTAIL_HYPER_DARK -> 0.95f - sin(breathePhase * 5f) * 0.06f
      state.reaction == PearlReaction.COCKTAIL_GOLDEN ||
        state.reaction == PearlReaction.COCKTAIL_RAINBOW -> 1.08f
      state.reaction == PearlReaction.COCKTAIL_THICK_PASTE -> 1.06f
      state.isRepeating -> 1f + state.talkingAmplitude * 0.10f
      else -> 1f - sin(breathePhase) * 0.018f
    },
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "scaleY",
  )

  val reactionTilt by animateFloatAsState(
    targetValue = when (state.reaction) {
      PearlReaction.POKED -> -6f
      PearlReaction.HAPPY_PET -> 4f
      PearlReaction.BATH_SOAP -> sin(breathePhase * 3f) * 3f
      PearlReaction.COCKTAIL_HYPER_DARK -> sin(breathePhase * 6f) * 8f
      PearlReaction.COCKTAIL_RAINBOW -> sin(breathePhase * 4f) * 6f
      PearlReaction.COCKTAIL_THICK_PASTE -> -8f + sin(breathePhase * 5f) * 2.5f
      PearlReaction.COCKTAIL_NUTTY -> sin(breathePhase * 4f) * 4f
      PearlReaction.SLEEPING -> -2f
      else -> sin(breathePhase) * 1.4f
    },
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "tilt",
  )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier,
  ) {
    // Speech Bubble above Pearl
    Box(
      modifier = Modifier.height(56.dp),
      contentAlignment = Alignment.BottomCenter,
    ) {
      androidx.compose.animation.AnimatedVisibility(
        visible = state.speechBubble != null,
        enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut(tween(220)) + scaleOut(),
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color.White,
          shadowElevation = 6.dp,
          border = BorderStroke(2.dp, PearlAmber),
          modifier = Modifier.padding(horizontal = 12.dp),
        ) {
          Text(
            text = state.speechBubble.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = PearlDeepCocoa,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          )
        }
      }
    }

    // Character Avatar + Dynamic Overlays
    Box(
      modifier = Modifier.size(characterSize),
      contentAlignment = Alignment.Center,
    ) {
      // Listening / Talking / Special Cocktail Aura Halo
      if (state.isListening || state.isRepeating) {
        val waveColor = if (state.isListening) Color(0xFFE63946) else PearlAmber
        Canvas(modifier = Modifier.fillMaxSize()) {
          val amp = 0.25f + state.talkingAmplitude * 0.75f
          val baseR = size.minDimension * 0.44f
          drawCircle(
            color = waveColor.copy(alpha = 0.25f * amp),
            radius = baseR + 18.dp.toPx() * amp,
          )
          drawCircle(
            color = waveColor.copy(alpha = 0.16f * amp),
            radius = baseR + 30.dp.toPx() * amp,
          )
        }
      } else if (state.reaction == PearlReaction.COCKTAIL_GOLDEN) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val pulse = 0.85f + 0.15f * sin(breathePhase * 3f)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0xFFFFE566).copy(alpha = 0.55f), Color.Transparent)
            ),
            radius = size.minDimension * 0.54f * pulse,
          )
        }
      } else if (state.reaction == PearlReaction.COCKTAIL_RAINBOW) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val pulse = 0.88f + 0.12f * sin(breathePhase * 4f)
          drawCircle(
            brush = Brush.sweepGradient(
              colors = listOf(
                Color(0xFFFF595E),
                Color(0xFFFFCA3A),
                Color(0xFF8AC926),
                Color(0xFF1982C4),
                Color(0xFF6A4C93),
                Color(0xFFFF595E),
              )
            ),
            radius = size.minDimension * 0.48f * pulse,
            alpha = 0.35f,
          )
        }
      }

      // Main Interactive Photo Card (Tom Pearl)
      val touchModifier = if (enableTouchInteractions) {
        Modifier
          .pointerInput(Unit) {
            detectTapGestures(onTap = { onPoke() })
          }
          .pointerInput(Unit) {
            detectDragGestures { _, dragAmount ->
              val dist = abs(dragAmount.x) + abs(dragAmount.y)
              if (dist > 1f) onPet(dist)
            }
          }
      } else {
        Modifier
      }

      val cardShape = RoundedCornerShape(44.dp)
      val borderBrush = when (state.reaction) {
        PearlReaction.COCKTAIL_GOLDEN -> Brush.linearGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB703)))
        PearlReaction.COCKTAIL_HYPER_DARK -> Brush.linearGradient(listOf(Color(0xFF6B3E26), Color(0xFFFF6D00)))
        PearlReaction.COCKTAIL_RAINBOW -> Brush.linearGradient(listOf(Color(0xFFFF595E), Color(0xFF8AC926), Color(0xFF1982C4)))
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.9f), PearlAmber))
      }

      Box(
        modifier = Modifier
          .size(characterSize * 0.86f)
          .testTag("pearl_character")
          .graphicsLayer {
            scaleX = reactionScaleX
            scaleY = reactionScaleY
            rotationZ = reactionTilt
            translationY = when {
              state.isRepeating -> -state.talkingAmplitude * 14f
              state.reaction == PearlReaction.COCKTAIL_HYPER_DARK -> -abs(sin(breathePhase * 6f)) * 16f
              else -> 0f
            }
          }
          .clip(cardShape)
          .border(width = 4.dp, brush = borderBrush, shape = cardShape)
          .then(touchModifier),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = R.drawable.pearl_character),
          contentDescription = stringResource(R.string.cd_pearl_character),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )

        // Chocolate smudges & dirtiness overlay when eating chocolate or hygiene is low
        val smudgeStrength = maxOf(
          state.chocolateSmudgeLevel,
          ((1f - state.hygiene) - 0.35f).coerceAtLeast(0f) / 0.65f,
        ).coerceIn(0f, 1f)

        if (smudgeStrength > 0.04f) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val alphaMain = (0.28f + smudgeStrength * 0.60f).coerceAtMost(0.88f)
            val chocoDark = Color(0xFF3E1F0D).copy(alpha = alphaMain)
            val chocoMilk = Color(0xFF5D3118).copy(alpha = alphaMain * 0.9f)

            // Smudges right around mouth & chin so eating chocolate looks unmistakably messy
            drawOval(
              color = chocoDark,
              topLeft = Offset(size.width * 0.38f, size.height * 0.33f),
              size = Size(size.width * 0.16f, size.height * 0.075f),
            )
            drawOval(
              color = chocoMilk,
              topLeft = Offset(size.width * 0.50f, size.height * 0.35f),
              size = Size(size.width * 0.14f, size.height * 0.065f),
            )
            drawOval(
              color = chocoDark,
              topLeft = Offset(size.width * 0.43f, size.height * 0.40f),
              size = Size(size.width * 0.12f, size.height * 0.06f),
            )

            // Cheek & chest chocolate smears as smudge builds up
            if (smudgeStrength > 0.25f) {
              drawOval(
                color = chocoMilk,
                topLeft = Offset(size.width * 0.28f, size.height * 0.29f),
                size = Size(size.width * 0.11f, size.height * 0.065f),
              )
              drawOval(
                color = chocoDark,
                topLeft = Offset(size.width * 0.60f, size.height * 0.27f),
                size = Size(size.width * 0.10f, size.height * 0.055f),
              )
            }
            if (smudgeStrength > 0.48f) {
              drawOval(
                color = chocoDark,
                topLeft = Offset(size.width * 0.34f, size.height * 0.58f),
                size = Size(size.width * 0.17f, size.height * 0.085f),
              )
              drawOval(
                color = chocoMilk,
                topLeft = Offset(size.width * 0.54f, size.height * 0.66f),
                size = Size(size.width * 0.15f, size.height * 0.08f),
              )
              // Chocolate crumbs
              drawCircle(color = chocoDark, radius = 3.5.dp.toPx(), center = Offset(size.width * 0.42f, size.height * 0.50f))
              drawCircle(color = chocoDark, radius = 4.dp.toPx(), center = Offset(size.width * 0.58f, size.height * 0.48f))
            }
          }
        }

        // Open mouth / yummy overlay when dragging chocolate near face or eating
        if (isMouthTargetOpen || state.reaction == PearlReaction.EATING) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val mouthCenter = Offset(size.width * 0.49f, size.height * 0.34f)
            val mouthScale = if (isMouthTargetOpen) 1f else 0.7f + 0.3f * abs(sin(breathePhase * 5f))
            drawOval(
              color = Color(0xFF3E1015).copy(alpha = 0.85f),
              topLeft = Offset(mouthCenter.x - 14.dp.toPx() * mouthScale, mouthCenter.y - 9.dp.toPx() * mouthScale),
              size = Size(28.dp.toPx() * mouthScale, 18.dp.toPx() * mouthScale),
            )
          }
        }

        // Warm pink blush when petted or enjoying creamy/nutty cocktail
        if (
          state.reaction == PearlReaction.HAPPY_PET ||
          state.reaction == PearlReaction.COCKTAIL_CREAMY ||
          state.reaction == PearlReaction.COCKTAIL_NUTTY
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
              color = Color(0xFFFF6B8B).copy(alpha = 0.40f),
              topLeft = Offset(size.width * 0.33f, size.height * 0.26f),
              size = Size(size.width * 0.11f, size.height * 0.06f),
            )
            drawOval(
              color = Color(0xFFFF6B8B).copy(alpha = 0.40f),
              topLeft = Offset(size.width * 0.55f, size.height * 0.26f),
              size = Size(size.width * 0.11f, size.height * 0.06f),
            )
          }
        }

        // Equipped Accessory Overlay drawn directly on Pearl!
        if (state.equippedAccessory != com.example.model.PearlAccessory.NONE && !state.isSleeping) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (state.equippedAccessory) {
              com.example.model.PearlAccessory.SUNGLASSES -> {
                // Cool aviator sunglasses over Pearl's eyes
                drawRoundRect(
                  color = Color(0xFF141414),
                  topLeft = Offset(w * 0.36f, h * 0.145f),
                  size = Size(w * 0.125f, h * 0.075f),
                  cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                drawRoundRect(
                  color = Color(0xFF141414),
                  topLeft = Offset(w * 0.515f, h * 0.145f),
                  size = Size(w * 0.125f, h * 0.075f),
                  cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                // Gold bridge & lens glare
                drawLine(
                  color = Color(0xFFFFD166),
                  start = Offset(w * 0.485f, h * 0.165f),
                  end = Offset(w * 0.515f, h * 0.165f),
                  strokeWidth = 3.dp.toPx(),
                )
                drawLine(
                  color = Color.White.copy(alpha = 0.45f),
                  start = Offset(w * 0.38f, h * 0.16f),
                  end = Offset(w * 0.44f, h * 0.205f),
                  strokeWidth = 2.5.dp.toPx(),
                )
                drawLine(
                  color = Color.White.copy(alpha = 0.45f),
                  start = Offset(w * 0.535f, h * 0.16f),
                  end = Offset(w * 0.595f, h * 0.205f),
                  strokeWidth = 2.5.dp.toPx(),
                )
              }

              com.example.model.PearlAccessory.MUSTACHE -> {
                // Classy curled gentleman mustache
                val mustPath = androidx.compose.ui.graphics.Path().apply {
                  moveTo(w * 0.50f, h * 0.295f)
                  cubicTo(w * 0.44f, h * 0.265f, w * 0.38f, h * 0.325f, w * 0.35f, h * 0.295f)
                  cubicTo(w * 0.38f, h * 0.355f, w * 0.46f, h * 0.335f, w * 0.50f, h * 0.315f)
                  cubicTo(w * 0.54f, h * 0.335f, w * 0.62f, h * 0.355f, w * 0.65f, h * 0.295f)
                  cubicTo(w * 0.62f, h * 0.325f, w * 0.56f, h * 0.265f, w * 0.50f, h * 0.295f)
                  close()
                }
                drawPath(path = mustPath, color = Color(0xFF2B1B12))
              }

              com.example.model.PearlAccessory.HEADPHONES -> {
                // Neon gamer headphones over ears & head arch
                drawArc(
                  color = Color(0xFF263238),
                  startAngle = 190f,
                  sweepAngle = 160f,
                  useCenter = false,
                  topLeft = Offset(w * 0.32f, h * 0.015f),
                  size = Size(w * 0.36f, h * 0.26f),
                  style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7.dp.toPx()),
                )
                drawRoundRect(
                  color = Color(0xFF00E5FF),
                  topLeft = Offset(w * 0.31f, h * 0.14f),
                  size = Size(w * 0.065f, h * 0.13f),
                  cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                )
                drawRoundRect(
                  color = Color(0xFF00E5FF),
                  topLeft = Offset(w * 0.625f, h * 0.14f),
                  size = Size(w * 0.065f, h * 0.13f),
                  cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                )
              }

              com.example.model.PearlAccessory.CROWN -> {
                val crownPath = androidx.compose.ui.graphics.Path().apply {
                  moveTo(w * 0.38f, h * 0.095f)
                  lineTo(w * 0.36f, h * 0.02f)
                  lineTo(w * 0.44f, h * 0.06f)
                  lineTo(w * 0.50f, h * 0.008f)
                  lineTo(w * 0.56f, h * 0.06f)
                  lineTo(w * 0.64f, h * 0.02f)
                  lineTo(w * 0.62f, h * 0.095f)
                  close()
                }
                drawPath(path = crownPath, color = Color(0xFFFFCA28))
                drawCircle(color = Color(0xFFE63946), radius = 3.5.dp.toPx(), center = Offset(w * 0.50f, h * 0.065f))
                drawCircle(color = Color(0xFF2EC4B6), radius = 2.8.dp.toPx(), center = Offset(w * 0.41f, h * 0.072f))
                drawCircle(color = Color(0xFF2EC4B6), radius = 2.8.dp.toPx(), center = Offset(w * 0.59f, h * 0.072f))
              }

              com.example.model.PearlAccessory.PARTY_HAT -> {
                val hatPath = androidx.compose.ui.graphics.Path().apply {
                  moveTo(w * 0.40f, h * 0.09f)
                  lineTo(w * 0.52f, h * 0.002f)
                  lineTo(w * 0.61f, h * 0.095f)
                  close()
                }
                drawPath(path = hatPath, color = Color(0xFFFF4081))
                drawCircle(color = Color(0xFFFFEA00), radius = 5.dp.toPx(), center = Offset(w * 0.52f, h * 0.008f))
              }

              com.example.model.PearlAccessory.HALO -> {
                drawOval(
                  color = Color(0xFFFFF59D).copy(alpha = 0.55f),
                  topLeft = Offset(w * 0.35f, h * 0.008f),
                  size = Size(w * 0.30f, h * 0.065f),
                  style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7.dp.toPx()),
                )
                drawOval(
                  color = Color(0xFFFFD54F),
                  topLeft = Offset(w * 0.36f, h * 0.012f),
                  size = Size(w * 0.28f, h * 0.055f),
                  style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5.dp.toPx()),
                )
              }

              com.example.model.PearlAccessory.PIRATE_PATCH -> {
                drawLine(
                  color = Color(0xFF1A1A1A),
                  start = Offset(w * 0.30f, h * 0.14f),
                  end = Offset(w * 0.70f, h * 0.21f),
                  strokeWidth = 3.5.dp.toPx(),
                )
                drawOval(
                  color = Color(0xFF141414),
                  topLeft = Offset(w * 0.515f, h * 0.145f),
                  size = Size(w * 0.12f, h * 0.085f),
                )
              }

              com.example.model.PearlAccessory.COWBOY_HAT -> {
                val crownPath = androidx.compose.ui.graphics.Path().apply {
                  moveTo(w * 0.36f, h * 0.085f)
                  lineTo(w * 0.41f, h * 0.01f)
                  lineTo(w * 0.50f, h * 0.03f)
                  lineTo(w * 0.59f, h * 0.01f)
                  lineTo(w * 0.64f, h * 0.085f)
                  close()
                }
                drawPath(path = crownPath, color = Color(0xFF6D4C41))
                drawOval(
                  color = Color(0xFF8D6E63),
                  topLeft = Offset(w * 0.27f, h * 0.068f),
                  size = Size(w * 0.46f, h * 0.048f),
                )
                drawLine(
                  color = PearlAmber,
                  start = Offset(w * 0.36f, h * 0.075f),
                  end = Offset(w * 0.64f, h * 0.075f),
                  strokeWidth = 3.dp.toPx(),
                )
              }

              com.example.model.PearlAccessory.NONE -> Unit
            }
          }
        }

        // Creamy White Milk Mustache when drinking Pearl's Milk or Milk Cocktails!
        if (
          state.reaction == PearlReaction.DRINKING_MILK ||
          state.reaction == PearlReaction.COCKTAIL_MILK_CHOCO ||
          state.reaction == PearlReaction.COCKTAIL_LATTE
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
              color = Color.White.copy(alpha = 0.92f),
              topLeft = Offset(size.width * 0.41f, size.height * 0.295f),
              size = Size(size.width * 0.18f, size.height * 0.042f),
            )
          }
        }

        // Sleeping Eye Mask Overlay when asleep
        if (state.isSleeping) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val maskColor = Color(0xFF283593).copy(alpha = 0.88f)
            val strapY = size.height * 0.20f
            drawLine(
              color = Color(0xFF1A237E),
              start = Offset(0f, strapY),
              end = Offset(size.width, strapY),
              strokeWidth = 6.dp.toPx(),
            )
            drawRoundRect(
              color = maskColor,
              topLeft = Offset(size.width * 0.34f, size.height * 0.15f),
              size = Size(size.width * 0.32f, size.height * 0.11f),
              cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            )
            drawArc(
              color = Color(0xFFFFE082),
              startAngle = 15f,
              sweepAngle = 150f,
              useCenter = false,
              topLeft = Offset(size.width * 0.38f, size.height * 0.18f),
              size = Size(size.width * 0.09f, size.height * 0.04f),
              style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx()),
            )
            drawArc(
              color = Color(0xFFFFE082),
              startAngle = 15f,
              sweepAngle = 150f,
              useCenter = false,
              topLeft = Offset(size.width * 0.52f, size.height * 0.18f),
              size = Size(size.width * 0.09f, size.height * 0.04f),
              style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx()),
            )
          }
        }

        // Soapy Foam Bubbles Overlay in Bathroom
        if (state.soapFoamLevel > 0.02f) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val bubbleCount = (state.soapFoamLevel * 22).toInt().coerceAtLeast(2)
            for (i in 0 until bubbleCount) {
              val fx = ((i * 37 % 80) + 10) / 100f
              val fy = ((i * 53 % 78) + 12) / 100f
              val radius = (10f + (i % 4) * 6f).dp.toPx() * (0.6f + 0.4f * state.soapFoamLevel)
              val center = Offset(size.width * fx, size.height * fy)
              drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = radius,
                center = center,
              )
              drawCircle(
                color = Color(0xFFB8F2FF).copy(alpha = 0.55f),
                radius = radius * 0.35f,
                center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
              )
            }
          }
        }

        // Yellow Water Splash Droplets when rinsing
        if (state.isRinsingYellowWater) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until 14) {
              val x = size.width * ((i * 23 % 90 + 5) / 100f)
              val y = size.height * (((particlePhase + i * 0.13f) % 1f))
              drawOval(
                color = YellowWaterBright.copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(9.dp.toPx(), 16.dp.toPx()),
              )
              drawOval(
                color = YellowWaterFoam.copy(alpha = 0.8f),
                topLeft = Offset(x + 2.dp.toPx(), y + 2.dp.toPx()),
                size = Size(3.dp.toPx(), 5.dp.toPx()),
              )
            }
          }
        }
      }

      // Floating Reaction Particles
      val floatY = (-particlePhase * 58f).roundToInt()
      when (state.reaction) {
        PearlReaction.HAPPY_PET, PearlReaction.COCKTAIL_CREAMY -> {
          Text(
            text = "❤️",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-16, floatY) },
          )
          Text(
            text = "💛",
            fontSize = 20.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(18, (floatY * 0.8f).roundToInt()) },
          )
        }
        PearlReaction.COCKTAIL_GOLDEN -> {
          Text(
            text = "✨",
            fontSize = 26.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-10, floatY) },
          )
          Text(
            text = "👑",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopCenter).offset { IntOffset(0, (floatY * 0.7f).roundToInt()) },
          )
          Text(
            text = "🌟",
            fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(12, floatY) },
          )
        }
        PearlReaction.COCKTAIL_HYPER_DARK -> {
          Text(
            text = "⚡",
            fontSize = 26.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-12, floatY) },
          )
          Text(
            text = "🔥",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(14, (floatY * 0.85f).roundToInt()) },
          )
        }
        PearlReaction.COCKTAIL_NUTTY -> {
          Text(
            text = "🥜",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-14, floatY) },
          )
          Text(
            text = "😋",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(14, (floatY * 0.8f).roundToInt()) },
          )
        }
        PearlReaction.COCKTAIL_RAINBOW -> {
          Text(
            text = "🌈",
            fontSize = 26.sp,
            modifier = Modifier.align(Alignment.TopCenter).offset { IntOffset(0, floatY) },
          )
          Text(
            text = "🎉",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-10, (floatY * 0.8f).roundToInt()) },
          )
          Text(
            text = "🎊",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(10, (floatY * 0.8f).roundToInt()) },
          )
        }
        PearlReaction.COCKTAIL_THICK_PASTE -> {
          Text(
            text = "😵",
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-14, floatY) },
          )
          Text(
            text = "💦",
            fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(14, (floatY * 0.7f).roundToInt()) },
          )
        }
        PearlReaction.COCKTAIL_PURE_YELLOW -> {
          Text(
            text = "💧",
            fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-14, floatY) },
          )
          Text(
            text = "💛",
            fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(14, (floatY * 0.8f).roundToInt()) },
          )
        }
        PearlReaction.DRINKING_MILK, PearlReaction.COCKTAIL_MILK_CHOCO -> {
          Text(
            text = "🥛",
            fontSize = 26.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-14, floatY) },
          )
          Text(
            text = "🤍",
            fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(14, (floatY * 0.8f).roundToInt()) },
          )
        }
        PearlReaction.COCKTAIL_LATTE -> {
          Text(
            text = "☕",
            fontSize = 26.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset { IntOffset(-14, floatY) },
          )
          Text(
            text = "✨",
            fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopStart).offset { IntOffset(14, (floatY * 0.8f).roundToInt()) },
          )
        }
        else -> Unit
      }

      // Floating Zzz when Sleeping
      if (state.isSleeping) {
        for (i in 0..2) {
          val p = (particlePhase + i * 0.33f) % 1f
          val xOff = (cos(p * PI * 2) * 14f + i * 16f).roundToInt()
          val yOff = (-p * 70f).roundToInt()
          Text(
            text = "Z",
            fontSize = (20 + i * 4).sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFF59D).copy(alpha = (1f - p).coerceIn(0f, 1f)),
            modifier = Modifier
              .align(Alignment.TopEnd)
              .offset { IntOffset(xOff - 10, yOff + 10) }
              .scale(0.8f + p * 0.4f),
          )
        }
      }
    }
  }
}
