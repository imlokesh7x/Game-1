package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrassShine
import com.example.ui.theme.PaperWhite
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Deterministic fixed-timestep 2D real-time physics engine for Papercrash.
 * All coordinates are normalized around the arena center (0, 0) where the full circular
 * diorama island has radius = 1.0f. Player 1 starts at bottom (+y) and Player 2 at top (-y).
 */
class PhysicsEngine {

    private var nextShockwaveId = 1L
    private var lastCountdownBeep = 4
    private var shakeIntensity = 0f

    private val maxPullDistance = 0.48f
    private val superChargeThreshold = 0.68f
    private val baseLaunchSpeed = 2.65f

    fun createInitialArena(
        rules: MatchRules,
        roundNumber: Int = 1,
        p1Wins: Int = 0,
        p2Wins: Int = 0,
    ): ArenaSnapshot {
        lastCountdownBeep = 4
        shakeIntensity = 0f
        val hearts = rules.winPreset.startingHearts
        val pinwheels = if (rules.hazards.pinwheelsEnabled) {
            listOf(
                PinwheelHazard(x = -0.44f, y = 0f, radius = 0.125f, angleDeg = 18f, speedDegPerSec = 105f),
                PinwheelHazard(x = 0.44f, y = 0f, radius = 0.125f, angleDeg = 64f, speedDegPerSec = -105f),
            )
        } else emptyList()

        val bumpers = if (rules.hazards.springBumpersEnabled) {
            if (rules.hazards.pinwheelsEnabled) {
                listOf(
                    BumperHazard(x = 0f, y = 0f, radius = 0.105f),
                )
            } else {
                listOf(
                    BumperHazard(x = -0.36f, y = 0f, radius = 0.095f),
                    BumperHazard(x = 0f, y = 0f, radius = 0.11f),
                    BumperHazard(x = 0.36f, y = 0f, radius = 0.095f),
                )
            }
        } else emptyList()

        val spikes = if (rules.hazards.origamiSpikesEnabled) {
            listOf(
                SpikeHazard(x = -0.46f, y = -0.34f, radius = 0.088f, cycleOffset = 0.0f),
                SpikeHazard(x = 0.46f, y = 0.34f, radius = 0.088f, cycleOffset = 0.5f),
            )
        } else emptyList()

        val windVents = if (rules.hazards.windVentsEnabled) {
            listOf(
                WindVentHazard(x = -0.82f, y = -0.24f, dirX = 1f, dirY = 0f, length = 0.85f, width = 0.24f),
                WindVentHazard(x = 0.82f, y = 0.24f, dirX = -1f, dirY = 0f, length = 0.85f, width = 0.24f),
            )
        } else emptyList()

        return ArenaSnapshot(
            frameId = 0L,
            phase = MatchPhase.COUNTDOWN,
            countdownTimer = 2.4f,
            countdownLabel = "3",
            roundNumber = roundNumber,
            p1Wins = p1Wins,
            p2Wins = p2Wins,
            lastRoundWinner = null,
            matchWinner = null,
            roundTimer = 0f,
            arenaRadius = 1.0f,
            p1 = TokenState(playerId = 1, x = 0f, y = 0.56f, hearts = hearts, maxHearts = hearts),
            p2 = TokenState(playerId = 2, x = 0f, y = -0.56f, hearts = hearts, maxHearts = hearts, rotationDeg = 180f),
            pinwheels = pinwheels,
            bumpers = bumpers,
            spikes = spikes,
            windVents = windVents,
        )
    }

    fun startAim(
        state: ArenaSnapshot,
        playerId: Int,
        pointerId: Long,
        normX: Float,
        normY: Float,
    ): ArenaSnapshot {
        if (state.phase != MatchPhase.PLAYING && state.phase != MatchPhase.COUNTDOWN) return state
        val token = if (playerId == 1) state.p1 else state.p2
        if (token.isFallen || token.activePointerId != null) return state
        val updated = token.copy(
            isAiming = true,
            activePointerId = pointerId,
            aimOriginX = normX,
            aimOriginY = normY,
            pullX = 0f,
            pullY = 0f,
            chargeRatio = 0f,
        )
        return if (playerId == 1) state.copy(p1 = updated) else state.copy(p2 = updated)
    }

