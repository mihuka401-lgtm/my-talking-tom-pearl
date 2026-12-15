package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PearlSoundEngine
import com.example.data.PearlRepository
import com.example.model.ChocolateTreat
import com.example.model.CocktailRecipeInfo
import com.example.model.FurnitureCategory
import com.example.model.FurnitureItem
import com.example.model.MiniGameType
import com.example.model.MixedCocktail
import com.example.model.PearlAccessory
import com.example.model.PearlReaction
import com.example.model.PearlState
import com.example.model.RoomType
import com.example.model.ShopBooster
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PearlViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = PearlRepository(application)
  private val soundEngine = PearlSoundEngine(application)

  private val _state = MutableStateFlow(PearlState())
  val state: StateFlow<PearlState> = _state.asStateFlow()

  private var lastGiftClaimMs: Long = 0L
  private var reactionResetJob: Job? = null
  private var bubbleResetJob: Job? = null
  private var rewardResetJob: Job? = null
  private var rinseJob: Job? = null
  private var blendJob: Job? = null
  private var lastBubbleSoundTime = 0L
  private var lastPetSoundTime = 0L
  private var petProgressAccumulator = 0f

  private val funnyPhrases = listOf(
    "Привет! Я Том Перл, давай дружить!",
    "Ммм, сделаем коктейль из молочка, жёлтой воды и шоколада?",
    "Жёлтая водичка — это мой любимый курорт!",
    "Свежее молочко Тома Перла придаёт супер-силы!",
    "Загляни в магазин — купи новый диван или корону!",
    "Кто здесь самый красивый? Конечно Перл!",
  )

  private val pokeLines = listOf(
    "Эй, не тыкай!",
    "Щекотно же!",
    "Ой-ой!",
    "Я тебе не барабан!",
    "Хи-хи, хватит!",
  )

  init {
    viewModelScope.launch {
      val (loaded, giftMs) = repository.loadState()
      lastGiftClaimMs = giftMs
      soundEngine.isMuted = !loaded.soundEnabled
      _state.update {
        loaded.copy(
          reaction = if (loaded.isSleeping) PearlReaction.SLEEPING else PearlReaction.IDLE
        )
      }
      startSimulationLoop()
    }
  }

  private fun startSimulationLoop() {
    viewModelScope.launch {
      var tickCount = 0
      while (true) {
        delay(1000L)
        tickCount++
        val giftReady = (System.currentTimeMillis() - lastGiftClaimMs) >= PearlRepository.GIFT_COOLDOWN_MS
        _state.update { current ->
          val nextEnergy = if (current.isSleeping) {
            min(1f, current.energy + 0.025f)
          } else {
            max(0.05f, current.energy - 0.0018f)
          }
          val nextHunger = max(0.05f, current.hunger - 0.0022f)
          val nextHygiene = max(0.05f, current.hygiene - 0.0016f)
          val nextHappiness = if (current.isSleeping) {
            min(1f, current.happiness + 0.002f)
          } else {
            max(0.05f, current.happiness - 0.0018f)
          }
          current.copy(
            hunger = nextHunger,
            hygiene = nextHygiene,
            energy = nextEnergy,
            happiness = nextHappiness,
            isGiftReady = giftReady,
          )
        }
        if (tickCount % 5 == 0) {
          repository.saveState(_state.value, lastGiftClaimMs)
        }
      }
    }
  }

  fun selectRoom(room: RoomType) {
    _state.update { current ->
      val wakeIfLeavingBedroom = current.isSleeping && room != RoomType.BEDROOM
      current.copy(
        currentRoom = room,
        isSleeping = if (wakeIfLeavingBedroom) false else current.isSleeping,
        reaction = when {
          room == RoomType.BEDROOM && current.isSleeping -> PearlReaction.SLEEPING
          else -> PearlReaction.IDLE
        },
        speechBubble = if (wakeIfLeavingBedroom) "Я проснулся!" else null,
      )
    }
    if (_state.value.speechBubble != null) {
      scheduleBubbleClear(1800L)
    }
  }

  fun toggleSound() {
    val nextEnabled = !_state.value.soundEnabled
    soundEngine.isMuted = !nextEnabled
    _state.update { it.copy(soundEnabled = nextEnabled) }
    if (nextEnabled) soundEngine.playEquipSound()
    saveSoon()
  }

  fun claimBonusGift() {
    val now = System.currentTimeMillis()
    if (now - lastGiftClaimMs < PearlRepository.GIFT_COOLDOWN_MS) {
      val secsLeft = ((PearlRepository.GIFT_COOLDOWN_MS - (now - lastGiftClaimMs)) / 1000L).coerceAtLeast(1L)
      showBubble("Следующий подарок через $secsLeft сек!", 1800L)
      return
    }
    lastGiftClaimMs = now
    soundEngine.playGiftOpen()
    _state.update { current ->
      applyXpAndCoins(
        current.copy(
          isGiftReady = false,
          happiness = min(1f, current.happiness + 0.12f),
          speechBubble = "Ура! Подарок +25 монет!",
        ),
        xpGain = 20,
        coinGain = 25,
        rewardPopup = "+25 🪙 +20 XP",
      )
    }
    scheduleBubbleClear(2200L)
    saveSoon()
  }

  // --- Wardrobe, Furniture & Boosters Shop ---
  fun openWardrobe() {
    _state.update { it.copy(showWardrobe = true) }
  }

  fun closeWardrobe() {
    _state.update { it.copy(showWardrobe = false) }
  }

  fun selectOrBuyAccessory(accessory: PearlAccessory) {
    val current = _state.value
    if (accessory.id in current.unlockedAccessories) {
      soundEngine.playEquipSound()
      _state.update {
        it.copy(
          equippedAccessory = accessory,
          speechBubble = if (accessory == PearlAccessory.NONE) "Снял аксессуар!" else "Как я выгляжу? ${accessory.emoji}",
        )
      }
      scheduleBubbleClear(1800L)
      saveSoon()
      return
    }

    if (current.coins < accessory.priceCoins) {
      showBubble("Нужно ещё ${accessory.priceCoins - current.coins} 🪙!", 1800L)
      return
    }

    soundEngine.playLevelUp()
    _state.update {
      applyXpAndCoins(
        it.copy(
          coins = it.coins - accessory.priceCoins,
          unlockedAccessories = it.unlockedAccessories + accessory.id,
          equippedAccessory = accessory,
          happiness = min(1f, it.happiness + 0.10f),
          speechBubble = "Крутая обнова: ${accessory.title} ${accessory.emoji}",
        ),
        xpGain = 15,
        coinGain = 0,
        rewardPopup = "${accessory.emoji} Куплено!",
      )
    }
    scheduleBubbleClear(2200L)
    saveSoon()
  }

  fun selectOrBuyFurniture(item: FurnitureItem) {
    val current = _state.value
    val isUnlocked = item.id in current.unlockedFurniture
    if (!isUnlocked && current.coins < item.priceCoins) {
      showBubble("Не хватает ${item.priceCoins - current.coins} 🪙!", 1800L)
      return
    }

    if (isUnlocked) {
      soundEngine.playEquipSound()
    } else {
      soundEngine.playLevelUp()
    }

    _state.update { stateNow ->
      val updatedCoins = if (isUnlocked) stateNow.coins else stateNow.coins - item.priceCoins
      val updatedUnlocked = stateNow.unlockedFurniture + item.id
      val updated = when (item.category) {
        FurnitureCategory.SOFA -> stateNow.copy(sofaStyle = item)
        FurnitureCategory.WALL -> stateNow.copy(wallStyle = item)
        FurnitureCategory.BATH -> stateNow.copy(bathStyle = item)
        FurnitureCategory.BED -> stateNow.copy(bedStyle = item)
      }
      applyXpAndCoins(
        updated.copy(
          coins = updatedCoins,
          unlockedFurniture = updatedUnlocked,
          happiness = min(1f, stateNow.happiness + if (isUnlocked) 0.02f else 0.12f),
          speechBubble = if (isUnlocked) "Установил: ${item.title}!" else "Новый интерьер: ${item.title} ${item.emoji}",
        ),
        xpGain = if (isUnlocked) 0 else 20,
        coinGain = 0,
        rewardPopup = if (isUnlocked) null else "${item.emoji} Обновка!",
      )
    }
    scheduleBubbleClear(2100L)
    saveSoon()
  }

  fun buyBooster(booster: ShopBooster) {
    val current = _state.value
    if (current.coins < booster.priceCoins) {
      showBubble("Нужно ещё ${booster.priceCoins - current.coins} 🪙!", 1800L)
      return
    }

    when (booster) {
      ShopBooster.MAGIC_MILK -> {
        soundEngine.playSlurpSip()
        _state.update { s ->
          applyXpAndCoins(
            s.copy(
              coins = s.coins - booster.priceCoins,
              hunger = min(1f, s.hunger + 0.50f),
              energy = min(1f, s.energy + 0.35f),
              chocolateSmudgeLevel = max(0f, s.chocolateSmudgeLevel - 0.15f),
              reaction = PearlReaction.DRINKING_MILK,
              speechBubble = "Ого! Супер-молочко Тома Перла! 🥛✨",
              showWardrobe = false,
            ),
            xpGain = 22,
            coinGain = 0,
            rewardPopup = "🥛 +50% Сытость!",
          )
        }
        scheduleReactionReset(1800L)
      }
      ShopBooster.FOAM_BOMB -> {
        soundEngine.playWaterSplash()
        _state.update { s ->
          applyXpAndCoins(
            s.copy(
              coins = s.coins - booster.priceCoins,
              hygiene = 1f,
              chocolateSmudgeLevel = 0f,
              soapFoamLevel = 0f,
              happiness = min(1f, s.happiness + 0.15f),
              reaction = PearlReaction.BATH_RINSE,
              speechBubble = "Спа-бомбочка! Я идеально чистый! 🫧",
              showWardrobe = false,
            ),
            xpGain = 20,
            coinGain = 0,
            rewardPopup = "🫧 Чистота 100%!",
          )
        }
        scheduleReactionReset(1600L)
      }
      ShopBooster.ENERGY_BOLT -> {
        soundEngine.playSparkleChime()
        _state.update { s ->
          applyXpAndCoins(
            s.copy(
              coins = s.coins - booster.priceCoins,
              energy = min(1f, s.energy + 0.60f),
              happiness = min(1f, s.happiness + 0.20f),
              isSleeping = false,
              reaction = PearlReaction.COCKTAIL_HYPER_DARK,
              speechBubble = "Энергия на максимум! Погнали! ⚡",
              showWardrobe = false,
            ),
            xpGain = 20,
            coinGain = 0,
            rewardPopup = "⚡ +60% Бодрость!",
          )
        }
        scheduleReactionReset(1800L)
      }
      ShopBooster.LUCKY_CHEST -> {
        val prizeCoins = listOf(15, 25, 40, 55, 75).random()
        soundEngine.playGiftOpen()
        _state.update { s ->
          applyXpAndCoins(
            s.copy(
              coins = s.coins - booster.priceCoins + prizeCoins,
              happiness = min(1f, s.happiness + 0.12f),
              speechBubble = "Сундук открыт! Выпало $prizeCoins 🪙!",
            ),
            xpGain = 15,
            coinGain = 0,
            rewardPopup = "+$prizeCoins 🪙 🎁",
          )
        }
      }
    }
    scheduleBubbleClear(2400L)
    saveSoon()
  }

  // --- Recipe Book ---
  fun openRecipeBook() {
    _state.update { it.copy(showRecipeBook = true) }
  }

  fun closeRecipeBook() {
    _state.update { it.copy(showRecipeBook = false) }
  }

  fun updateMicPermission(granted: Boolean) {
    _state.update { it.copy(hasMicPermission = granted) }
  }

  fun pokePearl() {
    if (_state.value.isSleeping) {
      showBubble("Тсс... Я сплю!", 1600L)
      return
    }
    soundEngine.playPokeBoing()
    val line = pokeLines.random()
    _state.update { current ->
      applyXpAndCoins(
        current.copy(
          happiness = min(1f, current.happiness + 0.03f),
          reaction = PearlReaction.POKED,
          speechBubble = line,
        ),
        xpGain = 3,
        coinGain = 1,
        rewardPopup = "+1 🪙",
      )
    }
    scheduleReactionReset(650L)
    scheduleBubbleClear(1600L)
  }

  fun petPearl(dragDelta: Float) {
    if (_state.value.isSleeping) return
    petProgressAccumulator += dragDelta
    val now = System.currentTimeMillis()
    if (now - lastPetSoundTime > 550L) {
      soundEngine.playPurrChime()
      lastPetSoundTime = now
    }
    if (petProgressAccumulator > 80f) {
      petProgressAccumulator = 0f
      _state.update { current ->
        applyXpAndCoins(
          current.copy(
            happiness = min(1f, current.happiness + 0.05f),
            reaction = PearlReaction.HAPPY_PET,
            speechBubble = "Мрр, приятно!",
          ),
          xpGain = 5,
          coinGain = 2,
          rewardPopup = "+2 🪙 ❤️",
        )
      }
      scheduleReactionReset(900L)
      scheduleBubbleClear(1400L)
    } else {
      _state.update { it.copy(reaction = PearlReaction.HAPPY_PET) }
      scheduleReactionReset(700L)
    }
  }

  fun feedChocolate(treat: ChocolateTreat): Boolean {
    val current = _state.value
    if (current.coins < treat.costCoins) {
      showBubble("Мало монет! Сыграй в игру!", 2000L)
      return false
    }
    soundEngine.playChomp()
    val message = when (treat) {
      ChocolateTreat.GOLD -> "Золотой 💩-шоколад! Ой, весь перемазался!"
      ChocolateTreat.NUTTY -> "Хрум-хрум, орешки! Пора умываться!"
      ChocolateTreat.DARK -> "Горький шоколад — вкуснятина, но я испачкался!"
      ChocolateTreat.MILK -> "Ням-ням! Весь рот в шоколаде!"
    }
    val coinGain = if (treat.costCoins == 0) 3 else 0
    _state.update { stateNow ->
      val afterCost = stateNow.copy(coins = stateNow.coins - treat.costCoins)
      val newSmudge = min(1f, afterCost.chocolateSmudgeLevel + treat.smudgeAmount)
      applyXpAndCoins(
        afterCost.copy(
          hunger = min(1f, afterCost.hunger + treat.hungerGain),
          happiness = min(1f, afterCost.happiness + treat.happinessGain),
          hygiene = max(0.05f, afterCost.hygiene - treat.smudgeAmount * 0.55f),
          chocolateSmudgeLevel = newSmudge,
          reaction = PearlReaction.EATING,
          speechBubble = message,
        ),
        xpGain = treat.xpGain,
        coinGain = coinGain,
        rewardPopup = "+${treat.xpGain} XP",
      )
    }
    scheduleReactionReset(1250L)
    scheduleBubbleClear(2200L)
    saveSoon()
    return true
  }

  fun drinkPearlMilk() {
    soundEngine.playSlurpSip()
    _state.update { current ->
      applyXpAndCoins(
        current.copy(
          hunger = min(1f, current.hunger + 0.18f),
          energy = min(1f, current.energy + 0.12f),
          happiness = min(1f, current.happiness + 0.10f),
          chocolateSmudgeLevel = max(0f, current.chocolateSmudgeLevel - 0.08f),
          reaction = PearlReaction.DRINKING_MILK,
          speechBubble = "Ммм, свежее молочко Тома Перла! 🥛",
        ),
        xpGain = 12,
        coinGain = 2,
        rewardPopup = "+2 🪙 🥛",
      )
    }
    scheduleReactionReset(1700L)
    scheduleBubbleClear(2100L)
    saveSoon()
  }

  // --- Kitchen Cocktail Mixer Actions ---

  fun addChocolateToMixer(treat: ChocolateTreat): Boolean {
    val current = _state.value
    if (current.isBlending || current.readyCocktail != null) return false
    if (current.blenderChocolates.size >= 3) {
      showBubble("В блендере уже максимум (3 шоколадки)!", 1600L)
      return false
    }
    if (current.coins < treat.costCoins) {
      showBubble("Мало монет для золотого шоколада!", 1800L)
      return false
    }
    soundEngine.playBubblePop()
    _state.update {
      it.copy(
        coins = it.coins - treat.costCoins,
        blenderChocolates = it.blenderChocolates + treat,
      )
    }
    return true
  }

  fun toggleYellowWaterInMixer() {
    val current = _state.value
    if (current.isBlending || current.readyCocktail != null) return
    soundEngine.playWaterSplash()
    _state.update { it.copy(blenderHasYellowWater = !it.blenderHasYellowWater) }
  }

  fun toggleMilkInMixer() {
    val current = _state.value
    if (current.isBlending || current.readyCocktail != null) return
    soundEngine.playSlurpSip()
    _state.update { it.copy(blenderHasMilk = !it.blenderHasMilk) }
  }

  fun clearMixer() {
    if (_state.value.isBlending) return
    _state.update {
      it.copy(
        blenderChocolates = emptyList(),
        blenderHasYellowWater = false,
        blenderHasMilk = false,
        readyCocktail = null,
      )
    }
  }

  fun blendCocktail() {
    val current = _state.value
    if (current.isBlending) return
    if (current.blenderChocolates.isEmpty() && !current.blenderHasYellowWater && !current.blenderHasMilk) {
      showBubble("Добавь шоколад, молочко или жёлтую воду!", 1800L)
      return
    }
    soundEngine.playBlenderMix()
    _state.update { it.copy(isBlending = true) }
    blendJob?.cancel()
    blendJob = viewModelScope.launch {
      delay(700L)
      _state.update { now ->
        val cocktail = createCocktailRecipe(
          chocolates = now.blenderChocolates,
          hasYellowWater = now.blenderHasYellowWater,
          hasMilk = now.blenderHasMilk,
        )
        val isNewDiscovery = cocktail.recipeId !in now.discoveredRecipes
        val updatedRecipes = now.discoveredRecipes + cocktail.recipeId
        val discoveryBonus = if (isNewDiscovery) 10 else 0
        now.copy(
          isBlending = false,
          readyCocktail = cocktail,
          discoveredRecipes = updatedRecipes,
          coins = now.coins + discoveryBonus,
          speechBubble = if (isNewDiscovery) {
            "Новый рецепт: ${cocktail.name}! +10 🪙"
          } else {
            "Готово: ${cocktail.name}!"
          },
        )
      }
      scheduleBubbleClear(2400L)
      saveSoon()
    }
  }

  fun feedReadyCocktail() {
    val cocktail = _state.value.readyCocktail ?: return
    when (cocktail.reaction) {
      PearlReaction.COCKTAIL_THICK_PASTE -> soundEngine.playFunnyCough()
      PearlReaction.COCKTAIL_GOLDEN,
      PearlReaction.COCKTAIL_RAINBOW,
      PearlReaction.COCKTAIL_LATTE -> {
        soundEngine.playSlurpSip()
        soundEngine.playSparkleChime()
      }
      else -> soundEngine.playSlurpSip()
    }

    _state.update { stateNow ->
      val nextSmudge = if (cocktail.smudgeGain < 0f) {
        max(0f, stateNow.chocolateSmudgeLevel + cocktail.smudgeGain)
      } else {
        min(1f, stateNow.chocolateSmudgeLevel + cocktail.smudgeGain)
      }
      val nextHygiene = if (cocktail.smudgeGain < 0f) {
        min(1f, stateNow.hygiene + 0.05f)
      } else {
        max(0.05f, stateNow.hygiene - cocktail.smudgeGain * 0.55f)
      }

      applyXpAndCoins(
        stateNow.copy(
          hunger = min(1f, stateNow.hunger + cocktail.hungerGain),
          happiness = min(1f, stateNow.happiness + cocktail.happinessGain),
          energy = (stateNow.energy + cocktail.energyDelta).coerceIn(0.05f, 1f),
          hygiene = nextHygiene,
          chocolateSmudgeLevel = nextSmudge,
          reaction = cocktail.reaction,
          speechBubble = cocktail.reactionLine,
          blenderChocolates = emptyList(),
          blenderHasYellowWater = false,
          blenderHasMilk = false,
          readyCocktail = null,
        ),
        xpGain = cocktail.xpGain,
        coinGain = cocktail.coinBonus,
        rewardPopup = "+${cocktail.coinBonus} 🪙 +${cocktail.xpGain} XP",
      )
    }
    scheduleReactionReset(2200L)
    scheduleBubbleClear(2800L)
    saveSoon()
  }

  private fun createCocktailRecipe(
    chocolates: List<ChocolateTreat>,
    hasYellowWater: Boolean,
    hasMilk: Boolean,
  ): MixedCocktail {
    val uniqueTypes = chocolates.distinct()
    val hasGold = ChocolateTreat.GOLD in chocolates
    val darkCount = chocolates.count { it == ChocolateTreat.DARK }
    val nuttyCount = chocolates.count { it == ChocolateTreat.NUTTY }

    // Milk + Yellow Water + Chocolate -> Creamy Pearl Latte!
    if (hasMilk && hasYellowWater && chocolates.isNotEmpty()) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.LATTE.id,
        name = CocktailRecipeInfo.LATTE.title,
        liquidColor = 0xFFE5B869,
        foamColor = 0xFFFFFDF7,
        hasYellowWater = true,
        hasMilk = true,
        chocolates = chocolates,
        reaction = PearlReaction.COCKTAIL_LATTE,
        reactionLine = "Сливочный Перл-Латте! Молочко + жёлтая вода + 💩 — божественно!",
        hungerGain = 0.50f,
        happinessGain = 0.34f,
        energyDelta = 0.18f,
        smudgeGain = 0.22f,
        xpGain = 36,
        coinBonus = 10,
      )
    }

    // Milk + Chocolate (no yellow water) -> Choco Milk!
    if (hasMilk && !hasYellowWater && chocolates.isNotEmpty()) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.MILK_CHOCO.id,
        name = CocktailRecipeInfo.MILK_CHOCO.title,
        liquidColor = 0xFF8C5A3C,
        foamColor = 0xFFFFF8EE,
        hasYellowWater = false,
        hasMilk = true,
        chocolates = chocolates,
        reaction = PearlReaction.COCKTAIL_MILK_CHOCO,
        reactionLine = "Шоколадное молочко! И усы из пенки!",
        hungerGain = 0.40f,
        happinessGain = 0.28f,
        energyDelta = 0.14f,
        smudgeGain = 0.20f,
        xpGain = 26,
        coinBonus = 6,
      )
    }

    // Only Milk (or Milk + Yellow Water without chocolate)
    if (hasMilk && chocolates.isEmpty()) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.CREAMY.id,
        name = if (hasYellowWater) "Нежный милк-сюрприз" else "Взбитое молочко Перла",
        liquidColor = if (hasYellowWater) 0xFFFFF2A6 else 0xFFFFFDF7,
        foamColor = 0xFFFFFFFF,
        hasYellowWater = hasYellowWater,
        hasMilk = true,
        chocolates = emptyList(),
        reaction = PearlReaction.DRINKING_MILK,
        reactionLine = "Пенное молочко Тома Перла! Вкуснота!",
        hungerGain = 0.24f,
        happinessGain = 0.16f,
        energyDelta = 0.15f,
        smudgeGain = -0.05f,
        xpGain = 14,
        coinBonus = 3,
      )
    }

    if (chocolates.isEmpty() && hasYellowWater) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.PURE_YELLOW.id,
        name = CocktailRecipeInfo.PURE_YELLOW.title,
        liquidColor = 0xFFFFE44D,
        foamColor = 0xFFFFF7C2,
        hasYellowWater = true,
        hasMilk = false,
        chocolates = emptyList(),
        reaction = PearlReaction.COCKTAIL_PURE_YELLOW,
        reactionLine = "Освежает! Добавь ещё 💩-шоколад или молочко!",
        hungerGain = 0.06f,
        happinessGain = 0.05f,
        energyDelta = 0.04f,
        smudgeGain = -0.10f,
        xpGain = 6,
        coinBonus = 1,
      )
    }

    if (!hasYellowWater) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.THICK_PASTE.id,
        name = CocktailRecipeInfo.THICK_PASTE.title,
        liquidColor = 0xFF422212,
        foamColor = 0xFF6B3E26,
        hasYellowWater = false,
        hasMilk = false,
        chocolates = chocolates,
        reaction = PearlReaction.COCKTAIL_THICK_PASTE,
        reactionLine = "Кхе-кхе, слишком густо! Забыл жёлтую воду или молочко!",
        hungerGain = 0.25f,
        happinessGain = 0.04f,
        energyDelta = -0.02f,
        smudgeGain = 0.38f,
        xpGain = 14,
        coinBonus = 2,
      )
    }

    if (uniqueTypes.size >= 3) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.RAINBOW.id,
        name = CocktailRecipeInfo.RAINBOW.title,
        liquidColor = 0xFFD4922A,
        foamColor = 0xFFFFF0A5,
        hasYellowWater = true,
        hasMilk = false,
        chocolates = chocolates,
        reaction = PearlReaction.COCKTAIL_RAINBOW,
        reactionLine = "ВАУ!! Три шоколада с жёлтой водой — это шедевр!",
        hungerGain = 0.55f,
        happinessGain = 0.35f,
        energyDelta = 0.14f,
        smudgeGain = 0.30f,
        xpGain = 42,
        coinBonus = 12,
      )
    }

    if (hasGold) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.GOLDEN.id,
        name = CocktailRecipeInfo.GOLDEN.title,
        liquidColor = 0xFFFFC933,
        foamColor = 0xFFFFF9C4,
        hasYellowWater = true,
        hasMilk = false,
        chocolates = chocolates,
        reaction = PearlReaction.COCKTAIL_GOLDEN,
        reactionLine = "Ого! Золотой коктейль из жёлтой воды! Я сияю!",
        hungerGain = 0.52f,
        happinessGain = 0.38f,
        energyDelta = 0.12f,
        smudgeGain = 0.24f,
        xpGain = 40,
        coinBonus = 14,
      )
    }

    if (darkCount >= 2 || (darkCount == 1 && chocolates.size == 1)) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.HYPER_DARK.id,
        name = CocktailRecipeInfo.HYPER_DARK.title,
        liquidColor = 0xFF6B3E16,
        foamColor = 0xFFFFE57F,
        hasYellowWater = true,
        hasMilk = false,
        chocolates = chocolates,
        reaction = PearlReaction.COCKTAIL_HYPER_DARK,
        reactionLine = "Ух ты! Мощный заряд энергии! Погнали танцевать!",
        hungerGain = 0.38f,
        happinessGain = 0.24f,
        energyDelta = 0.22f,
        smudgeGain = 0.32f,
        xpGain = 28,
        coinBonus = 7,
      )
    }

    if (nuttyCount >= 1) {
      return MixedCocktail(
        recipeId = CocktailRecipeInfo.NUTTY.id,
        name = CocktailRecipeInfo.NUTTY.title,
        liquidColor = 0xFFB87630,
        foamColor = 0xFFFFEE99,
        hasYellowWater = true,
        hasMilk = false,
        chocolates = chocolates,
        reaction = PearlReaction.COCKTAIL_NUTTY,
        reactionLine = "Хрустящий ореховый микс! Пальчики оближешь!",
        hungerGain = 0.42f,
        happinessGain = 0.26f,
        energyDelta = 0.08f,
        smudgeGain = 0.28f,
        xpGain = 26,
        coinBonus = 6,
      )
    }

    return MixedCocktail(
      recipeId = CocktailRecipeInfo.CREAMY.id,
      name = CocktailRecipeInfo.CREAMY.title,
      liquidColor = 0xFFC88A32,
      foamColor = 0xFFFFF3B0,
      hasYellowWater = true,
      hasMilk = false,
      chocolates = chocolates,
      reaction = PearlReaction.COCKTAIL_CREAMY,
      reactionLine = "Ммм! Вкуснейший коктейль из жёлтой воды и шоколада!",
      hungerGain = 0.36f,
      happinessGain = 0.24f,
      energyDelta = 0.06f,
      smudgeGain = 0.25f,
      xpGain = 22,
      coinBonus = 5,
    )
  }

  fun scrubWithSponge(deltaAmount: Float) {
    val now = System.currentTimeMillis()
    if (now - lastBubbleSoundTime > 260L) {
      soundEngine.playBubblePop()
      lastBubbleSoundTime = now
    }
    _state.update { current ->
      val newFoam = min(1f, current.soapFoamLevel + deltaAmount * 0.0028f)
      val newHygiene = min(1f, current.hygiene + deltaAmount * 0.0009f)
      val newSmudge = max(0f, current.chocolateSmudgeLevel - deltaAmount * 0.0014f)
      current.copy(
        soapFoamLevel = newFoam,
        hygiene = newHygiene,
        chocolateSmudgeLevel = newSmudge,
        reaction = PearlReaction.BATH_SOAP,
        speechBubble = if (newFoam > 0.7f) "Сколько пены! Смывай!" else null,
      )
    }
    scheduleReactionReset(700L)
  }

  fun startYellowWaterRinse() {
    if (rinseJob?.isActive == true) return
    soundEngine.playWaterSplash()
    _state.update {
      it.copy(
        isRinsingYellowWater = true,
        reaction = PearlReaction.BATH_RINSE,
        speechBubble = "Тёплая жёлтая водичка!",
      )
    }
    rinseJob = viewModelScope.launch {
      repeat(10) {
        delay(120L)
        _state.update { current ->
          val reducedFoam = max(0f, current.soapFoamLevel - 0.14f)
          val hygieneBoost = if (current.soapFoamLevel > 0.05f) 0.055f else 0.03f
          val reducedSmudge = max(0f, current.chocolateSmudgeLevel - 0.16f)
          current.copy(
            soapFoamLevel = reducedFoam,
            hygiene = min(1f, current.hygiene + hygieneBoost),
            chocolateSmudgeLevel = reducedSmudge,
            happiness = min(1f, current.happiness + 0.01f),
          )
        }
      }
      _state.update { current ->
        val clean = current.hygiene >= 0.95f && current.chocolateSmudgeLevel < 0.05f
        applyXpAndCoins(
          current.copy(
            isRinsingYellowWater = false,
            reaction = PearlReaction.IDLE,
            speechBubble = if (clean) "Чистота как жемчужина!" else "Весь шоколад смыт!",
          ),
          xpGain = 15,
          coinGain = 5,
          rewardPopup = "+5 🪙 🫧",
        )
      }
      scheduleBubbleClear(2000L)
      saveSoon()
    }
  }

  fun toggleSleepLamp() {
    val nextSleeping = !_state.value.isSleeping
    soundEngine.playLampToggle(turningOff = nextSleeping)
    _state.update { current ->
      current.copy(
        isSleeping = nextSleeping,
        reaction = if (nextSleeping) PearlReaction.SLEEPING else PearlReaction.IDLE,
        speechBubble = if (nextSleeping) "Спокойной ночи..." else "Доброе утро!",
      )
    }
    scheduleBubbleClear(1800L)
    saveSoon()
  }

  fun startVoiceListening() {
    if (_state.value.isSleeping) {
      showBubble("Разбуди меня сначала!", 1600L)
      return
    }
    if (!_state.value.hasMicPermission) return
    _state.update {
      it.copy(
        isListening = true,
        isRepeating = false,
        reaction = PearlReaction.LISTENING,
        speechBubble = "Слушаю внимательно...",
      )
    }
    soundEngine.startRecording(
      onAmplitude = { amp ->
        _state.update { it.copy(talkingAmplitude = amp) }
      },
      onMaxDurationReached = {
        stopVoiceListeningAndRepeat()
      },
    )
  }

  fun stopVoiceListeningAndRepeat() {
    if (!_state.value.isListening) return
    soundEngine.stopRecordingAndRepeat(
      onStartRepeat = {
        _state.update {
          it.copy(
            isListening = false,
            isRepeating = true,
            reaction = PearlReaction.TALKING,
            speechBubble = "Повторяю!",
          )
        }
      },
      onAmplitude = { amp ->
        _state.update { it.copy(talkingAmplitude = amp) }
      },
      onFinished = {
        _state.update { current ->
          applyXpAndCoins(
            current.copy(
              isListening = false,
              isRepeating = false,
              talkingAmplitude = 0f,
              happiness = min(1f, current.happiness + 0.06f),
              reaction = PearlReaction.IDLE,
              speechBubble = null,
            ),
            xpGain = 10,
            coinGain = 3,
            rewardPopup = "+3 🪙",
          )
        }
        saveSoon()
      },
    )
  }

  fun speakRandomJoke() {
    if (_state.value.isSleeping) {
      showBubble("Тсс... Сплю!", 1500L)
      return
    }
    val phrase = funnyPhrases.random()
    soundEngine.speakFunnyPhrase(
      phrase = phrase,
      onStart = {
        _state.update {
          it.copy(
            isRepeating = true,
            talkingAmplitude = 0.7f,
            reaction = PearlReaction.TALKING,
            speechBubble = phrase,
          )
        }
      },
      onDone = {
        _state.update { current ->
          applyXpAndCoins(
            current.copy(
              isRepeating = false,
              talkingAmplitude = 0f,
              happiness = min(1f, current.happiness + 0.05f),
              reaction = PearlReaction.IDLE,
            ),
            xpGain = 8,
            coinGain = 2,
          )
        }
        scheduleBubbleClear(1200L)
      },
    )
  }

  // --- Mini-Games ---
  fun openMiniGameChooser() {
    _state.update { it.copy(showMiniGameChooser = true) }
  }

  fun closeMiniGameChooser() {
    _state.update { it.copy(showMiniGameChooser = false) }
  }

  fun launchMiniGame(type: MiniGameType) {
    _state.update { it.copy(showMiniGameChooser = false, activeMiniGame = type) }
  }

  fun closeMiniGame(score: Int, type: MiniGameType) {
    val coinReward = when (type) {
      MiniGameType.CATCH_CHOCOLATE -> score * 3
      MiniGameType.BUBBLE_POP -> score * 2
    }
    val xpReward = score * 4
    if (score > 0) {
      soundEngine.playLevelUp()
    }
    _state.update { current ->
      applyXpAndCoins(
        current.copy(
          activeMiniGame = null,
          happiness = min(1f, current.happiness + score * 0.025f),
          hunger = if (type == MiniGameType.CATCH_CHOCOLATE) min(1f, current.hunger + score * 0.015f) else current.hunger,
          hygiene = if (type == MiniGameType.BUBBLE_POP) min(1f, current.hygiene + score * 0.01f) else current.hygiene,
          speechBubble = if (score > 0) "Супер! Заработано +$coinReward 🪙!" else null,
        ),
        xpGain = xpReward,
        coinGain = coinReward,
        rewardPopup = if (coinReward > 0) "+$coinReward 🪙" else null,
      )
    }
    if (score > 0) scheduleBubbleClear(2500L)
    saveSoon()
  }

  fun playCoinSound() {
    soundEngine.playCoinCatch()
  }

  fun playBubbleMiniPopSound() {
    soundEngine.playBubblePop()
  }

  fun playBombBuzzSound() {
    soundEngine.playBombBuzz()
  }

  fun dismissLevelUp() {
    _state.update { it.copy(levelUpMessage = null) }
  }

  private fun applyXpAndCoins(
    state: PearlState,
    xpGain: Int,
    coinGain: Int,
    rewardPopup: String? = null,
  ): PearlState {
    var xp = state.xp + xpGain
    var level = state.level
    var coins = state.coins + coinGain
    var levelMsg = state.levelUpMessage
    while (xp >= 80 + (level - 1) * 40) {
      xp -= (80 + (level - 1) * 40)
      level++
      coins += 25
      levelMsg = "Уровень $level! +25 монет!"
      soundEngine.playLevelUp()
    }
    if (rewardPopup != null) {
      scheduleRewardClear()
    }
    return state.copy(
      xp = xp,
      level = level,
      coins = coins,
      levelUpMessage = levelMsg,
      floatingReward = rewardPopup ?: state.floatingReward,
    )
  }

  private fun showBubble(text: String, durationMs: Long) {
    _state.update { it.copy(speechBubble = text) }
    scheduleBubbleClear(durationMs)
  }

  private fun scheduleReactionReset(delayMs: Long) {
    reactionResetJob?.cancel()
    reactionResetJob = viewModelScope.launch {
      delay(delayMs)
      _state.update { current ->
        if (current.isSleeping) {
          current.copy(reaction = PearlReaction.SLEEPING)
        } else if (!current.isListening && !current.isRepeating) {
          current.copy(reaction = PearlReaction.IDLE)
        } else {
          current
        }
      }
    }
  }

  private fun scheduleBubbleClear(delayMs: Long) {
    bubbleResetJob?.cancel()
    bubbleResetJob = viewModelScope.launch {
      delay(delayMs)
      _state.update { it.copy(speechBubble = null) }
    }
  }

  private fun scheduleRewardClear() {
    rewardResetJob?.cancel()
    rewardResetJob = viewModelScope.launch {
      delay(1300L)
      _state.update { it.copy(floatingReward = null) }
    }
  }

  private fun saveSoon() {
    viewModelScope.launch {
      repository.saveState(_state.value, lastGiftClaimMs)
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
