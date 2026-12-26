package com.example.game

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.papercrashDataStore by preferencesDataStore(name = "papercrash_prefs")

data class SavedSettings(
    val p1Loadout: PlayerLoadout = PlayerLoadout(PaperSkin.FOX, PaperDye.TERRACOTTA, ShockwaveStyle.DOILY),
    val p2Loadout: PlayerLoadout = PlayerLoadout(PaperSkin.BEETLE, PaperDye.COBALT, ShockwaveStyle.SAWTOOTH),
    val rules: MatchRules = MatchRules(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val P1_SKIN = stringPreferencesKey("p1_skin")
        val P1_DYE = stringPreferencesKey("p1_dye")
        val P1_WAVE = stringPreferencesKey("p1_wave")
        val P2_SKIN = stringPreferencesKey("p2_skin")
        val P2_DYE = stringPreferencesKey("p2_dye")
        val P2_WAVE = stringPreferencesKey("p2_wave")

        val ARENA = stringPreferencesKey("arena")
        val WIN_PRESET = stringPreferencesKey("win_preset")
        val BEST_OF = intPreferencesKey("best_of")
        val GRAVITY_MODE = stringPreferencesKey("gravity_mode")
        val BOUNCINESS = floatPreferencesKey("bounciness")
        val FRICTION = floatPreferencesKey("friction")
        val SLING_POWER = floatPreferencesKey("sling_power")
        val WAVE_FORCE = floatPreferencesKey("wave_force")

        val HAZ_PINWHEEL = booleanPreferencesKey("haz_pinwheel")
        val HAZ_WIND = booleanPreferencesKey("haz_wind")
        val HAZ_SPIKE = booleanPreferencesKey("haz_spike")
        val HAZ_BUMPER = booleanPreferencesKey("haz_bumper")
        val HAZ_SHRINK = booleanPreferencesKey("haz_shrink")

        val SOUND_ON = booleanPreferencesKey("sound_on")
        val HAPTICS_ON = booleanPreferencesKey("haptics_on")
    }

    val settingsFlow: Flow<SavedSettings> = context.papercrashDataStore.data.map { prefs ->
        val p1 = PlayerLoadout(
            skin = enumOrDefault(prefs[Keys.P1_SKIN], PaperSkin.FOX),
            dye = enumOrDefault(prefs[Keys.P1_DYE], PaperDye.TERRACOTTA),
            shockwave = enumOrDefault(prefs[Keys.P1_WAVE], ShockwaveStyle.DOILY),
        )
        val p2 = PlayerLoadout(
            skin = enumOrDefault(prefs[Keys.P2_SKIN], PaperSkin.BEETLE),
            dye = enumOrDefault(prefs[Keys.P2_DYE], PaperDye.COBALT),
            shockwave = enumOrDefault(prefs[Keys.P2_WAVE], ShockwaveStyle.SAWTOOTH),
        )
        val physics = PhysicsConfig(
            gravityMode = enumOrDefault(prefs[Keys.GRAVITY_MODE], GravityMode.FLAT),
            bounciness = (prefs[Keys.BOUNCINESS] ?: 0.92f).coerceIn(0.4f, 1.4f),
            friction = (prefs[Keys.FRICTION] ?: 0.45f).coerceIn(0.1f, 1.0f),
            slingshotPower = (prefs[Keys.SLING_POWER] ?: 1.0f).coerceIn(0.6f, 1.6f),
            shockwaveForce = (prefs[Keys.WAVE_FORCE] ?: 1.05f).coerceIn(0.5f, 1.8f),
        )
        val hazards = HazardConfig(
            pinwheelsEnabled = prefs[Keys.HAZ_PINWHEEL] ?: true,
            windVentsEnabled = prefs[Keys.HAZ_WIND] ?: false,
            origamiSpikesEnabled = prefs[Keys.HAZ_SPIKE] ?: false,
            springBumpersEnabled = prefs[Keys.HAZ_BUMPER] ?: true,
            shrinkingEdgeEnabled = prefs[Keys.HAZ_SHRINK] ?: true,
        )
        val rules = MatchRules(
            arena = enumOrDefault(prefs[Keys.ARENA], ArenaTheme.MEADOW),
            winPreset = enumOrDefault(prefs[Keys.WIN_PRESET], WinPreset.RING_OUT),
            bestOfRounds = (prefs[Keys.BEST_OF] ?: 3).takeIf { it in listOf(3, 5, 7) } ?: 3,
            physics = physics,
            hazards = hazards,
        )
        SavedSettings(
            p1Loadout = p1,
            p2Loadout = p2,
            rules = rules,
            soundEnabled = prefs[Keys.SOUND_ON] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ON] ?: true,
        )
    }

    suspend fun save(settings: SavedSettings) {
        context.papercrashDataStore.edit { p ->
            p[Keys.P1_SKIN] = settings.p1Loadout.skin.name
            p[Keys.P1_DYE] = settings.p1Loadout.dye.name
            p[Keys.P1_WAVE] = settings.p1Loadout.shockwave.name
            p[Keys.P2_SKIN] = settings.p2Loadout.skin.name
            p[Keys.P2_DYE] = settings.p2Loadout.dye.name
            p[Keys.P2_WAVE] = settings.p2Loadout.shockwave.name

            p[Keys.ARENA] = settings.rules.arena.name
            p[Keys.WIN_PRESET] = settings.rules.winPreset.name
            p[Keys.BEST_OF] = settings.rules.bestOfRounds
            p[Keys.GRAVITY_MODE] = settings.rules.physics.gravityMode.name
            p[Keys.BOUNCINESS] = settings.rules.physics.bounciness
            p[Keys.FRICTION] = settings.rules.physics.friction
            p[Keys.SLING_POWER] = settings.rules.physics.slingshotPower
            p[Keys.WAVE_FORCE] = settings.rules.physics.shockwaveForce

            p[Keys.HAZ_PINWHEEL] = settings.rules.hazards.pinwheelsEnabled
            p[Keys.HAZ_WIND] = settings.rules.hazards.windVentsEnabled
            p[Keys.HAZ_SPIKE] = settings.rules.hazards.origamiSpikesEnabled
            p[Keys.HAZ_BUMPER] = settings.rules.hazards.springBumpersEnabled
            p[Keys.HAZ_SHRINK] = settings.rules.hazards.shrinkingEdgeEnabled

            p[Keys.SOUND_ON] = settings.soundEnabled
            p[Keys.HAPTICS_ON] = settings.hapticsEnabled
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