    fun updateAim(
        state: ArenaSnapshot,
        playerId: Int,
        pointerId: Long,
        normX: Float,
        normY: Float,
        onSfx: (GameSfxEvent) -> Unit,
    ): ArenaSnapshot {
        val token = if (playerId == 1) state.p1 else state.p2
        if (!token.isAiming || token.activePointerId != pointerId) return state
        var dx = normX - token.aimOriginX
        var dy = normY - token.aimOriginY
        val dist = hypot(dx, dy)
        if (dist > maxPullDistance) {
            dx = (dx / dist) * maxPullDistance
            dy = (dy / dist) * maxPullDistance
        }
        val ratio = (hypot(dx, dy) / maxPullDistance).coerceIn(0f, 1f)
        if (token.chargeRatio < superChargeThreshold && ratio >= superChargeThreshold) {
            onSfx(GameSfxEvent.ChargeThreshold)
        }
        // Subtle squash anticipation while stretching slingshot
        val squash = 1f - ratio * 0.14f
        val stretch = 1f + ratio * 0.16f
        val angle = if (dist > 0.02f) (atan2(-dy, -dx) * 180f / PI.toFloat()) + 90f else token.rotationDeg
        val updated = token.copy(
            pullX = dx,
            pullY = dy,
            chargeRatio = ratio,
            scaleX = squash,
            scaleY = stretch,
            rotationDeg = angle,
        )
        return if (playerId == 1) state.copy(p1 = updated) else state.copy(p2 = updated)
    }

    fun releaseAim(
        state: ArenaSnapshot,
        playerId: Int,
        pointerId: Long,
        rules: MatchRules,
        p1Loadout: PlayerLoadout,
        p2Loadout: PlayerLoadout,
        onSfx: (GameSfxEvent) -> Unit,
    ): ArenaSnapshot {
        val token = if (playerId == 1) state.p1 else state.p2
        if (!token.isAiming || token.activePointerId != pointerId) return state

        val ratio = token.chargeRatio
        val clearAim = token.copy(
            isAiming = false,
            activePointerId = null,
            pullX = 0f,
            pullY = 0f,
            chargeRatio = 0f,
            scaleX = 1f,
            scaleY = 1f,
        )

        // Allow aiming during countdown, only fire once PLAYING
        if (state.phase != MatchPhase.PLAYING || ratio < 0.08f || token.isFallen) {
            return if (playerId == 1) state.copy(p1 = clearAim) else state.copy(p2 = clearAim)
        }

        val pullLen = hypot(token.pullX, token.pullY).coerceAtLeast(0.001f)
        val launchDirX = -token.pullX / pullLen
        val launchDirY = -token.pullY / pullLen
        val launchSpeed = baseLaunchSpeed * ratio * rules.physics.slingshotPower

        val launched = clearAim.copy(
            vx = token.vx * 0.25f + launchDirX * launchSpeed,
            vy = token.vy * 0.25f + launchDirY * launchSpeed,
            scaleX = 0.80f,
            scaleY = 1.28f,
            rotationDeg = (atan2(launchDirY, launchDirX) * 180f / PI.toFloat()) + 90f,
            angularVel = if (ratio > 0.5f) (Random.nextFloat() - 0.5f) * 140f else 0f,
        )

        var newState = if (playerId == 1) state.copy(p1 = launched) else state.copy(p2 = launched)
        onSfx(GameSfxEvent.SnapLaunch(ratio))

        val loadout = if (playerId == 1) p1Loadout else p2Loadout
        // Spawn launch confetti puff
        newState = newState.copy(
            particles = (newState.particles + spawnConfetti(
                x = token.x,
                y = token.y,
                count = if (ratio >= superChargeThreshold) 12 else 5,
                baseColor = loadout.dye.primary,
                accentColor = BrassShine,
                speed = 0.55f + ratio * 0.65f,
            )).takeLast(140),
        )

        // High-charge release unleashes a tactile cut-paper shockwave blast!
        if (ratio >= superChargeThreshold) {
            newState = spawnShockwave(
                state = newState,
                ownerId = playerId,
                x = token.x,
                y = token.y,
                maxRadius = 0.52f + ratio * 0.20f,
                force = 1.45f * rules.physics.shockwaveForce,
                loadout = loadout,
            )
            shakeIntensity = max(shakeIntensity, 0.018f)
            onSfx(GameSfxEvent.ShockwavePop(ratio))
        }

        return newState
    }

