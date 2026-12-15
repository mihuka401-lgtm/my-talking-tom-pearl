package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class RoomType(@StringRes val labelRes: Int) {
  LIVING(R.string.room_living),
  KITCHEN(R.string.room_kitchen),
  BATH(R.string.room_bath),
  BEDROOM(R.string.room_bedroom),
}

enum class PearlReaction {
  IDLE,
  HAPPY_PET,
  POKED,
  EATING,
  DRINKING_MILK,
  BATH_SOAP,
  BATH_RINSE,
  SLEEPING,
  LISTENING,
  TALKING,
  COCKTAIL_CREAMY,
  COCKTAIL_HYPER_DARK,
  COCKTAIL_NUTTY,
  COCKTAIL_GOLDEN,
  COCKTAIL_RAINBOW,
  COCKTAIL_THICK_PASTE,
  COCKTAIL_PURE_YELLOW,
  COCKTAIL_MILK_CHOCO,
  COCKTAIL_LATTE,
}

enum class PearlAccessory(
  val id: String,
  val title: String,
  val emoji: String,
  val priceCoins: Int,
) {
  NONE("none", "Без стиля", "🙂", 0),
  SUNGLASSES("sunglasses", "Крутые очки", "😎", 25),
  PARTY_HAT("party_hat", "Колпак", "🎉", 35),
  MUSTACHE("mustache", "Усы джентльмена", "🥸", 40),
  PIRATE_PATCH("pirate_patch", "Повязка пирата", "🏴‍☠️", 45),
  HEADPHONES("headphones", "Наушники", "🎧", 55),
  CROWN("crown", "Корона Перла", "👑", 60),
  COWBOY_HAT("cowboy_hat", "Шляпа ковбоя", "🤠", 70),
  HALO("halo", "Нимб ангела", "😇", 80),
}

enum class FurnitureCategory(val title: String) {
  SOFA("Диван в гостиной"),
  WALL("Обои и ковёр"),
  BATH("Ванна"),
  BED("Кровать в спальне"),
}

enum class FurnitureItem(
  val id: String,
  val category: FurnitureCategory,
  val title: String,
  val emoji: String,
  val priceCoins: Int,
  val primaryColor: Long,
  val secondaryColor: Long,
) {
  // Sofas
  SOFA_CLASSIC("sofa_classic", FurnitureCategory.SOFA, "Уютный диван", "🛋️", 0, 0xFFE76F51, 0xFFF4A261),
  SOFA_ROYAL("sofa_royal", FurnitureCategory.SOFA, "Королевский бархат", "👑", 50, 0xFF6A1B9A, 0xFFFFCA28),
  SOFA_NEON("sofa_neon", FurnitureCategory.SOFA, "Геймерский диван", "🎮", 85, 0xFF1A237E, 0xFF00E5FF),
  SOFA_GOLD("sofa_gold", FurnitureCategory.SOFA, "Золотой диван", "✨", 130, 0xFFD49200, 0xFFFFF59D),

  // Living Room Wall & Rug
  WALL_CREAM("wall_cream", FurnitureCategory.WALL, "Тёплый крем", "🏡", 0, 0xFFFFF3DC, 0xFF2EC4B6),
  WALL_MINT("wall_mint", FurnitureCategory.WALL, "Мятный лофт", "🌿", 45, 0xFFE0F7FA, 0xFFFB8500),
  WALL_SPACE("wall_space", FurnitureCategory.WALL, "Космос", "🌌", 90, 0xFF1E2B58, 0xFFFFB703),

  // Bathtubs
  BATH_WHITE("bath_white", FurnitureCategory.BATH, "Белая классика", "🛁", 0, 0xFFFFFFFF, 0xFFE0ECEF),
  BATH_PINK("bath_pink", FurnitureCategory.BATH, "Розовый спа", "🌸", 60, 0xFFFCE4EC, 0xFFF48FB1),
  BATH_GOLD("bath_gold", FurnitureCategory.BATH, "Золотое джакузи", "🌟", 75, 0xFFFFF8E1, 0xFFFFCA28),

  // Beds
  BED_COZY("bed_cozy", FurnitureCategory.BED, "Уютный плед", "🛏️", 0, 0xFFAB47BC, 0xFF7B1FA2),
  BED_ROYAL("bed_royal", FurnitureCategory.BED, "Королевская кровать", "🏰", 70, 0xFFC62828, 0xFFFFD54F),
  BED_CYBER("bed_cyber", FurnitureCategory.BED, "Космо-капсула", "🚀", 100, 0xFF00838F, 0xFF80DEEA),
}

