package com.example.game

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class AppUiState(
    val route: ScreenRoute = ScreenRoute.Home,
    val workshopTab: WorkshopTab = WorkshopTab.SKINS,
    val workshopFocusPlayer: Int = 1,
    val p1Loadout: PlayerLoadout = PlayerLoadout(PaperSkin.FOX, PaperDye.TERRACOTTA, ShockwaveStyle.DOILY),
    val p2Loadout: PlayerLoadout = PlayerLoadout(PaperSkin.BEETLE, PaperDye.COBALT, ShockwaveStyle.SAWTOOTH),
    val rules: MatchRules = MatchRules(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val isPaused: Boolean = false,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PreferencesRepository(application)
    private val engine = PhysicsEngine()
    private val soundSynth = PaperSoundSynth()

    private val vibrator: Vibrator? = run {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            application.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            application.getSystemService(Vibrator::class.java)
        }
    }

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _arenaState = MutableStateFlow(engine.createInitialArena(MatchRules()))
    val arenaState: StateFlow<ArenaSnapshot> = _arenaState.asStateFlow()

    private var physicsAccumulator = 0f
    private val fixedDt = 1f / 120f

    init {
        viewModelScope.launch {
            val saved = repo.settingsFlow.first()
            soundSynth.enabled = saved.soundEnabled
            _uiState.update {
                it.copy(
                    p1Loadout = saved.p1Loadout,
                    p2Loadout = saved.p2Loadout,
                    rules = saved.rules,
                    soundEnabled = saved.soundEnabled,
                    hapticsEnabled = saved.hapticsEnabled,
                )
            }
        }
    }

    private fun persistCurrent() {
        val cur = _uiState.value
        viewModelScope.launch {
            repo.save(
                SavedSettings(
                    p1Loadout = cur.p1Loadout,
                    p2Loadout = cur.p2Loadout,
                    rules = cur.rules,
                    soundEnabled = cur.soundEnabled,
                    hapticsEnabled = cur.hapticsEnabled,
                ),
            )
        }
    }

    fun navigateHome() {
        _uiState.update { it.copy(route = ScreenRoute.Home, isPaused = false) }
    }

    fun openWorkshop(tab: WorkshopTab = WorkshopTab.SKINS, focusPlayer: Int = 1) {
        _uiState.update {
            it.copy(
                route = ScreenRoute.Workshop(tab, focusPlayer),
                workshopTab = tab,
                workshopFocusPlayer = focusPlayer,
                isPaused = false,
            )
        }
    }

    fun selectWorkshopTab(tab: WorkshopTab) {
        _uiState.update { it.copy(workshopTab = tab) }
    }

    fun selectWorkshopPlayer(playerId: Int) {
        _uiState.update { it.copy(workshopFocusPlayer = playerId) }
    }

    fun startDuel() {
        val cur = _uiState.value
        _arenaState.value = engine.createInitialArena(rules = cur.rules, roundNumber = 1, p1Wins = 0, p2Wins = 0)
        physicsAccumulator = 0f
        _uiState.update { it.copy(route = ScreenRoute.Arena, isPaused = false) }
    }

    fun togglePause() {
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun setPaused(paused: Boolean) {
        _uiState.update { it.copy(isPaused = paused) }
    }

    fun toggleSound() {
        _uiState.update {
            val next = !it.soundEnabled
            soundSynth.enabled = next
            it.copy(soundEnabled = next)
        }
        persistCurrent()
    }

    fun toggleHaptics() {
        _uiState.update { it.copy(hapticsEnabled = !it.hapticsEnabled) }
        persistCurrent()
    }

    fun updatePlayerLoadout(playerId: Int, transform: (PlayerLoadout) -> PlayerLoadout) {
        _uiState.update { state ->
            if (playerId == 1) state.copy(p1Loadout = transform(state.p1Loadout))
            else state.copy(p2Loadout = transform(state.p2Loadout))
        }
        persistCurrent()
    }

    fun updateRules(transform: (MatchRules) -> MatchRules) {
        _uiState.update { it.copy(rules = transform(it.rules)) }
        persistCurrent()
    }

    fun resetDefaults() {
        _uiState.update {
            it.copy(
                rules = MatchRules(),
                p1Loadout = PlayerLoadout(PaperSkin.FOX, PaperDye.TERRACOTTA, ShockwaveStyle.DOILY),
                p2Loadout = PlayerLoadout(PaperSkin.BEETLE, PaperDye.COBALT, ShockwaveStyle.SAWTOOTH),
            )
        }
        persistCurrent()
    }

    fun randomizeRules() {
        val arenas = ArenaTheme.entries
        val presets = WinPreset.entries
        val gravities = GravityMode.entries
        val bestOfs = listOf(3, 5, 7)
        val r = Random
        updateRules {
            MatchRules(
                arena = arenas[r.nextInt(arenas.size)],
                winPreset = presets[r.nextInt(presets.size)],
                bestOfRounds = bestOfs[r.nextInt(bestOfs.size)],
                physics = PhysicsConfig(
                    gravityMode = gravities[r.nextInt(gravities.size)],
                    bounciness = ((0.6f + r.nextFloat() * 0.8f) * 20).toInt() / 20f,
                    friction = ((0.15f + r.nextFloat() * 0.8f) * 20).toInt() / 20f,
                    slingshotPower = ((0.75f + r.nextFloat() * 0.8f) * 20).toInt() / 20f,
                    shockwaveForce = ((0.7f + r.nextFloat() * 1.0f) * 20).toInt() / 20f,
                ),
                hazards = HazardConfig(
                    pinwheelsEnabled = r.nextBoolean(),
                    windVentsEnabled = r.nextBoolean(),
                    origamiSpikesEnabled = r.nextBoolean(),
                    springBumpersEnabled = r.nextBoolean(),
                    shrinkingEdgeEnabled = r.nextBoolean(),
                ),
            )
        }
        triggerHaptic(18L, 120)
    }

    // --- Real-time Arena Input & Simulation ---

    fun onFrameTick(deltaSeconds: Float) {
        val curUi = _uiState.value
        if (curUi.route != ScreenRoute.Arena || curUi.isPaused) return

        val clamped = deltaSeconds.coerceIn(0f, 0.05f)
        physicsAccumulator += clamped
        var state = _arenaState.value
        var steps = 0
        while (physicsAccumulator >= fixedDt && steps < 6) {
            state = engine.step(
                current = state,
                rawDt = fixedDt,
                rules = curUi.rules,
                p1Loadout = curUi.p1Loadout,
                p2Loadout = curUi.p2Loadout,
                onSfx = ::handleSfxAndHaptics,
            )
            physicsAccumulator -= fixedDt
            steps++
        }
        _arenaState.value = state
    }

    fun onPointerDown(playerId: Int, pointerId: Long, normX: Float, normY: Float) {
        if (_uiState.value.isPaused) return
        _arenaState.value = engine.startAim(_arenaState.value, playerId, pointerId, normX, normY)
    }

    fun onPointerMove(playerId: Int, pointerId: Long, normX: Float, normY: Float) {
        if (_uiState.value.isPaused) return
        _arenaState.value = engine.updateAim(_arenaState.value, playerId, pointerId, normX, normY, ::handleSfxAndHaptics)
    }

    fun onPointerUp(playerId: Int, pointerId: Long) {
        val ui = _uiState.value
        if (ui.isPaused) return
        _arenaState.value = engine.releaseAim(
            state = _arenaState.value,
            playerId = playerId,
            pointerId = pointerId,
            rules = ui.rules,
            p1Loadout = ui.p1Loadout,
            p2Loadout = ui.p2Loadout,
            onSfx = ::handleSfxAndHaptics,
        )
    }

    fun onTriggerPulse(playerId: Int) {
        val ui = _uiState.value
        if (ui.isPaused) return
        _arenaState.value = engine.triggerPulse(
            state = _arenaState.value,
            playerId = playerId,
            rules = ui.rules,
            p1Loadout = ui.p1Loadout,
            p2Loadout = ui.p2Loadout,
            onSfx = ::handleSfxAndHaptics,
        )
    }

    private fun handleSfxAndHaptics(event: GameSfxEvent) {
        soundSynth.play(event)
        when (event) {
            is GameSfxEvent.ChargeThreshold -> triggerHaptic(14L, 110)
            is GameSfxEvent.SnapLaunch -> triggerHaptic(22L, (100 + event.power * 130).toInt())
            is GameSfxEvent.ShockwavePop -> triggerHaptic(45L, 220)
            is GameSfxEvent.CollisionThump -> triggerHaptic(28L, (90 + event.intensity * 150).toInt())
            is GameSfxEvent.BumperBoing -> triggerHaptic(20L, 140)
            GameSfxEvent.HeartBreak -> triggerHaptic(55L, 240)
            GameSfxEvent.PaperRipKO -> triggerHaptic(90L, 255)
            GameSfxEvent.CountdownTick -> triggerHaptic(15L, 80)
            GameSfxEvent.CountdownGo -> triggerHaptic(32L, 180)
            GameSfxEvent.VictoryFanfare -> triggerHaptic(75L, 220)
        }
    }

    private fun triggerHaptic(durationMs: Long, amplitude: Int) {
        if (!_uiState.value.hapticsEnabled) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)),
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    }
}