    fun triggerPulse(
        state: ArenaSnapshot,
        playerId: Int,
        rules: MatchRules,
        p1Loadout: PlayerLoadout,
        p2Loadout: PlayerLoadout,
        onSfx: (GameSfxEvent) -> Unit,
    ): ArenaSnapshot {
        if (state.phase != MatchPhase.PLAYING) return state
        val token = if (playerId == 1) state.p1 else state.p2
        if (token.isFallen || token.pulseCharge < 0.999f) return state
        val loadout = if (playerId == 1) p1Loadout else p2Loadout

        val updated = token.copy(
            pulseCharge = 0f,
            scaleX = 1.32f,
            scaleY = 1.32f,
            flashAlpha = 0.65f,
        )
        var newState = if (playerId == 1) state.copy(p1 = updated) else state.copy(p2 = updated)
        newState = spawnShockwave(
            state = newState,
            ownerId = playerId,
            x = token.x,
            y = token.y,
            maxRadius = 0.72f,
            force = 2.05f * rules.physics.shockwaveForce,
            loadout = loadout,
        )
        newState = newState.copy(
            particles = (newState.particles + spawnConfetti(
                x = token.x,
                y = token.y,
                count = 16,
                baseColor = loadout.dye.highlight,
                accentColor = PaperWhite,
                speed = 1.15f,
            )).takeLast(140),
        )
        shakeIntensity = max(shakeIntensity, 0.028f)
        onSfx(GameSfxEvent.ShockwavePop(1f))
        return newState
    }

    private fun spawnShockwave(
        state: ArenaSnapshot,
        ownerId: Int,
        x: Float,
        y: Float,
        maxRadius: Float,
        force: Float,
        loadout: PlayerLoadout,
    ): ArenaSnapshot {
        val ring = ShockwaveRing(
            id = nextShockwaveId++,
            ownerId = ownerId,
            x = x,
            y = y,
            radius = 0.09f,
            maxRadius = maxRadius,
            alpha = 0.95f,
            style = loadout.shockwave,
            color = loadout.dye.primary,
            force = force,
        )
        return state.copy(shockwaves = state.shockwaves + ring)
    }

