package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltInk
import com.example.ui.theme.CobaltLight
import com.example.ui.theme.CoralBlush
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralLight
import com.example.ui.theme.MarigoldDark
import com.example.ui.theme.MarigoldFoil
import com.example.ui.theme.MarigoldLight
import com.example.ui.theme.MeadowSurface
import com.example.ui.theme.MulberryDark
import com.example.ui.theme.MulberryLight
import com.example.ui.theme.MulberryPlum
import com.example.ui.theme.SageDark
import com.example.ui.theme.SageFern
import com.example.ui.theme.SageLight
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaDark
import com.example.ui.theme.TerracottaLight
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VoidCanyon
import com.example.ui.theme.VoidMeadow
import com.example.ui.theme.VoidTwilight
import com.example.ui.theme.CanyonSurface

enum class PaperSkin(val displayName: String, val tagLine: String) {
    FOX("Origami Fox", "Sharp ears & snappy tail"),
    BEETLE("Cardstock Beetle", "Heavy horn crest"),
    MOTH("Felt Moth", "Scalloped velvet wings"),
    KOI("Paper Koi", "Layered ribbon fins"),
    OWL("Kraft Owl", "Tufted crown & brass beak"),
    FROG("Accordion Frog", "Springy bouncy cheeks"),
}

enum class PaperDye(
    val displayName: String,
    val primary: Color,
    val highlight: Color,
    val shadow: Color,
) {
    TERRACOTTA("Terracotta", Terracotta, TerracottaLight, TerracottaDark),
    COBALT("Cobalt", CobaltInk, CobaltLight, CobaltDark),
    SAGE("Sage Fern", SageFern, SageLight, SageDark),
    MARIGOLD("Marigold", MarigoldFoil, MarigoldLight, MarigoldDark),
    MULBERRY("Mulberry", MulberryPlum, MulberryLight, MulberryDark),
    CORAL("Coral Blush", CoralBlush, CoralLight, CoralDark),
}

enum class ShockwaveStyle(val displayName: String, val subtitle: String) {
    DOILY("Scalloped Doily", "Soft lace waves"),
    SAWTOOTH("Origami Star", "Sharp paper spikes"),
    STITCHED("Stitched Ripple", "Dashed craft thread"),
    STARBURST("Confetti Burst", "Punched gold stars"),
}

enum class ArenaTheme(
    val displayName: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int,
    val voidColor: Color,
    val edgeTrimColor: Color,
    val centerTint: Color,
    val defaultAccent: Color,
) {
    MEADOW(
        displayName = "Botanical Meadow",
        subtitle = "Daisies & calm sage felt",
        drawableRes = R.drawable.img_arena_meadow_1798260467592,
        voidColor = VoidMeadow,
        edgeTrimColor = Color(0xFFF3E7CE),
        centerTint = MeadowSurface,
        defaultAccent = SageFern,
    ),
    CANYON(
        displayName = "Ember Canyon",
        subtitle = "Gold-foil desert terraces",
        drawableRes = R.drawable.img_arena_canyon_1798260468018,
        voidColor = VoidCanyon,
        edgeTrimColor = Color(0xFFEFC98A),
        centerTint = CanyonSurface,
        defaultAccent = Terracotta,
    ),
    TWILIGHT(
        displayName = "Twilight Theater",
        subtitle = "Cloud stage & foil stars",
        drawableRes = R.drawable.img_arena_twilight_1798260468273,
        voidColor = VoidTwilight,
        edgeTrimColor = Color(0xFFEAE3F8),
        centerTint = TwilightSurface,
        defaultAccent = MulberryPlum,
    ),
}

enum class GravityMode(val displayName: String, val shortLabel: String, val subtitle: String) {
    FLAT("Flat Tabletop", "Flat", "Pure slingshot glide"),
    MAGNET_WELL("Magnet Well", "Magnet", "Gentle pull toward center"),
    REPEL_CORE("Repel Core", "Repel", "Center pushes outward"),
    TILT_DRIFT("Breeze Tilt", "Drift", "Slow rotating air current"),
}

enum class WinPreset(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val startingHearts: Int,
    val allowRingOut: Boolean,
    val rapidPulse: Boolean,
) {
    RING_OUT(
        displayName = "Tear-Out KO",
        shortLabel = "Tear-Out",
        subtitle = "Knock rival off the torn edge",
        startingHearts = 1,
        allowRingOut = true,
        rapidPulse = false,
    ),
    HEART_CLASH(
        displayName = "3-Heart Clash",
        shortLabel = "3 Hearts",
        subtitle = "High-speed slams break hearts",
        startingHearts = 3,
        allowRingOut = true,
        rapidPulse = false,
    ),
    FRENZY(
        displayName = "Shockwave Frenzy",
        shortLabel = "Frenzy",
        subtitle = "Shrinking ring & rapid pulses",
        startingHearts = 2,
        allowRingOut = true,
        rapidPulse = true,
    ),
}

@Immutable
data class PlayerLoadout(
    val skin: PaperSkin = PaperSkin.FOX,
    val dye: PaperDye = PaperDye.TERRACOTTA,
    val shockwave: ShockwaveStyle = ShockwaveStyle.DOILY,
)

@Immutable
data class PhysicsConfig(
    val gravityMode: GravityMode = GravityMode.FLAT,
    val bounciness: Float = 0.92f,     // 0.4f..1.4f
    val friction: Float = 0.45f,       // 0.1f..1.0f
    val slingshotPower: Float = 1.0f,  // 0.6f..1.6f
    val shockwaveForce: Float = 1.05f, // 0.5f..1.8f
)

