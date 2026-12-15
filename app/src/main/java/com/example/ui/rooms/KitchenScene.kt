package com.example.ui.rooms

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Blender
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChocolateTreat
import com.example.model.CocktailRecipeInfo
import com.example.model.MixedCocktail
import com.example.model.PearlState
import com.example.ui.components.ChocolatePoopArtwork
import com.example.ui.components.MilkBottleArtwork
import com.example.ui.components.PearlCharacterView
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.PearlOrange
import com.example.ui.theme.YellowWaterBright
import com.example.ui.theme.YellowWaterDeep
import com.example.ui.theme.YellowWaterFoam
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

private enum class KitchenMode {
  PLATE,
  MIXER,
}

@Composable
fun KitchenScene(
  state: PearlState,
  onFeedChocolate: (ChocolateTreat) -> Boolean,
  onDrinkPearlMilk: () -> Unit,
  onAddChocolateToMixer: (ChocolateTreat) -> Boolean,
  onToggleYellowWaterInMixer: () -> Unit,
  onToggleMilkInMixer: () -> Unit,
  onBlendCocktail: () -> Unit,
  onFeedReadyCocktail: () -> Unit,
  onClearMixer: () -> Unit,
  onOpenRecipeBook: () -> Unit,
  onPokePearl: () -> Unit,
  onPetPearl: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  var mode by remember { mutableStateOf(KitchenMode.PLATE) }

  var mouthTargetCenter by remember { mutableStateOf(Offset.Zero) }
  var draggedTreat by remember { mutableStateOf<ChocolateTreat?>(null) }
  var dragPositionInRoot by remember { mutableStateOf(Offset.Zero) }
  var isNearMouth by remember { mutableStateOf(false) }

  var flyingTreat by remember { mutableStateOf<ChocolateTreat?>(null) }
  val flyProgress = remember { Animatable(0f) }
  var flyStartPos by remember { mutableStateOf(Offset.Zero) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isCompactHeight = maxHeight < 640.dp
    val charSize = when {
      mode == KitchenMode.MIXER && isCompactHeight -> 152.dp
      mode == KitchenMode.MIXER -> 178.dp
      isCompactHeight -> 182.dp
      else -> 220.dp
    }

    // Kitchen Tiled Backdrop + Wooden Table
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFFFF8EC), Color(0xFFFFEACC)),
          startY = 0f,
          endY = h * 0.72f,
        )
      )

      val tileSize = 36.dp.toPx()
      val rows = ((h * 0.56f) / tileSize).toInt() + 1
      val cols = (w / tileSize).toInt() + 1
      for (r in 0 until rows) {
        for (c in 0 until cols) {
          if ((r + c) % 2 == 0) {
            drawRect(
              color = Color(0xFFFFD8A8).copy(alpha = 0.25f),
              topLeft = Offset(c * tileSize, r * tileSize),
              size = Size(tileSize, tileSize),
            )
          }
        }
      }

      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFC68642), Color(0xFF9C6228)),
          startY = h * 0.65f,
          endY = h,
        ),
        topLeft = Offset(0f, h * 0.65f),
        size = Size(w, h * 0.35f),
      )
      drawRect(
        color = Color(0xFFE0A96D),
        topLeft = Offset(0f, h * 0.64f),
        size = Size(w, 12.dp.toPx()),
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

      // Kitchen Mode Switcher + Recipe Book Shortcut
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = Color.White.copy(alpha = 0.90f),
          shadowElevation = 4.dp,
        ) {
          Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            KitchenModeChip(
              label = stringResource(R.string.kitchen_mode_plate),
              selected = mode == KitchenMode.PLATE,
              testTag = "kitchen_mode_plate",
              onClick = { mode = KitchenMode.PLATE },
            )
            KitchenModeChip(
              label = stringResource(R.string.kitchen_mode_mixer),
              selected = mode == KitchenMode.MIXER,
              testTag = "kitchen_mode_mixer",
              onClick = { mode = KitchenMode.MIXER },
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color.White.copy(alpha = 0.92f),
          shadowElevation = 4.dp,
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenRecipeBook)
            .testTag("button_recipe_book"),
        ) {
          Text(
            text = "📖 ${state.discoveredRecipes.size}/${CocktailRecipeInfo.entries.size}",
            style = MaterialTheme.typography.labelLarge,
            color = PearlDeepCocoa,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }
      }

      if (mode == KitchenMode.PLATE) {
        // Direct Feeding Mode: Pearl + Молочко Перла bottle beside him!
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.BottomCenter,
        ) {
          Box(
            modifier = Modifier.onGloballyPositioned { coords ->
              val bounds = coords.boundsInRoot()
              mouthTargetCenter = Offset(
                x = bounds.left + bounds.width * 0.5f,
                y = bounds.top + bounds.height * 0.48f,
              )
            }
          ) {
            PearlCharacterView(
              state = state,
              characterSize = charSize,
              isMouthTargetOpen = isNearMouth || flyingTreat != null,
              onPoke = onPokePearl,
              onPet = onPetPearl,
            )
          }

          // Clickable "Молочко Тома Перла" Bottle on the table!
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.92f),
            shadowElevation = 6.dp,
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(end = 6.dp, bottom = 10.dp)
              .clip(RoundedCornerShape(20.dp))
              .clickable(onClick = onDrinkPearlMilk)
              .minimumInteractiveComponentSize()
              .testTag("button_pearl_milk"),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
              MilkBottleArtwork(modifier = Modifier.size(48.dp))
              Text(
                text = stringResource(R.string.pearl_milk_label),
                style = MaterialTheme.typography.labelSmall,
                color = PearlDeepCocoa,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = stringResource(R.string.kitchen_hint),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PearlDeepCocoa.copy(alpha = 0.72f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        ChocolateTrayRow(
          isMixerMode = false,
          onTapTreat = { treat, slotCenter ->
            if (flyingTreat == null) {
              flyingTreat = treat
              flyStartPos = slotCenter
              scope.launch {
                flyProgress.snapTo(0f)
                flyProgress.animateTo(
                  targetValue = 1f,
                  animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                )
                onFeedChocolate(treat)
                flyingTreat = null
              }
            }
          },
          onDragStart = { treat, startRootPos ->
            draggedTreat = treat
            dragPositionInRoot = startRootPos
          },
          onDragMove = { delta ->
            dragPositionInRoot += delta
            val dist = hypot(
              (dragPositionInRoot.x - mouthTargetCenter.x).toDouble(),
              (dragPositionInRoot.y - mouthTargetCenter.y).toDouble(),
            )
            isNearMouth = dist < 190.0
          },
          onDragEnd = {
            if (isNearMouth) {
              draggedTreat?.let { onFeedChocolate(it) }
            }
            draggedTreat = null
            isNearMouth = false
          },
        )
      } else {
        // Cocktail Blender Mode (Mix Yellow Water + Pearl's Milk + Different Chocolates!)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.Bottom,
        ) {
          PearlCharacterView(
            state = state,
            characterSize = charSize,
            isMouthTargetOpen = state.readyCocktail != null,
            onPoke = onPokePearl,
            onPet = onPetPearl,
          )

          BlenderStationView(
            chocolates = state.blenderChocolates,
            hasYellowWater = state.blenderHasYellowWater,
            hasMilk = state.blenderHasMilk,
            isBlending = state.isBlending,
            readyCocktail = state.readyCocktail,
            onFeedCocktail = onFeedReadyCocktail,
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Mixer Action Controls Row: Yellow Water + Pearl's Milk + Blend + Clear
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (state.readyCocktail == null) {
            FilledTonalButton(
              onClick = onToggleYellowWaterInMixer,
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = if (state.blenderHasYellowWater) YellowWaterBright else Color.White.copy(alpha = 0.92f),
                contentColor = PearlDeepCocoa,
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("button_add_yellow_water"),
            ) {
              Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = stringResource(R.string.mixer_add_yellow_water),
                tint = if (state.blenderHasYellowWater) PearlDeepCocoa else YellowWaterDeep,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = if (state.blenderHasYellowWater) "✓ Вода" else "Вода",
                style = MaterialTheme.typography.labelSmall,
              )
            }

            FilledTonalButton(
              onClick = onToggleMilkInMixer,
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = if (state.blenderHasMilk) Color(0xFFBBDEFB) else Color.White.copy(alpha = 0.92f),
                contentColor = PearlDeepCocoa,
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("button_add_milk"),
            ) {
              Text(
                text = if (state.blenderHasMilk) "✓ 🥛" else stringResource(R.string.mixer_add_milk),
                style = MaterialTheme.typography.labelSmall,
              )
            }

            Button(
              onClick = onBlendCocktail,
              enabled = !state.isBlending && (
                state.blenderChocolates.isNotEmpty() || state.blenderHasYellowWater || state.blenderHasMilk
              ),
              colors = ButtonDefaults.buttonColors(
                containerColor = PearlOrange,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("button_blend_cocktail"),
            ) {
              Icon(
                imageVector = Icons.Filled.Blender,
                contentDescription = stringResource(R.string.mixer_blend_action),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(if (state.isBlending) R.string.mixer_blending else R.string.mixer_blend_action),
                style = MaterialTheme.typography.labelSmall,
              )
            }
          } else {
            Button(
              onClick = onFeedReadyCocktail,
              colors = ButtonDefaults.buttonColors(
                containerColor = MeterGreen,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("button_feed_cocktail"),
            ) {
              Icon(
                imageVector = Icons.Filled.LocalDrink,
                contentDescription = stringResource(R.string.mixer_feed_pearl),
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.mixer_feed_pearl),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          if (
            state.blenderChocolates.isNotEmpty() ||
            state.blenderHasYellowWater ||
            state.blenderHasMilk ||
            state.readyCocktail != null
          ) {
            IconButton(
              onClick = onClearMixer,
              modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.88f))
                .testTag("button_clear_mixer"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = stringResource(R.string.mixer_clear),
                tint = PearlDeepCocoa,
              )
            }
          }
        }

        // Chocolate ingredients selector for Mixer
        ChocolateTrayRow(
          isMixerMode = true,
          onTapTreat = { treat, _ -> onAddChocolateToMixer(treat) },
          onDragStart = { _, _ -> },
          onDragMove = {},
          onDragEnd = {},
        )
      }
    }

    // Floating dragged 💩 chocolate treat (in Plate mode)
    draggedTreat?.let { treat ->
      Box(
        modifier = Modifier
          .offset {
            IntOffset(
              x = (dragPositionInRoot.x - 44.dp.toPx()).roundToInt(),
              y = (dragPositionInRoot.y - 44.dp.toPx()).roundToInt(),
            )
          }
      ) {
        ChocolatePoopArtwork(
          treat = treat,
          modifier = Modifier.size(88.dp),
        )
      }
    }

    // Flying tap-to-feed 💩 chocolate animation
    flyingTreat?.let { treat ->
      val p = flyProgress.value
      val currentX = flyStartPos.x + (mouthTargetCenter.x - flyStartPos.x) * p
      val currentY = flyStartPos.y + (mouthTargetCenter.y - flyStartPos.y) * p
      val shrink = 1f - p * 0.45f
      Box(
        modifier = Modifier
          .offset {
            IntOffset(
              x = (currentX - 40.dp.toPx()).roundToInt(),
              y = (currentY - 40.dp.toPx()).roundToInt(),
            )
          }
      ) {
        ChocolatePoopArtwork(
          treat = treat,
          modifier = Modifier.size((80 * shrink).dp),
        )
      }
    }
  }
}