    fun step(
        current: ArenaSnapshot,
        rawDt: Float,
        rules: MatchRules,
        p1Loadout: PlayerLoadout,
        p2Loadout: PlayerLoadout,
        onSfx: (GameSfxEvent) -> Unit,
    ): ArenaSnapshot {
        val dt = rawDt.coerceIn(0f, 0.03f)
        var s = current.copy(frameId = current.frameId + 1L)

        // Decay screen shake even during hit-stop
        shakeIntensity = max(0f, shakeIntensity - dt * 0.14f)
        val sx = if (shakeIntensity > 0.001f) (Random.nextFloat() * 2f - 1f) * shakeIntensity else 0f
        val sy = if (shakeIntensity > 0.001f) (Random.nextFloat() * 2f - 1f) * shakeIntensity else 0f
        s = s.copy(shakeX = sx, shakeY = sy)

        // Update confetti particles regardless of phase so victories stay joyful
        s = s.copy(
            particles = s.particles.mapNotNull { p ->
                val nl = p.life - dt
                if (nl <= 0f) null
                else p.copy(
                    x = p.x + p.vx * dt,
                    y = p.y + p.vy * dt,
                    vx = p.vx * (1f - dt * 2.1f),
                    vy = p.vy * (1f - dt * 2.1f),
                    rotationDeg = p.rotationDeg + p.spinDeg * dt,
                    flipPhase = p.flipPhase + dt * 9f,
                    life = nl,
                )
            },
        )

        // Hit-stop micro-freeze for crunchy impact feel
        if (s.hitStopTimer > 0f) {
            return s.copy(hitStopTimer = max(0f, s.hitStopTimer - dt))
        }

        // Countdown phase
        if (s.phase == MatchPhase.COUNTDOWN) {
            val nextTimer = s.countdownTimer - dt
            val stepNum = when {
                nextTimer > 1.6f -> 3
                nextTimer > 0.8f -> 2
                nextTimer > 0.0f -> 1
                else -> 0
            }
            if (stepNum != lastCountdownBeep) {
                lastCountdownBeep = stepNum
                if (stepNum > 0) onSfx(GameSfxEvent.CountdownTick) else onSfx(GameSfxEvent.CountdownGo)
            }
            return if (nextTimer <= 0f) {
                s.copy(
                    phase = MatchPhase.PLAYING,
                    countdownTimer = 0f,
                    countdownLabel = "SNAP!",
                )
            } else {
                s.copy(
                    countdownTimer = nextTimer,
                    countdownLabel = stepNum.toString(),
                )
            }
        }

        // Round End pause before next round or match victory
        if (s.phase == MatchPhase.ROUND_END) {
            val nextTimer = s.countdownTimer - dt
            return if (nextTimer <= 0f) {
                val neededWins = (rules.bestOfRounds / 2) + 1
                when {
                    s.p1Wins >= neededWins -> {
                        onSfx(GameSfxEvent.VictoryFanfare)
                        s.copy(phase = MatchPhase.MATCH_END, matchWinner = 1, countdownTimer = 0f)
                    }
                    s.p2Wins >= neededWins -> {
                        onSfx(GameSfxEvent.VictoryFanfare)
                        s.copy(phase = MatchPhase.MATCH_END, matchWinner = 2, countdownTimer = 0f)
                    }
                    else -> createInitialArena(
                        rules = rules,
                        roundNumber = s.roundNumber + 1,
                        p1Wins = s.p1Wins,
                        p2Wins = s.p2Wins,
                    )
                }
            } else {
                s.copy(countdownTimer = nextTimer)
            }
        }

        if (s.phase == MatchPhase.MATCH_END) return s

        // --- PLAYING ---
        val newRoundTimer = s.roundTimer + dt
        val pulseRechargeRate = if (rules.winPreset.rapidPulse) 0.42f else 0.22f
        val shrinkEnabled = rules.hazards.shrinkingEdgeEnabled || rules.winPreset == WinPreset.FRENZY
        val targetMinRadius = if (rules.winPreset == WinPreset.FRENZY) 0.56f else 0.64f
        val arenaRadius = if (shrinkEnabled && newRoundTimer > 5f) {
            max(targetMinRadius, 1.0f - (newRoundTimer - 5f) * 0.014f)
        } else {
            s.arenaRadius
        }

        // Rotate breeze drift vector
        val driftAngle = s.driftAngleRad + dt * 0.55f

        var p1 = integrateToken(s.p1, dt, rules, pulseRechargeRate, driftAngle)
        var p2 = integrateToken(s.p2, dt, rules, pulseRechargeRate, driftAngle)

        // Update hazards
        val pinwheels = s.pinwheels.map { it.copy(angleDeg = (it.angleDeg + it.speedDegPerSec * dt) % 360f) }
        val bumpers = s.bumpers.map { it.copy(bounceFlash = max(0f, it.bounceFlash - dt * 4.5f)) }
        val spikes = s.spikes.map { sp ->
            val cycle = ((newRoundTimer * 0.26f) + sp.cycleOffset) % 1f
            sp.copy(
                phase = cycle,
                isWarning = cycle in 0.58f..0.72f,
                isActive = cycle > 0.72f && cycle < 0.94f,
            )
        }
        val windVents = s.windVents.map { w -> w.copy(pulsePhase = (w.pulsePhase + dt * 0.9f) % 1f) }

        // Apply wind vent push forces
        for (vent in windVents) {
            p1 = applyWind(p1, vent, dt)
            p2 = applyWind(p2, vent, dt)
        }

        // Token-vs-Token elastic collision!
        var hitStop = 0f
        var extraParticles = emptyList<ConfettiParticle>()
        var extraShockwaves = emptyList<ShockwaveRing>()

        if (!p1.isFallen && !p2.isFallen) {
            val dx = p2.x - p1.x
            val dy = p2.y - p1.y
            val dist = hypot(dx, dy)
            val minDist = p1.radius + p2.radius
            if (dist < minDist && dist > 0.0001f) {
                val nx = dx / dist
                val ny = dy / dist
                val overlap = minDist - dist
                p1 = p1.copy(x = p1.x - nx * overlap * 0.5f, y = p1.y - ny * overlap * 0.5f)
                p2 = p2.copy(x = p2.x + nx * overlap * 0.5f, y = p2.y + ny * overlap * 0.5f)

                val rvx = p2.vx - p1.vx
                val rvy = p2.vy - p1.vy
                val velAlongNormal = rvx * nx + rvy * ny
                if (velAlongNormal < 0f) {
                    val restitution = (0.85f * rules.physics.bounciness).coerceIn(0.45f, 1.55f)
                    val impulse = -(1f + restitution) * velAlongNormal * 0.5f
                    val impactMag = -velAlongNormal

                    p1 = p1.copy(
                        vx = p1.vx - nx * impulse,
                        vy = p1.vy - ny * impulse,
                        scaleX = 1.24f,
                        scaleY = 0.78f,
                        flashAlpha = (impactMag * 0.35f).coerceIn(0.15f, 0.75f),
                    )
                    p2 = p2.copy(
                        vx = p2.vx + nx * impulse,
                        vy = p2.vy + ny * impulse,
                        scaleX = 1.24f,
                        scaleY = 0.78f,
                        flashAlpha = (impactMag * 0.35f).coerceIn(0.15f, 0.75f),
                    )

                    val midX = (p1.x + p2.x) * 0.5f
                    val midY = (p1.y + p2.y) * 0.5f
                    onSfx(GameSfxEvent.CollisionThump((impactMag / 2.2f).coerceIn(0.2f, 1f)))

                    if (impactMag > 1.05f) {
                        shakeIntensity = max(shakeIntensity, min(0.042f, impactMag * 0.016f))
                        hitStop = 0.042f
                        extraParticles = extraParticles + spawnConfetti(
                            x = midX,
                            y = midY,
                            count = 14,
                            baseColor = BrassShine,
                            accentColor = PaperWhite,
                            speed = 0.95f,
                        )
                        // Kinetic clash burst shockwave!
                        extraShockwaves = extraShockwaves + ShockwaveRing(
                            id = nextShockwaveId++,
                            ownerId = 0,
                            x = midX,
                            y = midY,
                            radius = 0.05f,
                            maxRadius = 0.42f,
                            alpha = 0.9f,
                            style = ShockwaveStyle.STARBURST,
                            color = BrassShine,
                            force = 0.8f,
                        )
                    }

                    // Heart damage in Heart Clash / Frenzy when one token slams noticeably faster!
                    if (rules.winPreset.startingHearts > 1 && impactMag > 1.25f) {
                        val s1 = hypot(p1.vx, p1.vy)
                        val s2 = hypot(p2.vx, p2.vy)
                        if (s1 > s2 + 0.35f && p2.invulnTimer <= 0f) {
                            p2 = p2.copy(hearts = p2.hearts - 1, invulnTimer = 1.1f, stunTimer = 0.45f)
                            onSfx(GameSfxEvent.HeartBreak)
                        } else if (s2 > s1 + 0.35f && p1.invulnTimer <= 0f) {
                            p1 = p1.copy(hearts = p1.hearts - 1, invulnTimer = 1.1f, stunTimer = 0.45f)
                            onSfx(GameSfxEvent.HeartBreak)
                        }
                    }
                }
            }
        }

        // Update active shockwaves & apply radial knockback impulse!
        val activeShockwaves = (s.shockwaves + extraShockwaves).mapNotNull { sw ->
            val nextR = sw.radius + dt * 2.05f
            val progress = nextR / sw.maxRadius
            if (progress >= 1f) {
                null
            } else {
                var hitP1 = sw.hitP1
                var hitP2 = sw.hitP2
                val bandWidth = 0.13f

                if (!hitP1 && sw.ownerId != 1 && !p1.isFallen) {
                    val d = hypot(p1.x - sw.x, p1.y - sw.y)
                    if (d in (nextR - bandWidth)..(nextR + p1.radius) && d > 0.001f) {
                        val nx = (p1.x - sw.x) / d
                        val ny = (p1.y - sw.y) / d
                        val falloff = (1f - progress * 0.45f).coerceAtLeast(0.45f)
                        p1 = p1.copy(
                            vx = p1.vx + nx * sw.force * falloff,
                            vy = p1.vy + ny * sw.force * falloff,
                            stunTimer = max(p1.stunTimer, 0.35f),
                            flashAlpha = 0.72f,
                            scaleX = 1.26f,
                            scaleY = 0.76f,
                        )
                        hitP1 = true
                        shakeIntensity = max(shakeIntensity, 0.022f)
                    }
                }

                if (!hitP2 && sw.ownerId != 2 && !p2.isFallen) {
                    val d = hypot(p2.x - sw.x, p2.y - sw.y)
                    if (d in (nextR - bandWidth)..(nextR + p2.radius) && d > 0.001f) {
                        val nx = (p2.x - sw.x) / d
                        val ny = (p2.y - sw.y) / d
                        val falloff = (1f - progress * 0.45f).coerceAtLeast(0.45f)
                        p2 = p2.copy(
                            vx = p2.vx + nx * sw.force * falloff,
                            vy = p2.vy + ny * sw.force * falloff,
                            stunTimer = max(p2.stunTimer, 0.35f),
                            flashAlpha = 0.72f,
                            scaleX = 1.26f,
                            scaleY = 0.76f,
                        )
                        hitP2 = true
                        shakeIntensity = max(shakeIntensity, 0.022f)
                    }
                }

                sw.copy(
                    radius = nextR,
                    alpha = (1f - progress).coerceIn(0f, 1f),
                    hitP1 = hitP1,
                    hitP2 = hitP2,
                )
            }
        }

        // Token vs Brass Spring Bumpers
        val updatedBumpers = bumpers.map { b ->
            var flash = b.bounceFlash
            val (t1, hit1) = resolveBumper(p1, b, rules.physics.bounciness)
            p1 = t1
            if (hit1) {
                flash = 1f
                onSfx(GameSfxEvent.BumperBoing(0.85f))
                shakeIntensity = max(shakeIntensity, 0.015f)
            }
            val (t2, hit2) = resolveBumper(p2, b, rules.physics.bounciness)
            p2 = t2
            if (hit2) {
                flash = 1f
                onSfx(GameSfxEvent.BumperBoing(0.85f))
                shakeIntensity = max(shakeIntensity, 0.015f)
            }
            b.copy(bounceFlash = flash)
        }

        // Token vs Spinning Pinwheel Saws
        for (pw in pinwheels) {
            p1 = resolvePinwheel(p1, pw) { onSfx(GameSfxEvent.CollisionThump(0.75f)) }
            p2 = resolvePinwheel(p2, pw) { onSfx(GameSfxEvent.CollisionThump(0.75f)) }
        }

        // Token vs Active Pop-Up Origami Spikes
        for (sp in spikes) {
            if (sp.isActive) {
                p1 = resolveSpike(p1, sp, rules) { onSfx(GameSfxEvent.HeartBreak) }
                p2 = resolveSpike(p2, sp, rules) { onSfx(GameSfxEvent.HeartBreak) }
            }
        }

        // Check ring-out / torn-edge KO
        if (!p1.isFallen && hypot(p1.x, p1.y) > arenaRadius - p1.radius * 0.12f) {
            if (rules.winPreset.allowRingOut) {
                p1 = p1.copy(isFallen = true, hearts = 0, stunTimer = 1.5f)
                extraParticles = extraParticles + spawnConfetti(p1.x, p1.y, 26, p1Loadout.dye.primary, PaperWhite, 1.3f)
                onSfx(GameSfxEvent.PaperRipKO)
                shakeIntensity = max(shakeIntensity, 0.045f)
            }
        }
        if (!p2.isFallen && hypot(p2.x, p2.y) > arenaRadius - p2.radius * 0.12f) {
            if (rules.winPreset.allowRingOut) {
                p2 = p2.copy(isFallen = true, hearts = 0, stunTimer = 1.5f)
                extraParticles = extraParticles + spawnConfetti(p2.x, p2.y, 26, p2Loadout.dye.primary, PaperWhite, 1.3f)
                onSfx(GameSfxEvent.PaperRipKO)
                shakeIntensity = max(shakeIntensity, 0.045f)
            }
        }

        // Check zero hearts
        if (!p1.isFallen && p1.hearts <= 0) {
            p1 = p1.copy(isFallen = true, stunTimer = 1.5f)
            extraParticles = extraParticles + spawnConfetti(p1.x, p1.y, 26, p1Loadout.dye.primary, PaperWhite, 1.3f)
            onSfx(GameSfxEvent.PaperRipKO)
        }
        if (!p2.isFallen && p2.hearts <= 0) {
            p2 = p2.copy(isFallen = true, stunTimer = 1.5f)
            extraParticles = extraParticles + spawnConfetti(p2.x, p2.y, 26, p2Loadout.dye.primary, PaperWhite, 1.3f)
            onSfx(GameSfxEvent.PaperRipKO)
        }

        val p1Out = p1.isFallen
        val p2Out = p2.isFallen
        val nextPhase: MatchPhase
        var p1Wins = s.p1Wins
        var p2Wins = s.p2Wins
        var roundWinner: Int? = s.lastRoundWinner
        var endTimer = 0f

        if (p1Out || p2Out) {
            nextPhase = MatchPhase.ROUND_END
            endTimer = 1.65f
            roundWinner = when {
                p1Out && p2Out -> 0 // Draw
                p2Out -> {
                    p1Wins += 1
                    1
                }
                else -> {
                    p2Wins += 1
                    2
                }
            }
        } else {
            nextPhase = MatchPhase.PLAYING
        }

        return s.copy(
            phase = nextPhase,
            countdownTimer = endTimer,
            roundTimer = newRoundTimer,
            arenaRadius = arenaRadius,
            driftAngleRad = driftAngle,
            p1 = p1,
            p2 = p2,
            p1Wins = p1Wins,
            p2Wins = p2Wins,
            lastRoundWinner = roundWinner,
            shockwaves = activeShockwaves,
            pinwheels = pinwheels,
            bumpers = updatedBumpers,
            spikes = spikes,
            windVents = windVents,
            particles = (s.particles + extraParticles).takeLast(140),
            hitStopTimer = hitStop,
        )
    }

