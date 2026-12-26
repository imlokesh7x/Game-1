package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.AppUiState
import com.example.game.ArenaTheme
import com.example.game.GravityMode
import com.example.game.HazardConfig
import com.example.game.MatchRules
import com.example.game.PaperDye
import com.example.game.PaperSkin
import com.example.game.PhysicsConfig
import com.example.game.PlayerExpression
import com.example.game.PlayerLoadout
import com.example.game.ShockwaveStyle
import com.example.game.WinPreset
import com.example.game.WorkshopTab
import com.example.game.drawPaperCreature
import com.example.game.drawShockwaveRing
import com.example.ui.components.BrassIconButton
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperCard
import com.example.ui.components.ShockwavePreviewCanvas
import com.example.ui.components.SkinPreviewCanvas
import com.example.ui.components.craftTableBackdrop
import com.example.ui.theme.BrassShine
import com.example.ui.theme.CobaltInk
import com.example.ui.theme.CreamCardstock
import com.example.ui.theme.KraftTan
import com.example.ui.theme.MarigoldFoil
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressedIvory
import com.example.ui.theme.SageFern
import com.example.ui.theme.SoftInk
import com.example.ui.theme.StitchedBrown
import com.example.ui.theme.Terracotta
import com.example.ui.theme.WarmInk
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun WorkshopScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSelectTab: (WorkshopTab) -> Unit,
    onSelectPlayer: (Int) -> Unit,
    onUpdateLoadout: (Int, (PlayerLoadout) -> PlayerLoadout) -> Unit,
    onUpdateRules: ((MatchRules) -> MatchRules) -> Unit,
    onRandomize: () -> Unit,
    onReset: () -> Unit,
    onStartDuel: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamCardstock)
            .craftTableBackdrop()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center),
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        onClick = onBack,
                        visualSize = 38.dp,
                        testTag = "workshop_back_button",
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.workshop_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmInk,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrassIconButton(
                        icon = Icons.Rounded.Casino,
                        contentDescription = stringResource(R.string.action_randomize),
                        onClick = onRandomize,
                        backgroundColor = MarigoldFoil,
                        visualSize = 36.dp,
                        testTag = "workshop_randomize_button",
                    )
                    BrassIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.action_reset_defaults),
                        onClick = onReset,
                        backgroundColor = KraftTan,
                        borderColor = StitchedBrown.copy(alpha = 0.6f),
                        visualSize = 36.dp,
                        testTag = "workshop_reset_button",
                    )
                }
            }

            // Segmented cardstock tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                WorkshopTab.entries.forEach { tab ->
                    val selected = uiState.workshopTab == tab
                    Surface(
                        color = if (selected) Terracotta else PressedIvory,
                        contentColor = if (selected) PaperWhite else WarmInk,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (selected) Color(0xFF9E3A1E) else StitchedBrown.copy(alpha = 0.45f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("workshop_tab_${tab.name.lowercase()}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab) },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Scrollable tab content
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = uiState.workshopTab,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "workshop_tab_anim",
                ) { tab ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        when (tab) {
                            WorkshopTab.SKINS -> SkinsTabContent(
                                focusPlayer = uiState.workshopFocusPlayer,
                                p1Loadout = uiState.p1Loadout,
                                p2Loadout = uiState.p2Loadout,
                                arena = uiState.rules.arena,
                                onSelectPlayer = onSelectPlayer,
                                onUpdateLoadout = onUpdateLoadout,
                            )
                            WorkshopTab.ARENAS -> ArenasTabContent(
                                rules = uiState.rules,
                                onUpdateRules = onUpdateRules,
                            )
                            WorkshopTab.RULES -> RulesTabContent(
                                rules = uiState.rules,
                                onUpdateRules = onUpdateRules,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            // Sticky bottom launch bar
            Surface(
                color = PressedIvory,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, StitchedBrown.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.rules.winPreset.shortLabel} • Bo${uiState.rules.bestOfRounds}",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmInk,
                            maxLines = 1,
                        )
                        Text(
                            text = uiState.rules.arena.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftInk,
                            maxLines = 1,
                        )
                    }
                    PaperButton(
                        text = "Start Duel",
                        onClick = onStartDuel,
                        containerColor = SageFern,
                        shadowColor = Color(0xFF1F543D),
                        icon = Icons.Rounded.PlayArrow,
                        height = 50.dp,
                        testTag = "workshop_start_duel_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun SkinsTabContent(
    focusPlayer: Int,
    p1Loadout: PlayerLoadout,
    p2Loadout: PlayerLoadout,
    arena: ArenaTheme,
    onSelectPlayer: (Int) -> Unit,
    onUpdateLoadout: (Int, (PlayerLoadout) -> PlayerLoadout) -> Unit,
) {
    val active = if (focusPlayer == 1) p1Loadout else p2Loadout
    val scope = rememberCoroutineScope()
    val pulseProgress = remember { Animatable(1f) }
    val bounceScale = remember { Animatable(1f) }

    fun triggerPreviewBurst() {
        scope.launch {
            pulseProgress.snapTo(0f)
            bounceScale.snapTo(1.22f)
            launch { bounceScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 360f)) }
            pulseProgress.animateTo(1f, tween(650))
        }
    }

    // P1 / P2 switcher chips
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(1 to p1Loadout, 2 to p2Loadout).forEach { (id, loadout) ->
            val selected = focusPlayer == id
            Surface(
                color = if (selected) loadout.dye.primary else PressedIvory,
                contentColor = if (selected) PaperWhite else WarmInk,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.5.dp,
                    color = if (selected) WarmInk.copy(alpha = 0.5f) else StitchedBrown.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("workshop_player_${id}_chip")
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        onSelectPlayer(id)
                        triggerPreviewBurst()
                    },
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                    Text(
                        text = "Player $id • ${loadout.skin.displayName.substringAfterLast(' ')}",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }

    // Interactive Live Preview Diorama Stage
    PaperCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { triggerPreviewBurst() },
        backgroundColor = arena.voidColor,
        borderColor = active.dye.primary.copy(alpha = 0.8f),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val maxR = minOf(size.width, size.height) * 0.55f
                // Soft felt stage disc
                drawCircle(arena.centerTint, maxR * 0.88f, c)
                drawCircle(arena.edgeTrimColor, maxR * 0.90f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx()))
                // Shockwave preview ring
                val p = pulseProgress.value
                if (p < 0.99f) {
                    drawShockwaveRing(
                        center = c,
                        radius = maxR * (0.30f + p * 0.85f),
                        alpha = (1f - p).coerceIn(0f, 1f),
                        style = active.shockwave,
                        color = active.dye.primary,
                        strokeScale = 0.9f,
                    )
                } else {
                    drawShockwaveRing(
                        center = c,
                        radius = maxR * 0.62f,
                        alpha = 0.42f,
                        style = active.shockwave,
                        color = active.dye.primary,
                        strokeScale = 0.72f,
                    )
                }
                drawPaperCreature(
                    skin = active.skin,
                    dye = active.dye,
                    center = c,
                    radius = 44.dp.toPx() * bounceScale.value,
                    expression = if (bounceScale.value > 1.05f) PlayerExpression.AIMING else PlayerExpression.CALM,
                )
            }
            Surface(
                color = WarmInk.copy(alpha = 0.62f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Text(
                    text = "Tap to test ${active.shockwave.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PaperWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }

    // 6 Origami Character Skins
    SectionHeading("Origami Creature Skin")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PaperSkin.entries.chunked(3).forEach { rowSkins ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                rowSkins.forEach { skin ->
                    val selected = active.skin == skin
                    Surface(
                        color = if (selected) active.dye.primary.copy(alpha = 0.14f) else PressedIvory,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.2.dp,
                            color = if (selected) active.dye.primary else StitchedBrown.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("skin_option_${skin.name.lowercase()}")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onUpdateLoadout(focusPlayer) { it.copy(skin = skin) }
                                triggerPreviewBurst()
                            },
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        ) {
                            SkinPreviewCanvas(
                                skin = skin,
                                dye = active.dye,
                                modifier = Modifier.size(56.dp),
                            )
                            Text(
                                text = skin.displayName.substringAfter(' '),
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmInk,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }

    // 6 Paper Dyes
    SectionHeading("Cardstock Dye Palette")
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        PaperDye.entries.forEach { dye ->
            val selected = active.dye == dye
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dye_option_${dye.name.lowercase()}")
                    .clip(CircleShape)
                    .clickable {
                        onUpdateLoadout(focusPlayer) { it.copy(dye = dye) }
                        triggerPreviewBurst()
                    },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(if (selected) 42.dp else 34.dp)
                        .background(dye.primary, CircleShape)
                        .border(
                            width = if (selected) 3.dp else 1.5.dp,
                            color = if (selected) WarmInk else PaperWhite,
                            shape = CircleShape,
                        ),
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = dye.displayName,
                            tint = PaperWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }

    // 4 Shockwave Ring Styles
    SectionHeading("Shockwave Ring Style")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ShockwaveStyle.entries.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { style ->
                    val selected = active.shockwave == style
                    Surface(
                        color = if (selected) active.dye.primary.copy(alpha = 0.14f) else PressedIvory,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.2.dp,
                            color = if (selected) active.dye.primary else StitchedBrown.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wave_option_${style.name.lowercase()}")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onUpdateLoadout(focusPlayer) { it.copy(shockwave = style) }
                                triggerPreviewBurst()
                            },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        ) {
                            ShockwavePreviewCanvas(
                                style = style,
                                color = active.dye.primary,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarmInk,
                                    maxLines = 1,
                                )
                                Text(
                                    text = style.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftInk,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArenasTabContent(
    rules: MatchRules,
    onUpdateRules: ((MatchRules) -> MatchRules) -> Unit,
) {
    SectionHeading("Paper Diorama Stage")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ArenaTheme.entries.forEach { arena ->
            val selected = rules.arena == arena
            Surface(
                color = PressedIvory,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = if (selected) 3.dp else 1.2.dp,
                    color = if (selected) arena.defaultAccent else StitchedBrown.copy(alpha = 0.35f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("arena_option_${arena.name.lowercase()}")
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onUpdateRules { it.copy(arena = arena) } },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(arena.drawableRes)
                    } else null
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.85f)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    ) {
                        AsyncImage(
                            model = arena.drawableRes,
                            contentDescription = arena.displayName,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (selected) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(26.dp)
                                    .background(BrassShine, CircleShape)
                                    .border(1.5.dp, WarmInk, CircleShape),
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = WarmInk, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Text(
                        text = arena.displayName.substringBefore(' '),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmInk,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                    )
                    Text(
                        text = arena.displayName.substringAfter(' '),
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftInk,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
        }
    }

    SectionHeading("Arena Hazards & Moving Traps")
    val h = rules.hazards
    HazardToggleRow(
        iconRes = R.drawable.ic_hazard_pinwheel,
        title = "Spinning Pinwheel Saws",
        subtitle = "Twin rotating paper blades fling tokens sideways",
        checked = h.pinwheelsEnabled,
        testTag = "hazard_pinwheel_toggle",
        onToggle = { onUpdateRules { it.copy(hazards = it.hazards.copy(pinwheelsEnabled = !it.hazards.pinwheelsEnabled)) } },
    )
    HazardToggleRow(
        iconRes = R.drawable.ic_hazard_bumper,
        title = "Brass Spring Bumpers",
        subtitle = "High-energy ricochet posts around the center",
        checked = h.springBumpersEnabled,
        testTag = "hazard_bumper_toggle",
        onToggle = { onUpdateRules { it.copy(hazards = it.hazards.copy(springBumpersEnabled = !it.hazards.springBumpersEnabled)) } },
    )
    HazardToggleRow(
        iconRes = R.drawable.ic_hazard_wind,
        title = "Bellows Wind Vents",
        subtitle = "Cross-table paper gusts bend slingshot trajectories",
        checked = h.windVentsEnabled,
        testTag = "hazard_wind_toggle",
        onToggle = { onUpdateRules { it.copy(hazards = it.hazards.copy(windVentsEnabled = !it.hazards.windVentsEnabled)) } },
    )
    HazardToggleRow(
        iconRes = R.drawable.ic_hazard_spike,
        title = "Pop-Up Origami Spikes",
        subtitle = "Telegraphed traps burst out & knock back contenders",
        checked = h.origamiSpikesEnabled,
        testTag = "hazard_spike_toggle",
        onToggle = { onUpdateRules { it.copy(hazards = it.hazards.copy(origamiSpikesEnabled = !it.hazards.origamiSpikesEnabled)) } },
    )
    HazardToggleRow(
        iconRes = R.drawable.ic_hazard_shrink,
        title = "Shrinking Torn-Paper Edge",
        subtitle = "Arena rim creeps inward after 5 seconds to force clashes",
        checked = h.shrinkingEdgeEnabled,
        testTag = "hazard_shrink_toggle",
        onToggle = { onUpdateRules { it.copy(hazards = it.hazards.copy(shrinkingEdgeEnabled = !it.hazards.shrinkingEdgeEnabled)) } },
    )
}

@Composable
private fun HazardToggleRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit,
) {
    Surface(
        color = if (checked) PressedIvory else KraftTan.copy(alpha = 0.55f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (checked) 1.8.dp else 1.dp,
            color = if (checked) SageFern.copy(alpha = 0.65f) else StitchedBrown.copy(alpha = 0.35f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(KraftTan.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = WarmInk)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SoftInk)
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PaperWhite,
                    checkedTrackColor = SageFern,
                ),
            )
        }
    }
}

@Composable
private fun RulesTabContent(
    rules: MatchRules,
    onUpdateRules: ((MatchRules) -> MatchRules) -> Unit,
) {
    SectionHeading("Win Condition Preset")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WinPreset.entries.forEach { preset ->
            val selected = rules.winPreset == preset
            Surface(
                color = if (selected) Terracotta.copy(alpha = 0.14f) else PressedIvory,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (selected) 2.2.dp else 1.2.dp,
                    color = if (selected) Terracotta else StitchedBrown.copy(alpha = 0.35f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("preset_${preset.name.lowercase()}")
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onUpdateRules { it.copy(winPreset = preset) } },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.displayName, style = MaterialTheme.typography.titleMedium, color = WarmInk)
                        Text(preset.subtitle, style = MaterialTheme.typography.bodyMedium, color = SoftInk)
                    }
                    if (selected) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .background(Terracotta, CircleShape),
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = PaperWhite, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }

    SectionHeading("Match Length (Best Of)")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(3, 5, 7).forEach { count ->
            val selected = rules.bestOfRounds == count
            Surface(
                color = if (selected) CobaltInk else PressedIvory,
                contentColor = if (selected) PaperWhite else WarmInk,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, if (selected) Color(0xFF194161) else StitchedBrown.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("best_of_$count")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onUpdateRules { it.copy(bestOfRounds = count) } },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Best of $count",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    SectionHeading("Gravity & Drift Mode")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GravityMode.entries.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { mode ->
                    val selected = rules.physics.gravityMode == mode
                    Surface(
                        color = if (selected) SageFern.copy(alpha = 0.16f) else PressedIvory,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.2.dp,
                            color = if (selected) SageFern else StitchedBrown.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gravity_${mode.name.lowercase()}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onUpdateRules { it.copy(physics = it.physics.copy(gravityMode = mode)) } },
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(mode.displayName, style = MaterialTheme.typography.titleSmall, color = WarmInk, maxLines = 1)
                            Text(mode.subtitle, style = MaterialTheme.typography.labelSmall, color = SoftInk, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    SectionHeading("Physics Modifiers")
    PaperCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        val p = rules.physics
        PhysicsSliderRow(
            label = "Bounciness",
            value = p.bounciness,
            range = 0.4f..1.4f,
            accent = Terracotta,
            onChange = { v -> onUpdateRules { it.copy(physics = it.physics.copy(bounciness = v)) } },
        )
        PhysicsSliderRow(
            label = "Surface Friction",
            value = p.friction,
            range = 0.1f..1.0f,
            accent = CobaltInk,
            onChange = { v -> onUpdateRules { it.copy(physics = it.physics.copy(friction = v)) } },
        )
        PhysicsSliderRow(
            label = "Slingshot Power",
            value = p.slingshotPower,
            range = 0.6f..1.6f,
            accent = SageFern,
            onChange = { v -> onUpdateRules { it.copy(physics = it.physics.copy(slingshotPower = v)) } },
        )
        PhysicsSliderRow(
            label = "Shockwave Blast",
            value = p.shockwaveForce,
            range = 0.5f..1.8f,
            accent = MarigoldFoil,
            onChange = { v -> onUpdateRules { it.copy(physics = it.physics.copy(shockwaveForce = v)) } },
        )
    }
}

@Composable
private fun PhysicsSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = WarmInk)
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = KraftTan,
            ),
        )
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = WarmInk,
        modifier = Modifier.padding(top = 4.dp),
    )
}
