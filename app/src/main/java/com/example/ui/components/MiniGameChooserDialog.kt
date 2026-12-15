package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.MiniGameType
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlCream
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.YellowWaterBright

@Composable
fun MiniGameChooserDialog(
  onSelectGame: (MiniGameType) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = PearlCream,
      shadowElevation = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.minigame_chooser_title),
            style = MaterialTheme.typography.titleLarge,
            color = PearlDeepCocoa,
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.minigame_close),
              tint = PearlDeepCocoa,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        MiniGameCard(
          emoji = "💩",
          title = stringResource(R.string.minigame_title),
          desc = stringResource(R.string.minigame_catch_desc),
          accent = PearlAmber,
          testTag = "select_game_catch",
          onClick = { onSelectGame(MiniGameType.CATCH_CHOCOLATE) },
        )

        Spacer(modifier = Modifier.height(10.dp))

        MiniGameCard(
          emoji = "🫧",
          title = stringResource(R.string.minigame_bubbles_title),
          desc = stringResource(R.string.minigame_bubbles_desc),
          accent = YellowWaterBright,
          testTag = "select_game_bubbles",
          onClick = { onSelectGame(MiniGameType.BUBBLE_POP) },
        )
      }
    }
  }
}

@Composable
private fun MiniGameCard(
  emoji: String,
  title: String,
  desc: String,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color.White,
    shadowElevation = 4.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.32f),
      ) {
        Text(
          text = emoji,
          fontSize = 30.sp,
          modifier = Modifier.padding(10.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = PearlDeepCocoa,
        )
        Text(
          text = desc,
          style = MaterialTheme.typography.bodyMedium,
          color = PearlDeepCocoa.copy(alpha = 0.75f),
        )
      }
      Icon(
        imageVector = Icons.Filled.PlayArrow,
        contentDescription = title,
        tint = PearlDeepCocoa,
      )
    }
  }
}