    private fun integrateToken(
        token: TokenState,
        dt: Float,
        rules: MatchRules,
        pulseRechargeRate: Float,
        driftAngle: Float,
    ): TokenState {
        var vx = token.vx
        var vy = token.vy

        if (token.isFallen) {
            return token.copy(
                x = token.x + vx * dt * 0.25f,
                y = token.y + vy * dt * 0.25f,
                rotationDeg = token.rotationDeg + 360f * dt,
                fallScale = max(0f, token.fallScale - dt * 1.45f),
            )
        }

        // Apply Gravity / Drift Modes
        when (rules.physics.gravityMode) {
            GravityMode.FLAT -> Unit
            GravityMode.MAGNET_WELL -> {
                val dist = hypot(token.x, token.y)
                if (dist > 0.04f) {
                    val pull = 0.72f * dt
                    vx -= (token.x / dist) * pull
                    vy -= (token.y / dist) * pull
                }
            }
            GravityMode.REPEL_CORE -> {
                val dist = hypot(token.x, token.y)
                if (dist > 0.02f && dist < 0.78f) {
                    val push = (1f - dist / 0.78f) * 1.15f * dt
                    vx += (token.x / dist) * push
                    vy += (token.y / dist) * push
                }
            }
            GravityMode.TILT_DRIFT -> {
                vx += cos(driftAngle) * 0.58f * dt
                vy += sin(driftAngle) * 0.58f * dt
            }
        }

        // Surface friction damping
        val drag = (rules.physics.friction * 1.95f)
        val factor = (1f - drag * dt).coerceIn(0.65f, 1f)
        vx *= factor
        vy *= factor

        // Cap extreme speed to prevent tunneling
        val speed = hypot(vx, vy)
        val maxSpeed = 3.8f
        if (speed > maxSpeed) {
            vx = (vx / speed) * maxSpeed
            vy = (vy / speed) * maxSpeed
        }

        // Spring back squash & stretch toward (1, 1) unless actively aiming
        val targetSX = if (token.isAiming) 1f - token.chargeRatio * 0.14f else 1f
        val targetSY = if (token.isAiming) 1f + token.chargeRatio * 0.16f else 1f
        val springRate = (dt * 12f).coerceIn(0f, 1f)

        return token.copy(
            x = token.x + vx * dt,
            y = token.y + vy * dt,
            vx = vx,
            vy = vy,
            rotationDeg = token.rotationDeg + token.angularVel * dt,
            angularVel = token.angularVel * (1f - dt * 2.5f),
            scaleX = token.scaleX + (targetSX - token.scaleX) * springRate,
            scaleY = token.scaleY + (targetSY - token.scaleY) * springRate,
            pulseCharge = (token.pulseCharge + pulseRechargeRate * dt).coerceIn(0f, 1f),
            invulnTimer = max(0f, token.invulnTimer - dt),
            stunTimer = max(0f, token.stunTimer - dt),
            flashAlpha = max(0f, token.flashAlpha - dt * 3.8f),
        )
    }

