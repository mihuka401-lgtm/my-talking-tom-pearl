package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.Bathtub
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.model.RoomType

@Composable
fun BottomRoomBar(
  currentRoom: RoomType,
  onSelectRoom: (RoomType) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 12.dp, vertical = 8.dp),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
    tonalElevation = 8.dp,
    shadowElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RoomTabItem(
        room = RoomType.LIVING,
        selected = currentRoom == RoomType.LIVING,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "tab_living",
        onClick = { onSelectRoom(RoomType.LIVING) },
      )
      RoomTabItem(
        room = RoomType.KITCHEN,
        selected = currentRoom == RoomType.KITCHEN,
        selectedIcon = Icons.Filled.Restaurant,
        unselectedIcon = Icons.Outlined.Restaurant,
        testTag = "tab_kitchen",
        onClick = { onSelectRoom(RoomType.KITCHEN) },
      )
      RoomTabItem(
        room = RoomType.BATH,
        selected = currentRoom == RoomType.BATH,
        selectedIcon = Icons.Filled.Bathtub,
        unselectedIcon = Icons.Outlined.Bathtub,
        testTag = "tab_bath",
        onClick = { onSelectRoom(RoomType.BATH) },
      )
      RoomTabItem(
        room = RoomType.BEDROOM,
        selected = currentRoom == RoomType.BEDROOM,
        selectedIcon = Icons.Filled.Bedtime,
        unselectedIcon = Icons.Outlined.Bedtime,
        testTag = "tab_bedroom",
        onClick = { onSelectRoom(RoomType.BEDROOM) },
      )
    }
  }
}

@Composable
private fun RoomTabItem(
  room: RoomType,
  selected: Boolean,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
) {
  val bgColor by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
    label = "tab_bg",
  )
  val tint by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
    label = "tab_tint",
  )
  val label = stringResource(room.labelRes)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .testTag(testTag)
      .clip(RoundedCornerShape(20.dp))
      .background(bgColor)
      .clickable(onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 14.dp, vertical = 6.dp),
  ) {
    Icon(
      imageVector = if (selected) selectedIcon else unselectedIcon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(24.dp),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      maxLines = 1,
    )
  }
}