@Immutable
data class HazardConfig(
    val pinwheelsEnabled: Boolean = true,
    val windVentsEnabled: Boolean = false,
    val origamiSpikesEnabled: Boolean = false,
    val springBumpersEnabled: Boolean = true,
    val shrinkingEdgeEnabled: Boolean = true,
)

@Immutable
data class MatchRules(
    val arena: ArenaTheme = ArenaTheme.MEADOW,
    val winPreset: WinPreset = WinPreset.RING_OUT,
    val bestOfRounds: Int = 3, // 3, 5, 7
    val physics: PhysicsConfig = PhysicsConfig(),
    val hazards: HazardConfig = HazardConfig(),
)

enum class WorkshopTab(val title: String) {
    SKINS("Skins"),
    ARENAS("Arenas"),
    RULES("Rules"),
}

sealed class ScreenRoute {
    data object Home : ScreenRoute()
    data class Workshop(val initialTab: WorkshopTab = WorkshopTab.SKINS, val focusPlayer: Int = 1) : ScreenRoute()
    data object Arena : ScreenRoute()
}

enum class MatchPhase {
    COUNTDOWN,
    PLAYING,
    ROUND_END,
    MATCH_END,
}

enum class PlayerExpression {
    CALM,
    AIMING,
    STUNNED,
    CELEBRATING,
}

data class Vec2(val x: Float = 0f, val y: Float = 0f)

data class TokenState(
    val playerId: Int, // 1 (bottom) or 2 (top)
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val radius: Float = 0.088f, // normalized to arena radius = 1.0f
    val rotationDeg: Float = 0f,
    val angularVel: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val hearts: Int = 1,
    val maxHearts: Int = 1,
    val pulseCharge: Float = 1f, // 0..1
    val invulnTimer: Float = 0f,
    val stunTimer: Float = 0f,
    val fallScale: Float = 1f,
    val isFallen: Boolean = false,
    val isAiming: Boolean = false,
    val activePointerId: Long? = null,
    val aimOriginX: Float = 0f,
    val aimOriginY: Float = 0f,
    val pullX: Float = 0f, // drag vector from origin (opposite of launch)
    val pullY: Float = 0f,
    val chargeRatio: Float = 0f, // 0..1
    val flashAlpha: Float = 0f,
) {
    val expression: PlayerExpression
        get() = when {
            isFallen || stunTimer > 0f -> PlayerExpression.STUNNED
            isAiming && chargeRatio > 0.12f -> PlayerExpression.AIMING
            else -> PlayerExpression.CALM
        }
}

data class ShockwaveRing(
    val id: Long,
    val ownerId: Int,
    val x: Float,
    val y: Float,
    val radius: Float,
    val maxRadius: Float,
    val alpha: Float,
    val style: ShockwaveStyle,
    val color: Color,
    val force: Float,
    val hitP1: Boolean = false,
    val hitP2: Boolean = false,
)

data class PinwheelHazard(
    val x: Float,
    val y: Float,
    val radius: Float,
    val angleDeg: Float,
    val speedDegPerSec: Float,
)

data class BumperHazard(
    val x: Float,
    val y: Float,
    val radius: Float,
    val bounceFlash: Float = 0f,
)

data class SpikeHazard(
    val x: Float,
    val y: Float,
    val radius: Float,
    val cycleOffset: Float,
    val phase: Float = 0f, // 0..1 hidden, warning, active
    val isActive: Boolean = false,
    val isWarning: Boolean = false,
)

data class WindVentHazard(
    val x: Float,
    val y: Float,
    val dirX: Float,
    val dirY: Float,
    val length: Float,
    val width: Float,
    val pulsePhase: Float = 0f,
)

enum class ConfettiShape { TRIANGLE, CIRCLE, STAR, RIBBON }

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val rotationDeg: Float,
    val spinDeg: Float,
    val flipPhase: Float,
    val life: Float,
    val maxLife: Float,
    val color: Color,
    val shape: ConfettiShape,
)

sealed interface GameSfxEvent {
    data class SnapLaunch(val power: Float) : GameSfxEvent
    data class ShockwavePop(val intensity: Float) : GameSfxEvent
    data class CollisionThump(val intensity: Float) : GameSfxEvent
    data class BumperBoing(val intensity: Float) : GameSfxEvent
    data object HeartBreak : GameSfxEvent
    data object PaperRipKO : GameSfxEvent
    data object CountdownTick : GameSfxEvent
    data object CountdownGo : GameSfxEvent
    data object VictoryFanfare : GameSfxEvent
    data object ChargeThreshold : GameSfxEvent
}

data class ArenaSnapshot(
    val frameId: Long = 0L,
    val phase: MatchPhase = MatchPhase.COUNTDOWN,
    val countdownTimer: Float = 2.6f,
    val countdownLabel: String = "3",
    val roundNumber: Int = 1,
    val p1Wins: Int = 0,
    val p2Wins: Int = 0,
    val lastRoundWinner: Int? = null, // 1, 2, or 0 for draw
    val matchWinner: Int? = null,
    val roundTimer: Float = 0f,
    val arenaRadius: Float = 1.0f, // shrinks down toward ~0.58f if enabled
    val p1: TokenState = TokenState(playerId = 1, x = 0f, y = 0.52f),
    val p2: TokenState = TokenState(playerId = 2, x = 0f, y = -0.52f),
    val shockwaves: List<ShockwaveRing> = emptyList(),
    val pinwheels: List<PinwheelHazard> = emptyList(),
    val bumpers: List<BumperHazard> = emptyList(),
    val spikes: List<SpikeHazard> = emptyList(),
    val windVents: List<WindVentHazard> = emptyList(),
    val particles: List<ConfettiParticle> = emptyList(),
    val driftAngleRad: Float = 0f,
    val shakeX: Float = 0f,
    val shakeY: Float = 0f,
    val hitStopTimer: Float = 0f,
)