    private fun applyWind(token: TokenState, vent: WindVentHazard, dt: Float): TokenState {
        if (token.isFallen) return token
        val rx = token.x - vent.x
        val ry = token.y - vent.y
        val along = rx * vent.dirX + ry * vent.dirY
        val perp = -rx * vent.dirY + ry * vent.dirX
        if (along in 0f..vent.length && kotlin.math.abs(perp) < vent.width * 0.62f) {
            val strength = 1.65f * dt * (1f - along / (vent.length * 1.35f))
            return token.copy(
                vx = token.vx + vent.dirX * strength,
                vy = token.vy + vent.dirY * strength,
            )
        }
        return token
    }

    private fun resolveBumper(
        token: TokenState,
        bumper: BumperHazard,
        bounciness: Float,
    ): Pair<TokenState, Boolean> {
        if (token.isFallen) return token to false
        val dx = token.x - bumper.x
        val dy = token.y - bumper.y
        val dist = hypot(dx, dy)
        val minDist = token.radius + bumper.radius
        if (dist < minDist && dist > 0.0001f) {
            val nx = dx / dist
            val ny = dy / dist
            val speed = max(1.65f, hypot(token.vx, token.vy) * (1.22f * bounciness.coerceIn(0.6f, 1.4f)))
            return token.copy(
                x = bumper.x + nx * (minDist + 0.004f),
                y = bumper.y + ny * (minDist + 0.004f),
                vx = nx * speed,
                vy = ny * speed,
                scaleX = 1.25f,
                scaleY = 0.78f,
                flashAlpha = 0.5f,
            ) to true
        }
        return token to false
    }

