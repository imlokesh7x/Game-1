package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.AppUiState
import com.example.game.ArenaSnapshot
import com.example.game.GravityMode
import com.example.game.MatchPhase
import com.example.game.PlayerLoadout
import com.example.game.TokenState
import com.example.game.WorkshopTab
import com.example.game.drawBumperHazard
import com.example.game.drawConfettiParticle
import com.example.game.drawPaperCreature
import com.example.game.drawPinwheelHazard
import com.example.game.drawShockwaveRing
import com.example.game.drawSlingshotBand
import com.example.game.drawSpikeHazard
import com.example.game.drawWindVent
import com.example.ui.components.BrassIconButton
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperCard
import com.example.ui.components.SkinPreviewCanvas
import com.example.ui.theme.BrassEdge
import com.example.ui.theme.BrassShine
import com.example.ui.theme.CobaltInk
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.KraftTan
import com.example.ui.theme.MarigoldFoil
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressedIvory
import com.example.ui.theme.SageFern
import com.example.ui.theme.SoftInk
import com.example.ui.theme.StitchedBrown
import com.example.ui.theme.Terracotta
import com.example.ui.theme.WarmInk
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun ArenaScreen(
    uiState: AppUiState,
    arenaState: ArenaSnapshot,
    onFrameTick: (Float) -> Unit,
    onPointerDown: (playerId: Int, pointerId: Long, normX: Float, normY: Float) -> Unit,
    onPointerMove: (playerId: Int, pointerId: Long, normX: Float, normY: Float) -> Unit,
    onPointerUp: (playerId: Int, pointerId: Long) -> Unit,
    onTriggerPulse: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onRematch: () -> Unit,
    onOpenWorkshop: (WorkshopTab) -> Unit,
    onExitHome: () -> Unit,
) {
    BackHandler {
        onTogglePause()
    }

    val latestOnFrame by rememberUpdatedState(onFrameTick)
    val latestOnDown by rememberUpdatedState(onPointerDown)
    val latestOnMove by rememberUpdatedState(onPointerMove)
    val latestOnUp by rememberUpdatedState(onPointerUp)
    val latestArena by rememberUpdatedState(arenaState)

    // Real-time 60/120fps frame driver feeding the fixed-timestep physics engine
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    latestOnFrame(dt)
                }
                lastNanos = nanos
            }
        }
    }

    val arenaTheme = uiState.rules.arena
    val roundsToWin = (uiState.rules.bestOfRounds / 2) + 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(arenaTheme.voidColor),
    ) {
        // Layer 1: Generated Nano Banana paper diorama backdrop
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(arenaTheme.drawableRes)
        } else null

        AsyncImage(
            model = arenaTheme.drawableRes,
            contentDescription = stringResource(R.string.cd_arena_backdrop),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle vignette to keep focus crisp on active circular playfield
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.08f)),
        )

        // Layer 2: Unified Simultaneous Multi-Touch Physics Canvas
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val centerPx = Offset(widthPx * 0.5f, heightPx * 0.5f)
            val arenaRadiusPx = minOf(widthPx * 0.42f, heightPx * 0.30f)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("arena_playfield")
                    .pointerInput(widthPx, heightPx, arenaRadiusPx) {
                        val pointerOwners = mutableMapOf<Long, Int>()
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { change ->
                                    val pid = change.id.value
                                    val pos = change.position
                                    val normX = (pos.x - centerPx.x) / arenaRadiusPx
                                    val normY = (pos.y - centerPx.y) / arenaRadiusPx

                                    when {
                                        change.changedToDown() -> {
                                            // Decide owner: prefer touching near token, otherwise split half
                                            val snap = latestArena
                                            val d1 = hypot(normX - snap.p1.x, normY - snap.p1.y)
                                            val d2 = hypot(normX - snap.p2.x, normY - snap.p2.y)
                                            val owner = when {
                                                d1 < 0.28f && d1 <= d2 -> 1
                                                d2 < 0.28f && d2 < d1 -> 2
                                                pos.y >= centerPx.y -> 1
                                                else -> 2
                                            }
                                            pointerOwners[pid] = owner
                                            latestOnDown(owner, pid, normX, normY)
                                            change.consume()
                                        }
                                        change.changedToUpIgnoreConsumed() -> {
                                            val owner = pointerOwners.remove(pid)
                                            if (owner != null) {
                                                latestOnUp(owner, pid)
                                                change.consume()
                                            }
                                        }
                                        change.pressed && change.positionChanged() -> {
                                            val owner = pointerOwners[pid]
                                            if (owner != null) {
                                                latestOnMove(owner, pid, normX, normY)
                                                change.consume()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
            ) {
                val snap = arenaState
                val shake = Offset(snap.shakeX * arenaRadiusPx, snap.shakeY * arenaRadiusPx)
                val origin = centerPx + shake
                val curRadiusPx = snap.arenaRadius * arenaRadiusPx

                // Subtle center seam dashed divider
                drawLine(
                    color = PressedIvory.copy(alpha = 0.22f),
                    start = Offset(origin.x - curRadiusPx * 0.92f, origin.y),
                    end = Offset(origin.x + curRadiusPx * 0.92f, origin.y),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f)),
                )

                // Dark void ring outside shrinking edge so players always feel the cliff danger!
                if (snap.arenaRadius < 0.985f) {
                    drawCircle(
                        color = arenaTheme.voidColor.copy(alpha = 0.56f),
                        radius = (arenaRadiusPx * 1.15f + curRadiusPx) * 0.5f,
                        center = origin,
                        style = Stroke(width = (arenaRadiusPx * 1.15f - curRadiusPx).coerceAtLeast(1f)),
                    )
                }

                // Crisp stitched torn-paper boundary ring
                drawCircle(
                    color = WarmInk.copy(alpha = 0.35f),
                    radius = curRadiusPx + 3.dp.toPx(),
                    center = origin + Offset(0f, 3.dp.toPx()),
                    style = Stroke(width = 4.dp.toPx()),
                )
                drawCircle(
                    color = arenaTheme.edgeTrimColor,
                    radius = curRadiusPx,
                    center = origin,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f)),
                    ),
                )

                // Gravity / Drift center visual signifier
                when (uiState.rules.physics.gravityMode) {
                    GravityMode.FLAT -> Unit
                    GravityMode.MAGNET_WELL -> {
                        drawCircle(CobaltInk.copy(alpha = 0.16f), arenaRadiusPx * 0.42f, origin)
                        drawCircle(
                            color = CobaltInk.copy(alpha = 0.48f),
                            radius = arenaRadiusPx * 0.28f,
                            center = origin,
                            style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                        )
                    }
                    GravityMode.REPEL_CORE -> {
                        drawCircle(Terracotta.copy(alpha = 0.16f), arenaRadiusPx * 0.42f, origin)
                        drawCircle(
                            color = Terracotta.copy(alpha = 0.48f),
                            radius = arenaRadiusPx * 0.28f,
                            center = origin,
                            style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                        )
                    }
                    GravityMode.TILT_DRIFT -> {
                        val ax = cos(snap.driftAngleRad) * arenaRadiusPx * 0.28f
                        val ay = sin(snap.driftAngleRad) * arenaRadiusPx * 0.28f
                        drawLine(
                            color = PaperWhite.copy(alpha = 0.38f),
                            start = origin - Offset(ax * 0.5f, ay * 0.5f),
                            end = origin + Offset(ax, ay),
                            strokeWidth = 5.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        )
                    }
                }

                // Wind Vent Hazards
                snap.windVents.forEach { w ->
                    drawWindVent(
                        start = origin + Offset(w.x * arenaRadiusPx, w.y * arenaRadiusPx),
                        dir = Offset(w.dirX, w.dirY),
                        length = w.length * arenaRadiusPx,
                        width = w.width * arenaRadiusPx,
                        phase = w.pulsePhase,
                    )
                }

                // Pop-up Origami Spikes
                snap.spikes.forEach { sp ->
                    drawSpikeHazard(
                        center = origin + Offset(sp.x * arenaRadiusPx, sp.y * arenaRadiusPx),
                        radius = sp.radius * arenaRadiusPx,
                        isWarning = sp.isWarning,
                        isActive = sp.isActive,
                    )
                }

                // Spinning Pinwheel Saws
                snap.pinwheels.forEach { pw ->
                    drawPinwheelHazard(
                        center = origin + Offset(pw.x * arenaRadiusPx, pw.y * arenaRadiusPx),
                        radius = pw.radius * arenaRadiusPx,
                        angleDeg = pw.angleDeg,
                    )
                }

                // Brass Spring Bumpers
                snap.bumpers.forEach { b ->
                    drawBumperHazard(
                        center = origin + Offset(b.x * arenaRadiusPx, b.y * arenaRadiusPx),
                        radius = b.radius * arenaRadiusPx,
                        bounceFlash = b.bounceFlash,
                    )
                }

                // Expanding Shockwave Rings
                snap.shockwaves.forEach { sw ->
                    drawShockwaveRing(
                        center = origin + Offset(sw.x * arenaRadiusPx, sw.y * arenaRadiusPx),
                        radius = sw.radius * arenaRadiusPx,
                        alpha = sw.alpha,
                        style = sw.style,
                        color = sw.color,
                        strokeScale = (arenaRadiusPx / 320f).coerceIn(0.7f, 1.3f),
                    )
                }

                // Elastic Slingshot Bands (drawn under tokens!)
                if (snap.p1.isAiming && !snap.p1.isFallen) {
                    drawSlingshotBand(
                        tokenCenter = origin + Offset(snap.p1.x * arenaRadiusPx, snap.p1.y * arenaRadiusPx),
                        tokenRadius = snap.p1.radius * arenaRadiusPx,
                        pullVector = Offset(snap.p1.pullX * arenaRadiusPx, snap.p1.pullY * arenaRadiusPx),
                        chargeRatio = snap.p1.chargeRatio,
                        dye = uiState.p1Loadout.dye,
                    )
                }
                if (snap.p2.isAiming && !snap.p2.isFallen) {
                    drawSlingshotBand(
                        tokenCenter = origin + Offset(snap.p2.x * arenaRadiusPx, snap.p2.y * arenaRadiusPx),
                        tokenRadius = snap.p2.radius * arenaRadiusPx,
                        pullVector = Offset(snap.p2.pullX * arenaRadiusPx, snap.p2.pullY * arenaRadiusPx),
                        chargeRatio = snap.p2.chargeRatio,
                        dye = uiState.p2Loadout.dye,
                    )
                }

                // Paper Creature Tokens
                drawTokenEntity(snap.p2, uiState.p2Loadout, origin, arenaRadiusPx)
                drawTokenEntity(snap.p1, uiState.p1Loadout, origin, arenaRadiusPx)

                // Cut-paper Confetti Particles
                snap.particles.forEach { p ->
                    drawConfettiParticle(
                        p = p,
                        center = origin + Offset(p.x * arenaRadiusPx, p.y * arenaRadiusPx),
                        pixelScale = arenaRadiusPx,
                    )
                }
            }
        }

        // Layer 3: Safe-Area Face-to-Face HUD Ribbons (P2 rotated 180° at top, P1 upright at bottom)
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            // Player 2 (TOP, rotated 180°!)
            PlayerHudRibbon(
                playerLabel = stringResource(R.string.player_2_label),
                loadout = uiState.p2Loadout,
                token = arenaState.p2,
                wins = arenaState.p2Wins,
                roundsToWin = roundsToWin,
                showHearts = uiState.rules.winPreset.startingHearts > 1,
                rotated = true,
                showPullHint = arenaState.phase == MatchPhase.PLAYING && arenaState.roundTimer < 3.5f && !arenaState.p2.isAiming,
                testTag = "p2_pulse_button",
                onPulse = { onTriggerPulse(2) },
            )

            // Player 1 (BOTTOM, upright 0°!)
            PlayerHudRibbon(
                playerLabel = stringResource(R.string.player_1_label),
                loadout = uiState.p1Loadout,
                token = arenaState.p1,
                wins = arenaState.p1Wins,
                roundsToWin = roundsToWin,
                showHearts = uiState.rules.winPreset.startingHearts > 1,
                rotated = false,
                showPullHint = arenaState.phase == MatchPhase.PLAYING && arenaState.roundTimer < 3.5f && !arenaState.p1.isAiming,
                testTag = "p1_pulse_button",
                onPulse = { onTriggerPulse(1) },
            )
        }

        // Seam Brass Brad Utility Controls (centered left/right edges so neither player hits accidentally)
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 4.dp),
        ) {
            BrassIconButton(
                icon = Icons.Rounded.Pause,
                contentDescription = stringResource(R.string.cd_pause_game),
                onClick = onTogglePause,
                backgroundColor = PressedIvory.copy(alpha = 0.92f),
                borderColor = StitchedBrown,
                visualSize = 36.dp,
                testTag = "arena_pause_button",
            )
            BrassIconButton(
                icon = if (uiState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = stringResource(R.string.cd_toggle_sound),
                onClick = onToggleSound,
                backgroundColor = PressedIvory.copy(alpha = 0.92f),
                borderColor = StitchedBrown,
                visualSize = 36.dp,
                testTag = "arena_sound_button",
            )
        }

        // Layer 4: Dual-Facing Countdown Overlay
        AnimatedVisibility(
            visible = arenaState.phase == MatchPhase.COUNTDOWN && !uiState.isPaused,
            enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = PressedIvory.copy(alpha = 0.96f),
                shape = CircleShape,
                border = BorderStroke(3.dp, WarmInk),
                shadowElevation = 10.dp,
                modifier = Modifier.size(116.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Text(
                        text = arenaState.countdownLabel,
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp),
                        color = Terracotta,
                        modifier = Modifier.rotate(180f),
                    )
                    Text(
                        text = "R${arenaState.roundNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftInk,
                    )
                    Text(
                        text = arenaState.countdownLabel,
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp),
                        color = CobaltInk,
                    )
                }
            }
        }

        // Layer 5: Dual-Facing Round End Stamp
        AnimatedVisibility(
            visible = arenaState.phase == MatchPhase.ROUND_END && !uiState.isPaused,
            enter = scaleIn(spring(dampingRatio = 0.55f)) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            val winner = arenaState.lastRoundWinner
            val color = when (winner) {
                1 -> uiState.p1Loadout.dye.primary
                2 -> uiState.p2Loadout.dye.primary
                else -> MarigoldFoil
            }
            val headline = when (winner) {
                1 -> "P1 ${stringResource(R.string.label_wins_round)}"
                2 -> "P2 ${stringResource(R.string.label_wins_round)}"
                else -> stringResource(R.string.label_draw)
            }
            PaperCard(
                backgroundColor = PressedIvory,
                borderColor = color,
                cornerRadius = 24.dp,
                shadowOffsetDp = 6.dp,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.headlineMedium,
                        color = color,
                        modifier = Modifier.rotate(180f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${arenaState.p2Wins} — ${arenaState.p1Wins}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftInk,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.headlineMedium,
                        color = color,
                    )
                }
            }
        }

        // Layer 6: Match Victory Card
        if (arenaState.phase == MatchPhase.MATCH_END && !uiState.isPaused) {
            val winnerId = arenaState.matchWinner ?: 1
            val winLoadout = if (winnerId == 1) uiState.p1Loadout else uiState.p2Loadout
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(24.dp),
            ) {
                PaperCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = PressedIvory,
                    borderColor = winLoadout.dye.primary,
                    cornerRadius = 26.dp,
                    shadowOffsetDp = 6.dp,
                    stitched = true,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "P$winnerId ${stringResource(R.string.label_champion)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = winLoadout.dye.primary,
                            modifier = Modifier.rotate(180f),
                        )
                        Spacer(Modifier.height(8.dp))
                        SkinPreviewCanvas(
                            skin = winLoadout.skin,
                            dye = winLoadout.dye,
                            modifier = Modifier.size(94.dp),
                        )
                        Text(
                            text = "P$winnerId ${stringResource(R.string.label_champion)}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = winLoadout.dye.primary,
                        )
                        Text(
                            text = "Final Score: P1 ${arenaState.p1Wins} — P2 ${arenaState.p2Wins}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftInk,
                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                        )
                        PaperButton(
                            text = stringResource(R.string.action_rematch),
                            onClick = onRematch,
                            containerColor = SageFern,
                            shadowColor = Color(0xFF1E523C),
                            icon = Icons.Rounded.Replay,
                            testTag = "victory_rematch_button",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            PaperButton(
                                text = stringResource(R.string.action_workshop),
                                onClick = { onOpenWorkshop(WorkshopTab.RULES) },
                                containerColor = CobaltInk,
                                shadowColor = Color(0xFF163A57),
                                icon = Icons.Rounded.Tune,
                                height = 50.dp,
                                testTag = "victory_workshop_button",
                                modifier = Modifier.weight(1f),
                            )
                            PaperButton(
                                text = stringResource(R.string.action_exit_home),
                                onClick = onExitHome,
                                containerColor = KraftTan,
                                contentColor = WarmInk,
                                shadowColor = StitchedBrown,
                                icon = Icons.Rounded.Home,
                                height = 50.dp,
                                testTag = "victory_home_button",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Layer 7: Pause Menu Overlay
        if (uiState.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(28.dp),
            ) {
                PaperCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    shadowOffsetDp = 6.dp,
                    stitched = true,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.label_paused),
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmInk,
                        )
                        Text(
                            text = "${uiState.rules.arena.displayName} • Round ${arenaState.roundNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftInk,
                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                        )
                        PaperButton(
                            text = stringResource(R.string.action_resume),
                            onClick = onTogglePause,
                            containerColor = SageFern,
                            shadowColor = Color(0xFF1E523C),
                            icon = Icons.Rounded.PlayArrow,
                            testTag = "pause_resume_button",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        PaperButton(
                            text = stringResource(R.string.action_rematch),
                            onClick = onRematch,
                            containerColor = Terracotta,
                            shadowColor = Color(0xFF8E3016),
                            icon = Icons.Rounded.Replay,
                            testTag = "pause_restart_button",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            PaperButton(
                                text = "Rules",
                                onClick = { onOpenWorkshop(WorkshopTab.RULES) },
                                containerColor = CobaltInk,
                                shadowColor = Color(0xFF163A57),
                                icon = Icons.Rounded.Tune,
                                height = 50.dp,
                                testTag = "pause_rules_button",
                                modifier = Modifier.weight(1f),
                            )
                            PaperButton(
                                text = stringResource(R.string.action_exit_home),
                                onClick = onExitHome,
                                containerColor = KraftTan,
                                contentColor = WarmInk,
                                shadowColor = StitchedBrown,
                                icon = Icons.Rounded.Home,
                                height = 50.dp,
                                testTag = "pause_home_button",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTokenEntity(
    token: TokenState,
    loadout: PlayerLoadout,
    origin: Offset,
    arenaRadiusPx: Float,
) {
    if (token.fallScale <= 0.02f) return
    val center = origin + Offset(token.x * arenaRadiusPx, token.y * arenaRadiusPx)
    val r = token.radius * arenaRadiusPx * token.fallScale

    // Subtle pulsing ready aura when shockwave PULSE is charged!
    if (token.pulseCharge >= 0.999f && !token.isFallen) {
        drawCircle(
            color = BrassShine.copy(alpha = 0.45f),
            radius = r * 1.18f,
            center = center,
            style = Stroke(width = 3.dp.toPx()),
        )
    }

    drawPaperCreature(
        skin = loadout.skin,
        dye = loadout.dye,
        center = center,
        radius = r,
        rotationDeg = token.rotationDeg,
        scaleX = token.scaleX,
        scaleY = token.scaleY,
        expression = token.expression,
        flashAlpha = token.flashAlpha,
        shadowOffset = Offset(r * 0.14f, r * 0.22f),
    )
}

@Composable
private fun PlayerHudRibbon(
    playerLabel: String,
    loadout: PlayerLoadout,
    token: TokenState,
    wins: Int,
    roundsToWin: Int,
    showHearts: Boolean,
    rotated: Boolean,
    showPullHint: Boolean,
    testTag: String,
    onPulse: () -> Unit,
) {
    val pulseReady = token.pulseCharge >= 0.999f && !token.isFallen
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (rotated) Modifier.rotate(180f) else Modifier),
    ) {
        if (showPullHint) {
            Surface(
                color = WarmInk.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(bottom = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_drag_to_sling),
                    style = MaterialTheme.typography.labelSmall,
                    color = PaperWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
        Surface(
            color = PressedIvory.copy(alpha = 0.94f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, loadout.dye.primary),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                // Avatar + Player Tag + Score Pips
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkinPreviewCanvas(
                        skin = loadout.skin,
                        dye = loadout.dye,
                        modifier = Modifier.size(40.dp),
                        showBadgeRing = false,
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = loadout.dye.primary,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = playerLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PaperWhite,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                            // Round win brass pips
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(roundsToWin) { idx ->
                                    Box(
                                        modifier = Modifier
                                            .size(11.dp)
                                            .background(
                                                if (idx < wins) BrassShine else KraftTan,
                                                CircleShape,
                                            )
                                            .border(1.dp, if (idx < wins) BrassEdge else StitchedBrown, CircleShape),
                                    )
                                }
                            }
                        }
                        if (showHearts) {
                            Spacer(Modifier.height(3.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                repeat(token.maxHearts) { idx ->
                                    Icon(
                                        painter = painterResource(R.drawable.ic_paper_heart),
                                        contentDescription = null,
                                        tint = if (idx < token.hearts) Color.Unspecified else Color.Gray.copy(alpha = 0.35f),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Shockwave PULSE Trigger Button (>= 48dp touch target!)
                Surface(
                    color = if (pulseReady) BrassShine else KraftTan,
                    contentColor = if (pulseReady) WarmInk else SoftInk,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (pulseReady) 2.dp else 1.2.dp,
                        color = if (pulseReady) loadout.dye.primary else StitchedBrown.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag(testTag)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = pulseReady, onClick = onPulse),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = stringResource(R.string.cd_trigger_pulse),
                            tint = if (pulseReady) DangerCrimson else SoftInk,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (pulseReady) stringResource(R.string.action_pulse) else "${(token.pulseCharge * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}