enum class ShopBooster(
  val id: String,
  val title: String,
  val desc: String,
  val emoji: String,
  val priceCoins: Int,
) {
  MAGIC_MILK("magic_milk", "Супер-молочко", "+50% сытости и +35% бодрости", "🥛", 18),
  FOAM_BOMB("foam_bomb", "Спа-бомбочка", "100% чистота и смывает весь шоколад", "🫧", 15),
  ENERGY_BOLT("energy_bolt", "Эликсир бодрости", "+60% бодрости и +20% радости", "⚡", 20),
  LUCKY_CHEST("lucky_chest", "Счастливый сундук", "Случайный приз от 10 до 75 монет!", "🎁", 30),
}

enum class MiniGameType {
  CATCH_CHOCOLATE,
  BUBBLE_POP,
}

enum class ChocolateTreat(
  val id: String,
  @StringRes val labelRes: Int,
  val baseColor: Long,
  val highlightColor: Long,
  val toppingColor: Long?,
  val hasGoldenSparkle: Boolean,
  val hungerGain: Float,
  val happinessGain: Float,
  val smudgeAmount: Float,
  val xpGain: Int,
  val costCoins: Int,
) {
  MILK(
    id = "milk",
    labelRes = R.string.treat_milk_choco,
    baseColor = 0xFF7B4423,
    highlightColor = 0xFFA4643E,
    toppingColor = null,
    hasGoldenSparkle = false,
    hungerGain = 0.22f,
    happinessGain = 0.08f,
    smudgeAmount = 0.24f,
    xpGain = 12,
    costCoins = 0,
  ),
  DARK(
    id = "dark",
    labelRes = R.string.treat_dark_choco,
    baseColor = 0xFF422212,
    highlightColor = 0xFF6B3E26,
    toppingColor = 0xFFFAF0E6,
    hasGoldenSparkle = false,
    hungerGain = 0.28f,
    happinessGain = 0.12f,
    smudgeAmount = 0.30f,
    xpGain = 15,
    costCoins = 0,
  ),
  NUTTY(
    id = "nutty",
    labelRes = R.string.treat_nutty_choco,
    baseColor = 0xFF6A381D,
    highlightColor = 0xFF915532,
    toppingColor = 0xFFE6BE8A,
    hasGoldenSparkle = false,
    hungerGain = 0.34f,
    happinessGain = 0.15f,
    smudgeAmount = 0.28f,
    xpGain = 18,
    costCoins = 0,
  ),
  GOLD(
    id = "gold",
    labelRes = R.string.treat_gold_choco,
    baseColor = 0xFF8C5319,
    highlightColor = 0xFFFFD166,
    toppingColor = 0xFFFFE566,
    hasGoldenSparkle = true,
    hungerGain = 0.45f,
    happinessGain = 0.25f,
    smudgeAmount = 0.22f,
    xpGain = 25,
    costCoins = 5,
  ),
}

enum class CocktailRecipeInfo(
  val id: String,
  val title: String,
  val hint: String,
  val emoji: String,
) {
  CREAMY("creamy", "Жёлто-шоколадный шейк", "Молочный 💩 + Жёлтая вода", "🥤"),
  HYPER_DARK("hyper_dark", "Тёмный Энерджи-Шоко", "Тёмный 💩 + Жёлтая вода", "⚡"),
  NUTTY("nutty", "Орехово-жёлтый смузи", "С орехами 💩 + Жёлтая вода", "🥜"),
  GOLDEN("golden", "Королевский Перл-Шейк", "Золотой 💩 + Жёлтая вода", "👑"),
  RAINBOW("rainbow", "Мега-ассорти 3 в 1", "3 разных 💩 + Жёлтая вода", "🌈"),
  MILK_CHOCO("milk_choco", "Шоко-Молочко Перла", "Молочко 🥛 + Шоколад 💩", "🍫"),
  LATTE("latte", "Сливочный Перл-Латте", "Молочко 🥛 + Жёлтая вода + 💩", "☕"),
  THICK_PASTE("thick_paste", "Густая 💩-паста", "Шоколад без воды и молочка", "😵"),
  PURE_YELLOW("pure_yellow", "Чистая жёлтая водичка", "Только жёлтая вода", "💧"),
}