    private fun resolvePinwheel(
        token: TokenState,
        pw: PinwheelHazard,
        onHit: () -> Unit,
    ): TokenState {
        if (token.isFallen) return token
        val dx = token.x - pw.x
        val dy = token.y - pw.y
        val dist = hypot(dx, dy)
        val minDist = token.radius + pw.radius * 0.78f
        if (dist < minDist && dist > 0.0001f) {
            val nx = dx / dist
            val ny = dy / dist
            // Tangential spin fling!
            val spinSign = if (pw.speedDegPerSec >= 0f) 1f else -1f
            val tx = -ny * spinSign
            val ty = nx * spinSign
            val pushSpeed = 1.55f
            onHit()
            return token.copy(
                x = pw.x + nx * (minDist + 0.006f),
                y = pw.y + ny * (minDist + 0.006f),
                vx = nx * pushSpeed + tx * 0.95f,
                vy = ny * pushSpeed + ty * 0.95f,
                angularVel = spinSign * 280f,
                stunTimer = 0.25f,
                flashAlpha = 0.65f,
            )
        }
        return token
    }

    private fun resolveSpike(
        token: TokenState,
        spike: SpikeHazard,
        rules: MatchRules,
        onHit: () -> Unit,
    ): TokenState {
        if (token.isFallen || token.invulnTimer > 0f) return token
        val dx = token.x - spike.x
        val dy = token.y - spike.y
        val dist = hypot(dx, dy)
        if (dist < token.radius + spike.radius * 0.78f && dist > 0.0001f) {
            val nx = dx / dist
            val ny = dy / dist
            onHit()
            val dmg = if (rules.winPreset.startingHearts > 1) 1 else 0
            return token.copy(
                vx = nx * 1.95f,
                vy = ny * 1.95f,
                hearts = (token.hearts - dmg).coerceAtLeast(0),
                invulnTimer = 0.95f,
                stunTimer = 0.45f,
                flashAlpha = 0.85f,
            )
        }
        return token
    }

    private fun spawnConfetti(
        x: Float,
        y: Float,
        count: Int,
        baseColor: Color,
        accentColor: Color,
        speed: Float,
    ): List<ConfettiParticle> {
        val shapes = ConfettiShape.entries
        return List(count) { i ->
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val mag = (0.35f + Random.nextFloat() * 0.95f) * speed
            ConfettiParticle(
                x = x,
                y = y,
                vx = cos(angle) * mag,
                vy = sin(angle) * mag,
                size = 0.022f + Random.nextFloat() * 0.020f,
                rotationDeg = Random.nextFloat() * 360f,
                spinDeg = (Random.nextFloat() - 0.5f) * 420f,
                flipPhase = Random.nextFloat() * 6.28f,
                life = 0.55f + Random.nextFloat() * 0.55f,
                maxLife = 1.1f,
                color = if (i % 3 == 0) accentColor else if (i % 3 == 1) baseColor else BrassShine,
                shape = shapes[i % shapes.size],
            )
        }
    }
}
