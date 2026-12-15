package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PearlState
import com.example.model.RoomType
import com.example.ui.theme.MeterBlue
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.MeterPurple
import com.example.ui.theme.MeterRed
import com.example.ui.theme.MeterYellow
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.PearlOrange

@Composable
fun TopStatusHud(
  state: PearlState,
  onSelectRoom: (RoomType) -> Unit,
  onOpenWardrobe: () -> Unit,
  onClaimGift: () -> Unit,
  onToggleSound: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "hud_pulse")
  val giftPulse by infinite.animateFloat(
    initialValue = 1f,
    targetValue = if (state.isGiftReady) 1.12f else 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(650),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "gift_pulse",
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Top row: Level + Quick Actions (Gift, Wardrobe, Sound) + Coins
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Level & XP Pill
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(PearlAmber),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = state.level.toString(),
              style = MaterialTheme.typography.labelLarge,
              color = Color(0xFF3D1D00),
              fontWeight = FontWeight.Bold,
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Column {
            Text(
              text = stringResource(R.string.level_label, state.level),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            val xpFraction = (state.xp.toFloat() / state.xpThreshold.toFloat()).coerceIn(0f, 1f)
            val animXp by animateFloatAsState(targetValue = xpFraction, label = "xp_anim")
            Box(
              modifier = Modifier
                .width(52.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f))
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(animXp)
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(PearlAmber)
              )
            }
          }
        }
      }

      // Quick Action Buttons: Gift, Wardrobe, Sound
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = if (state.isGiftReady) PearlOrange else MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
          shadowElevation = 4.dp,
          modifier = Modifier.scale(giftPulse),
        ) {
          IconButton(
            onClick = onClaimGift,
            modifier = Modifier
              .size(44.dp)
              .testTag("button_gift"),
          ) {
            Icon(
              imageVector = Icons.Filled.CardGiftcard,
              contentDescription = stringResource(R.string.cd_gift),
              tint = if (state.isGiftReady) Color.White else PearlDeepCocoa.copy(alpha = 0.55f),
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
          shadowElevation = 4.dp,
        ) {
          IconButton(
            onClick = onOpenWardrobe,
            modifier = Modifier
              .size(44.dp)
              .testTag("button_wardrobe"),
          ) {
            Icon(
              imageVector = Icons.Filled.Checkroom,
              contentDescription = stringResource(R.string.cd_wardrobe),
              tint = PearlDeepCocoa,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
          shadowElevation = 4.dp,
        ) {
          IconButton(
            onClick = onToggleSound,
            modifier = Modifier
              .size(44.dp)
              .testTag("button_sound_toggle"),
          ) {
            Icon(
              imageVector = if (state.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
              contentDescription = stringResource(R.string.cd_sound_toggle),
              tint = if (state.soundEnabled) MeterGreen else MeterRed,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      // Coins Pill
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.testTag("coins_pill"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.MonetizationOn,
            contentDescription = stringResource(R.string.cd_coins),
            tint = PearlAmber,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = state.coins.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    // 4 Need Meters Row
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      tonalElevation = 4.dp,
      shadowElevation = 4.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NeedMeterChip(
          icon = Icons.Filled.EmojiEmotions,
          label = stringResource(R.string.stat_happiness),
          progress = state.happiness,
          healthyColor = MeterGreen,
          isActiveRoom = state.currentRoom == RoomType.LIVING,
          testTag = "meter_happiness",
          onClick = { onSelectRoom(RoomType.LIVING) },
        )
        NeedMeterChip(
          icon = Icons.Filled.Fastfood,
          label = stringResource(R.string.stat_hunger),
          progress = state.hunger,
          healthyColor = PearlAmber,
          isActiveRoom = state.currentRoom == RoomType.KITCHEN,
          testTag = "meter_hunger",
          onClick = { onSelectRoom(RoomType.KITCHEN) },
        )
        NeedMeterChip(
          icon = Icons.Filled.Shower,
          label = stringResource(R.string.stat_hygiene),
          progress = state.hygiene,
          healthyColor = MeterBlue,
          isActiveRoom = state.currentRoom == RoomType.BATH,
          testTag = "meter_hygiene",
          onClick = { onSelectRoom(RoomType.BATH) },
        )
        NeedMeterChip(
          icon = Icons.Filled.Bedtime,
          label = stringResource(R.string.stat_energy),
          progress = state.energy,
          healthyColor = MeterPurple,
          isActiveRoom = state.currentRoom == RoomType.BEDROOM,
          testTag = "meter_energy",
          onClick = { onSelectRoom(RoomType.BEDROOM) },
        )
      }
    }
  }
}

@Composable
private fun NeedMeterChip(
  icon: ImageVector,
  label: String,
  progress: Float,
  healthyColor: Color,
  isActiveRoom: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val animatedProgress by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), label = "meter")
  val isCritical = progress < 0.28f
  val targetColor = when {
    isCritical -> MeterRed
    progress < 0.50f -> MeterYellow
    else -> healthyColor
  }
  val ringColor by animateColorAsState(targetValue = targetColor, label = "ring_color")

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .testTag(testTag)
      .clip(RoundedCornerShape(16.dp))
      .background(
        when {
          isActiveRoom -> ringColor.copy(alpha = 0.16f)
          isCritical -> MeterRed.copy(alpha = 0.10f)
          else -> Color.Transparent
        }
      )
      .then(
        if (isCritical) Modifier.border(1.dp, MeterRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        else Modifier
      )
      .clickable(onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Box(
      modifier = Modifier.size(36.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.size(36.dp)) {
        val strokeWidth = 4.dp.toPx()
        drawArc(
          color = ringColor.copy(alpha = 0.22f),
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawArc(
          color = ringColor,
          startAngle = -90f,
          sweepAngle = 360f * animatedProgress,
          useCenter = false,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
      }
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = ringColor,
        modifier = Modifier.size(19.dp),
      )
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )
  }
}
