package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.FurnitureItem
import com.example.model.PearlAccessory
import com.example.model.PearlState
import kotlin.math.min
import kotlinx.coroutines.flow.first

private val Context.pearlDataStore: DataStore<Preferences> by preferencesDataStore(name = "pearl_pet_state")

class PearlRepository(private val context: Context) {

  private object Keys {
    val HUNGER = floatPreferencesKey("hunger")
    val HYGIENE = floatPreferencesKey("hygiene")
    val ENERGY = floatPreferencesKey("energy")
    val HAPPINESS = floatPreferencesKey("happiness")
    val CHOCOLATE_SMUDGE = floatPreferencesKey("chocolate_smudge")
    val COINS = intPreferencesKey("coins")
    val XP = intPreferencesKey("xp")
    val LEVEL = intPreferencesKey("level")
    val IS_SLEEPING = booleanPreferencesKey("is_sleeping")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val UNLOCKED_ACCESSORIES = stringSetPreferencesKey("unlocked_accessories")
    val EQUIPPED_ACCESSORY = stringPreferencesKey("equipped_accessory")
    val UNLOCKED_FURNITURE = stringSetPreferencesKey("unlocked_furniture")
    val SOFA_STYLE = stringPreferencesKey("sofa_style")
    val WALL_STYLE = stringPreferencesKey("wall_style")
    val BATH_STYLE = stringPreferencesKey("bath_style")
    val BED_STYLE = stringPreferencesKey("bed_style")
    val DISCOVERED_RECIPES = stringSetPreferencesKey("discovered_recipes")
    val LAST_GIFT_MS = longPreferencesKey("last_gift_ms")
    val LAST_UPDATED_MS = longPreferencesKey("last_updated_ms")
  }

  companion object {
    const val GIFT_COOLDOWN_MS = 90_000L
  }

  suspend fun loadState(): Pair<PearlState, Long> {
    val prefs = context.pearlDataStore.data.first()
    val now = System.currentTimeMillis()
    val lastMs = prefs[Keys.LAST_UPDATED_MS] ?: now
    val elapsedMinutes = ((now - lastMs).coerceAtLeast(0L) / 60_000f).coerceAtMost(240f)

    val isSleeping = prefs[Keys.IS_SLEEPING] ?: false
    val savedHunger = prefs[Keys.HUNGER] ?: 0.65f
    val savedHygiene = prefs[Keys.HYGIENE] ?: 0.60f
    val savedEnergy = prefs[Keys.ENERGY] ?: 0.78f
    val savedHappiness = prefs[Keys.HAPPINESS] ?: 0.72f
    val savedSmudge = prefs[Keys.CHOCOLATE_SMUDGE] ?: 0f

    val hunger = (savedHunger - elapsedMinutes * 0.002f).coerceIn(0.15f, 1f)
    val hygiene = (savedHygiene - elapsedMinutes * 0.0015f).coerceIn(0.15f, 1f)
    val happiness = (savedHappiness - elapsedMinutes * 0.002f).coerceIn(0.20f, 1f)
    val energy = if (isSleeping) {
      min(1f, savedEnergy + elapsedMinutes * 0.015f)
    } else {
      (savedEnergy - elapsedMinutes * 0.0015f).coerceIn(0.15f, 1f)
    }

    val unlocked = prefs[Keys.UNLOCKED_ACCESSORIES] ?: setOf(PearlAccessory.NONE.id)
    val equippedId = prefs[Keys.EQUIPPED_ACCESSORY] ?: PearlAccessory.NONE.id
    val equipped = PearlAccessory.entries.firstOrNull { it.id == equippedId } ?: PearlAccessory.NONE

    val defaultFurniture = setOf(
      FurnitureItem.SOFA_CLASSIC.id,
      FurnitureItem.WALL_CREAM.id,
      FurnitureItem.BATH_WHITE.id,
      FurnitureItem.BED_COZY.id,
    )
    val unlockedFurniture = prefs[Keys.UNLOCKED_FURNITURE] ?: defaultFurniture
    val sofa = findFurniture(prefs[Keys.SOFA_STYLE], FurnitureItem.SOFA_CLASSIC)
    val wall = findFurniture(prefs[Keys.WALL_STYLE], FurnitureItem.WALL_CREAM)
    val bath = findFurniture(prefs[Keys.BATH_STYLE], FurnitureItem.BATH_WHITE)
    val bed = findFurniture(prefs[Keys.BED_STYLE], FurnitureItem.BED_COZY)

    val lastGiftMs = prefs[Keys.LAST_GIFT_MS] ?: 0L
    val isGiftReady = (now - lastGiftMs) >= GIFT_COOLDOWN_MS

    val state = PearlState(
      hunger = hunger,
      hygiene = hygiene,
      energy = energy,
      happiness = happiness,
      chocolateSmudgeLevel = savedSmudge.coerceIn(0f, 1f),
      coins = prefs[Keys.COINS] ?: 50,
      xp = prefs[Keys.XP] ?: 0,
      level = prefs[Keys.LEVEL] ?: 1,
      isSleeping = isSleeping,
      soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
      unlockedAccessories = unlocked,
      equippedAccessory = equipped,
      unlockedFurniture = unlockedFurniture,
      sofaStyle = sofa,
      wallStyle = wall,
      bathStyle = bath,
      bedStyle = bed,
      discoveredRecipes = prefs[Keys.DISCOVERED_RECIPES] ?: emptySet(),
      isGiftReady = isGiftReady,
    )
    return state to lastGiftMs
  }

  private fun findFurniture(id: String?, fallback: FurnitureItem): FurnitureItem {
    return FurnitureItem.entries.firstOrNull { it.id == id } ?: fallback
  }

  suspend fun saveState(state: PearlState, lastGiftMs: Long) {
    context.pearlDataStore.edit { prefs ->
      prefs[Keys.HUNGER] = state.hunger
      prefs[Keys.HYGIENE] = state.hygiene
      prefs[Keys.ENERGY] = state.energy
      prefs[Keys.HAPPINESS] = state.happiness
      prefs[Keys.CHOCOLATE_SMUDGE] = state.chocolateSmudgeLevel
      prefs[Keys.COINS] = state.coins
      prefs[Keys.XP] = state.xp
      prefs[Keys.LEVEL] = state.level
      prefs[Keys.IS_SLEEPING] = state.isSleeping
      prefs[Keys.SOUND_ENABLED] = state.soundEnabled
      prefs[Keys.UNLOCKED_ACCESSORIES] = state.unlockedAccessories
      prefs[Keys.EQUIPPED_ACCESSORY] = state.equippedAccessory.id
      prefs[Keys.UNLOCKED_FURNITURE] = state.unlockedFurniture
      prefs[Keys.SOFA_STYLE] = state.sofaStyle.id
      prefs[Keys.WALL_STYLE] = state.wallStyle.id
      prefs[Keys.BATH_STYLE] = state.bathStyle.id
      prefs[Keys.BED_STYLE] = state.bedStyle.id
      prefs[Keys.DISCOVERED_RECIPES] = state.discoveredRecipes
      prefs[Keys.LAST_GIFT_MS] = lastGiftMs
      prefs[Keys.LAST_UPDATED_MS] = System.currentTimeMillis()
    }
  }
}