@Composable
private fun KitchenModeChip(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .testTag(testTag)
      .clip(RoundedCornerShape(18.dp))
      .background(if (selected) PearlAmber else Color.Transparent)
      .clickable(onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 14.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = PearlDeepCocoa,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun BlenderStationView(
  chocolates: List<ChocolateTreat>,
  hasYellowWater: Boolean,
  hasMilk: Boolean,
  isBlending: Boolean,
  readyCocktail: MixedCocktail?,
  onFeedCocktail: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "blender_anim")
  val spinPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 320, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "blender_shake",
  )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(142.dp)
      .padding(bottom = 8.dp),
  ) {
    if (readyCocktail != null) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 4.dp,
        modifier = Modifier.padding(bottom = 4.dp),
      ) {
        Text(
          text = readyCocktail.name,
          style = MaterialTheme.typography.labelSmall,
          color = PearlDeepCocoa,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      Box(
        modifier = Modifier
          .size(124.dp)
          .clip(RoundedCornerShape(24.dp))
          .clickable(onClick = onFeedCocktail)
          .testTag("ready_cocktail_cup"),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          drawLine(
            color = Color(0xFFE63946),
            start = Offset(w * 0.56f, h * 0.42f),
            end = Offset(w * 0.72f, h * 0.08f),
            strokeWidth = 7.dp.toPx(),
          )

          val cupPath = Path().apply {
            moveTo(w * 0.24f, h * 0.28f)
            lineTo(w * 0.76f, h * 0.28f)
            lineTo(w * 0.67f, h * 0.90f)
            lineTo(w * 0.33f, h * 0.90f)
            close()
          }
          drawPath(
            path = cupPath,
            brush = Brush.verticalGradient(
              colors = listOf(Color(readyCocktail.liquidColor), Color(readyCocktail.liquidColor).copy(alpha = 0.82f)),
              startY = h * 0.28f,
              endY = h * 0.90f,
            ),
          )
          drawPath(
            path = cupPath,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(width = 3.5.dp.toPx()),
          )

          drawOval(
            color = Color(readyCocktail.foamColor),
            topLeft = Offset(w * 0.22f, h * 0.21f),
            size = Size(w * 0.56f, h * 0.14f),
          )
          if (readyCocktail.hasYellowWater) {
            drawCircle(color = YellowWaterFoam, radius = 4.dp.toPx(), center = Offset(w * 0.42f, h * 0.58f))
            drawCircle(color = YellowWaterFoam, radius = 3.dp.toPx(), center = Offset(w * 0.58f, h * 0.72f))
          }
        }
      }
    } else {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.9f),
        modifier = Modifier.padding(bottom = 4.dp),
      ) {
        val statusText = when {
          isBlending -> stringResource(R.string.mixer_blending)
          chocolates.isEmpty() && !hasYellowWater && !hasMilk -> stringResource(R.string.mixer_empty_cup)
          else -> buildList {
            if (hasYellowWater) add("💛")
            if (hasMilk) add("🥛")
            if (chocolates.isNotEmpty()) add("${chocolates.size}×💩")
          }.joinToString(" + ")
        }
        Text(
          text = statusText,
          style = MaterialTheme.typography.labelSmall,
          color = PearlDeepCocoa,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      Canvas(
        modifier = Modifier
          .size(124.dp)
          .graphicsLayer {
            if (isBlending) {
              translationX = sin(spinPhase * 3f) * 6f
              rotationZ = sin(spinPhase * 2f) * 3f
            }
          }
      ) {
        val w = size.width
        val h = size.height

        drawRoundRect(
          color = Color(0xFF455A64),
          topLeft = Offset(w * 0.22f, h * 0.75f),
          size = Size(w * 0.56f, h * 0.21f),
          cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        )
        drawCircle(
          color = if (isBlending) MeterGreen else PearlAmber,
          radius = 5.dp.toPx(),
          center = Offset(w * 0.5f, h * 0.85f),
        )

        val pitcherPath = Path().apply {
          moveTo(w * 0.24f, h * 0.18f)
          lineTo(w * 0.76f, h * 0.18f)
          lineTo(w * 0.70f, h * 0.75f)
          lineTo(w * 0.30f, h * 0.75f)
          close()
        }
        drawPath(
          path = pitcherPath,
          color = Color.White.copy(alpha = 0.50f),
        )

        // Liquid inside pitcher (Yellow water + Milk layers!)
        if (hasYellowWater || hasMilk) {
          val topColor = when {
            hasMilk && hasYellowWater -> Color(0xFFFFF8DC)
            hasMilk -> Color(0xFFFFFFFF)
            else -> YellowWaterBright.copy(alpha = 0.9f)
          }
          val bottomColor = when {
            hasYellowWater -> YellowWaterDeep.copy(alpha = 0.92f)
            else -> Color(0xFFE3F2FD)
          }
          val waterPath = Path().apply {
            moveTo(w * 0.26f, h * 0.38f)
            lineTo(w * 0.74f, h * 0.38f)
            lineTo(w * 0.70f, h * 0.75f)
            lineTo(w * 0.30f, h * 0.75f)
            close()
          }
          drawPath(
            path = waterPath,
            brush = Brush.verticalGradient(
              colors = listOf(topColor, bottomColor),
              startY = h * 0.38f,
              endY = h * 0.75f,
            ),
          )
        }

        chocolates.forEachIndexed { idx, treat ->
          val cx = w * (0.39f + (idx % 2) * 0.20f)
          val cy = h * (0.64f - idx * 0.10f)
          drawCircle(
            color = Color(treat.baseColor),
            radius = 12.dp.toPx(),
            center = Offset(cx, cy),
          )
          drawCircle(
            color = Color(treat.highlightColor),
            radius = 5.dp.toPx(),
            center = Offset(cx - 3.dp.toPx(), cy - 3.dp.toPx()),
          )
        }

        drawPath(
          path = pitcherPath,
          color = Color(0xFF90A4AE),
          style = Stroke(width = 3.dp.toPx()),
        )
        drawRoundRect(
          color = PearlDeepCocoa,
          topLeft = Offset(w * 0.22f, h * 0.12f),
          size = Size(w * 0.56f, 10.dp.toPx()),
          cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )
      }
    }
  }
}

