package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MiniGameType
import com.example.model.RoomType
import com.example.ui.components.BottomRoomBar
import com.example.ui.components.MiniGameChooserDialog
import com.example.ui.components.RecipeBookDialog
import com.example.ui.components.TopStatusHud
import com.example.ui.components.WardrobeSheet
import com.example.ui.rooms.BathroomScene
import com.example.ui.rooms.BedroomScene
import com.example.ui.rooms.BubblePopMiniGame
import com.example.ui.rooms.ChocolateCatchMiniGame
import com.example.ui.rooms.KitchenScene
import com.example.ui.rooms.LivingRoomScene
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlDeepCocoa
import com.example.viewmodel.PearlViewModel
import kotlinx.coroutines.delay

@Composable
fun TalkingPearlApp(
  viewModel: PearlViewModel = viewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()

  // Navigate back to Living Room if user presses Back from another room
  BackHandler(enabled = state.activeMiniGame == null && state.currentRoom != RoomType.LIVING) {
    viewModel.selectRoom(RoomType.LIVING)
  }

  // Auto-dismiss level up toast
  LaunchedEffect(state.levelUpMessage) {
    if (state.levelUpMessage != null) {
      delay(2800L)
      viewModel.dismissLevelUp()
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // Full-bleed Room Scene Background + Interactive Character Area
    Column(modifier = Modifier.fillMaxSize()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        AnimatedContent(
          targetState = state.currentRoom,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "room_transition",
        ) { room ->
          when (room) {
            RoomType.LIVING -> LivingRoomScene(
              state = state,
              onMicPermissionResult = viewModel::updateMicPermission,
              onStartVoiceListening = viewModel::startVoiceListening,
              onStopVoiceAndRepeat = viewModel::stopVoiceListeningAndRepeat,
              onSpeakJoke = viewModel::speakRandomJoke,
              onOpenMiniGame = viewModel::openMiniGameChooser,
              onPokePearl = viewModel::pokePearl,
              onPetPearl = viewModel::petPearl,
            )

            RoomType.KITCHEN -> KitchenScene(
              state = state,
              onFeedChocolate = viewModel::feedChocolate,
              onDrinkPearlMilk = viewModel::drinkPearlMilk,
              onAddChocolateToMixer = viewModel::addChocolateToMixer,
              onToggleYellowWaterInMixer = viewModel::toggleYellowWaterInMixer,
              onToggleMilkInMixer = viewModel::toggleMilkInMixer,
              onBlendCocktail = viewModel::blendCocktail,
              onFeedReadyCocktail = viewModel::feedReadyCocktail,
              onClearMixer = viewModel::clearMixer,
              onOpenRecipeBook = viewModel::openRecipeBook,
              onPokePearl = viewModel::pokePearl,
              onPetPearl = viewModel::petPearl,
            )

            RoomType.BATH -> BathroomScene(
              state = state,
              onScrubSponge = viewModel::scrubWithSponge,
              onRinseYellowWater = viewModel::startYellowWaterRinse,
              onPokePearl = viewModel::pokePearl,
            )

            RoomType.BEDROOM -> BedroomScene(
              state = state,
              onToggleLamp = viewModel::toggleSleepLamp,
              onPokePearl = viewModel::pokePearl,
            )
          }
        }
      }

      // Bottom Room Navigation Bar
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        BottomRoomBar(
          currentRoom = state.currentRoom,
          onSelectRoom = viewModel::selectRoom,
          modifier = Modifier.widthIn(max = 600.dp),
        )
      }
    }

    // Floating Top HUD (Level, Gift, Wardrobe, Sound, Coins, 4 Needs Meters)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter),
      contentAlignment = Alignment.Center,
    ) {
      TopStatusHud(
        state = state,
        onSelectRoom = viewModel::selectRoom,
        onOpenWardrobe = viewModel::openWardrobe,
        onClaimGift = viewModel::claimBonusGift,
        onToggleSound = viewModel::toggleSound,
        modifier = Modifier.widthIn(max = 600.dp),
      )
    }

    // Floating Reward Toast
    AnimatedVisibility(
      visible = state.floatingReward != null,
      enter = slideInVertically { 40 } + scaleIn() + fadeIn(),
      exit = slideOutVertically { -40 } + scaleOut() + fadeOut(),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 136.dp, end = 16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MeterGreen,
        shadowElevation = 6.dp,
      ) {
        Text(
          text = state.floatingReward.orEmpty(),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }

    // Level-Up Celebration Banner
    AnimatedVisibility(
      visible = state.levelUpMessage != null,
      enter = slideInVertically { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = 136.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = PearlAmber,
        shadowElevation = 8.dp,
      ) {
        Text(
          text = "🎉 ${state.levelUpMessage.orEmpty()}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = PearlDeepCocoa,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        )
      }
    }

    // Shop Bottom Sheet (Style Accessories, Room Furniture, Boosters)
    if (state.showWardrobe) {
      WardrobeSheet(
        state = state,
        onSelectOrBuyAccessory = viewModel::selectOrBuyAccessory,
        onSelectOrBuyFurniture = viewModel::selectOrBuyFurniture,
        onBuyBooster = viewModel::buyBooster,
        onDismiss = viewModel::closeWardrobe,
      )
    }

    // Cocktail Recipe Book Dialog
    if (state.showRecipeBook) {
      RecipeBookDialog(
        discoveredIds = state.discoveredRecipes,
        onDismiss = viewModel::closeRecipeBook,
      )
    }

    // Mini-Game Chooser Dialog
    if (state.showMiniGameChooser) {
      MiniGameChooserDialog(
        onSelectGame = viewModel::launchMiniGame,
        onDismiss = viewModel::closeMiniGameChooser,
      )
    }

    // Full-screen Active Mini-Game Overlay
    AnimatedVisibility(
      visible = state.activeMiniGame != null,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      when (state.activeMiniGame) {
        MiniGameType.CATCH_CHOCOLATE -> ChocolateCatchMiniGame(
          onCatchSound = viewModel::playCoinSound,
          onClose = { score -> viewModel.closeMiniGame(score, MiniGameType.CATCH_CHOCOLATE) },
        )
        MiniGameType.BUBBLE_POP -> BubblePopMiniGame(
          onPopSound = viewModel::playBubbleMiniPopSound,
          onGoldSound = viewModel::playCoinSound,
          onBombSound = viewModel::playBombBuzzSound,
          onClose = { score -> viewModel.closeMiniGame(score, MiniGameType.BUBBLE_POP) },
        )
        null -> Unit
      }
    }
  }
}