data class MixedCocktail(
  val recipeId: String,
  val name: String,
  val liquidColor: Long,
  val foamColor: Long,
  val hasYellowWater: Boolean,
  val hasMilk: Boolean,
  val chocolates: List<ChocolateTreat>,
  val reaction: PearlReaction,
  val reactionLine: String,
  val hungerGain: Float,
  val happinessGain: Float,
  val energyDelta: Float,
  val smudgeGain: Float,
  val xpGain: Int,
  val coinBonus: Int,
)

data class PearlState(
  val hunger: Float = 0.65f,
  val hygiene: Float = 0.60f,
  val energy: Float = 0.78f,
  val happiness: Float = 0.72f,
  val chocolateSmudgeLevel: Float = 0f,
  val coins: Int = 50,
  val xp: Int = 0,
  val level: Int = 1,
  val currentRoom: RoomType = RoomType.LIVING,
  val isSleeping: Boolean = false,
  val soapFoamLevel: Float = 0f,
  val isRinsingYellowWater: Boolean = false,
  val reaction: PearlReaction = PearlReaction.IDLE,
  val speechBubble: String? = null,
  val isListening: Boolean = false,
  val isRepeating: Boolean = false,
  val talkingAmplitude: Float = 0f,
  val activeMiniGame: MiniGameType? = null,
  val showMiniGameChooser: Boolean = false,
  val showWardrobe: Boolean = false,
  val showRecipeBook: Boolean = false,
  val hasMicPermission: Boolean = false,
  val levelUpMessage: String? = null,
  val floatingReward: String? = null,
  val soundEnabled: Boolean = true,
  val isGiftReady: Boolean = true,
  // Wardrobe & Furniture & Recipes
  val unlockedAccessories: Set<String> = setOf(PearlAccessory.NONE.id),
  val equippedAccessory: PearlAccessory = PearlAccessory.NONE,
  val unlockedFurniture: Set<String> = setOf(
    FurnitureItem.SOFA_CLASSIC.id,
    FurnitureItem.WALL_CREAM.id,
    FurnitureItem.BATH_WHITE.id,
    FurnitureItem.BED_COZY.id,
  ),
  val sofaStyle: FurnitureItem = FurnitureItem.SOFA_CLASSIC,
  val wallStyle: FurnitureItem = FurnitureItem.WALL_CREAM,
  val bathStyle: FurnitureItem = FurnitureItem.BATH_WHITE,
  val bedStyle: FurnitureItem = FurnitureItem.BED_COZY,
  val discoveredRecipes: Set<String> = emptySet(),
  // Kitchen Cocktail Mixer state
  val blenderChocolates: List<ChocolateTreat> = emptyList(),
  val blenderHasYellowWater: Boolean = false,
  val blenderHasMilk: Boolean = false,
  val isBlending: Boolean = false,
  val readyCocktail: MixedCocktail? = null,
) {
  val xpThreshold: Int
    get() = 80 + (level - 1) * 40

  val dirtinessLevel: Float
    get() = maxOf((1f - hygiene).coerceIn(0f, 1f), chocolateSmudgeLevel.coerceIn(0f, 1f))

  val moodLabel: String
    get() = when {
      isSleeping -> "Спит 😴"
      dirtinessLevel > 0.55f -> "Грязнуля 🛁"
      hunger < 0.30f -> "Голоден 💩"
      energy < 0.30f -> "Устал 🥱"
      happiness > 0.80f -> "Счастлив 😍"
      else -> "Бодрячком 😎"
    }
}
