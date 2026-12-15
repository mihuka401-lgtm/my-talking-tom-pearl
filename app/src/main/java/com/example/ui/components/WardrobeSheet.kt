package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FurnitureCategory
import com.example.model.FurnitureItem
import com.example.model.PearlAccessory
import com.example.model.PearlState
import com.example.model.ShopBooster
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlCream
import com.example.ui.theme.PearlDeepCocoa
import com.example.ui.theme.PearlOrange

private enum class ShopTab {
  STYLE,
  FURNITURE,
  BOOSTERS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardrobeSheet(
  state: PearlState,
  onSelectOrBuyAccessory: (PearlAccessory) -> Unit,
  onSelectOrBuyFurniture: (FurnitureItem) -> Unit,
  onBuyBooster: (ShopBooster) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var activeTab by remember { mutableStateOf(ShopTab.STYLE) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = PearlCream,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp)
        .padding(bottom = 16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.wardrobe_title),
          style = MaterialTheme.typography.titleLarge,
          color = PearlDeepCocoa,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.MonetizationOn,
            contentDescription = null,
            tint = PearlAmber,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = state.coins.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PearlDeepCocoa,
          )
          Spacer(modifier = Modifier.width(6.dp))
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.minigame_close),
              tint = PearlDeepCocoa,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // 3-Tab Shop Switcher: Style | Furniture | Boosters
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          ShopTabChip(
            label = stringResource(R.string.shop_tab_style),
            selected = activeTab == ShopTab.STYLE,
            testTag = "shop_tab_style",
            onClick = { activeTab = ShopTab.STYLE },
            modifier = Modifier.weight(1f),
          )
          ShopTabChip(
            label = stringResource(R.string.shop_tab_furniture),
            selected = activeTab == ShopTab.FURNITURE,
            testTag = "shop_tab_furniture",
            onClick = { activeTab = ShopTab.FURNITURE },
            modifier = Modifier.weight(1f),
          )
          ShopTabChip(
            label = stringResource(R.string.shop_tab_boosters),
            selected = activeTab == ShopTab.BOOSTERS,
            testTag = "shop_tab_boosters",
            onClick = { activeTab = ShopTab.BOOSTERS },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      when (activeTab) {
        ShopTab.STYLE -> {
          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.height(370.dp),
          ) {
            items(PearlAccessory.entries) { accessory ->
              val isUnlocked = accessory.id in state.unlockedAccessories
              val isEquipped = state.equippedAccessory == accessory
              val canAfford = state.coins >= accessory.priceCoins

              ShopGridCard(
                emoji = accessory.emoji,
                title = accessory.title,
                isUnlocked = isUnlocked,
                isActive = isEquipped,
                canAfford = canAfford,
                priceCoins = accessory.priceCoins,
                activeText = stringResource(R.string.wardrobe_equipped),
                selectText = stringResource(R.string.wardrobe_equip),
                testTag = "wardrobe_item_${accessory.id}",
                onClick = { onSelectOrBuyAccessory(accessory) },
              )
            }
          }
        }

        ShopTab.FURNITURE -> {
          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.height(370.dp),
          ) {
            items(FurnitureItem.entries) { item ->
              val isUnlocked = item.id in state.unlockedFurniture
              val isSelected = when (item.category) {
                FurnitureCategory.SOFA -> state.sofaStyle == item
                FurnitureCategory.WALL -> state.wallStyle == item
                FurnitureCategory.BATH -> state.bathStyle == item
                FurnitureCategory.BED -> state.bedStyle == item
              }
              val canAfford = state.coins >= item.priceCoins

              ShopGridCard(
                emoji = item.emoji,
                title = item.title,
                subtitle = item.category.title,
                swatchColor = Color(item.primaryColor),
                isUnlocked = isUnlocked,
                isActive = isSelected,
                canAfford = canAfford,
                priceCoins = item.priceCoins,
                activeText = stringResource(R.string.furniture_selected),
                selectText = stringResource(R.string.furniture_select),
                testTag = "furniture_item_${item.id}",
                onClick = { onSelectOrBuyFurniture(item) },
              )
            }
          }
        }

        ShopTab.BOOSTERS -> {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.height(370.dp),
          ) {
            items(ShopBooster.entries) { booster ->
              val canAfford = state.coins >= booster.priceCoins
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("booster_item_${booster.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(text = booster.emoji, fontSize = 34.sp)
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = booster.title,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = PearlDeepCocoa,
                    )
                    Text(
                      text = booster.desc,
                      style = MaterialTheme.typography.bodyMedium,
                      color = PearlDeepCocoa.copy(alpha = 0.74f),
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Button(
                    onClick = { onBuyBooster(booster) },
                    enabled = canAfford,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = PearlOrange,
                      contentColor = Color.White,
                    ),
                    modifier = Modifier.height(44.dp),
                  ) {
                    Text(
                      text = "${booster.priceCoins} 🪙",
                      style = MaterialTheme.typography.labelLarge,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShopTabChip(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .testTag(testTag)
      .clip(RoundedCornerShape(16.dp))
      .background(if (selected) PearlAmber else Color.Transparent)
      .clickable(onClick = onClick)
      .minimumInteractiveComponentSize()
      .padding(horizontal = 6.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = PearlDeepCocoa,
      maxLines = 1,
    )
  }
}

@Composable
private fun ShopGridCard(
  emoji: String,
  title: String,
  subtitle: String? = null,
  swatchColor: Color? = null,
  isUnlocked: Boolean,
  isActive: Boolean,
  canAfford: Boolean,
  priceCoins: Int,
  activeText: String,
  selectText: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color.White,
    shadowElevation = if (isActive) 6.dp else 2.dp,
    border = if (isActive) BorderStroke(2.5.dp, MeterGreen) else null,
    modifier = Modifier.testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(text = emoji, fontSize = 32.sp)
        if (swatchColor != null) {
          Box(
            modifier = Modifier
              .size(20.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(swatchColor)
          )
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = PearlDeepCocoa,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = PearlDeepCocoa.copy(alpha = 0.65f),
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Button(
        onClick = onClick,
        enabled = isUnlocked || canAfford,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = when {
            isActive -> MeterGreen
            isUnlocked -> PearlAmber
            else -> PearlOrange
          },
          contentColor = if (isActive || !isUnlocked) Color.White else PearlDeepCocoa,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp),
      ) {
        if (isActive) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(activeText, style = MaterialTheme.typography.labelSmall)
        } else if (isUnlocked) {
          Text(selectText, style = MaterialTheme.typography.labelLarge)
        } else {
          Text(
            text = stringResource(R.string.wardrobe_buy, priceCoins),
            style = MaterialTheme.typography.labelSmall,
          )
        }
      }
    }
  }
}