@Composable
private fun ChocolateTrayRow(
  isMixerMode: Boolean,
  onTapTreat: (ChocolateTreat, Offset) -> Unit,
  onDragStart: (ChocolateTreat, Offset) -> Unit,
  onDragMove: (Offset) -> Unit,
  onDragEnd: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = Color.White.copy(alpha = 0.94f),
    shadowElevation = 6.dp,
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 10.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ChocolateTreat.entries.forEach { treat ->
        ChocolateTreatSlot(
          treat = treat,
          isMixerMode = isMixerMode,
          onTapFeed = { slotCenter -> onTapTreat(treat, slotCenter) },
          onDragStart = { startPos -> onDragStart(treat, startPos) },
          onDragMove = onDragMove,
          onDragEnd = onDragEnd,
        )
      }
    }
  }
}

@Composable
private fun ChocolateTreatSlot(
  treat: ChocolateTreat,
  isMixerMode: Boolean,
  onTapFeed: (Offset) -> Unit,
  onDragStart: (Offset) -> Unit,
  onDragMove: (Offset) -> Unit,
  onDragEnd: () -> Unit,
) {
  var slotCenterInRoot by remember { mutableStateOf(Offset.Zero) }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .testTag("chocolate_treat_${treat.id}")
      .clip(RoundedCornerShape(16.dp))
      .clickable { onTapFeed(slotCenterInRoot) }
      .minimumInteractiveComponentSize()
      .onGloballyPositioned { coords ->
        val b = coords.boundsInRoot()
        slotCenterInRoot = Offset(b.left + b.width / 2f, b.top + b.height / 2f)
      }
      .then(
        if (!isMixerMode) {
          Modifier.pointerInput(treat) {
            detectDragGestures(
              onDragStart = { localOffset ->
                onDragStart(slotCenterInRoot + (localOffset - Offset(size.width / 2f, size.height / 2f)))
              },
              onDrag = { change, dragAmount ->
                change.consume()
                onDragMove(dragAmount)
              },
              onDragEnd = { onDragEnd() },
              onDragCancel = { onDragEnd() },
            )
          }
        } else {
          Modifier
        }
      )
      .padding(horizontal = 6.dp, vertical = 4.dp),
  ) {
    ChocolatePoopArtwork(
      treat = treat,
      modifier = Modifier.size(52.dp),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = (if (isMixerMode) "+ " else "") + stringResource(treat.labelRes),
      style = MaterialTheme.typography.labelSmall,
      color = PearlDeepCocoa,
      maxLines = 1,
    )
    if (treat.costCoins > 0) {
      Text(
        text = "${treat.costCoins} 🪙",
        style = MaterialTheme.typography.labelSmall,
        color = PearlAmber,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
