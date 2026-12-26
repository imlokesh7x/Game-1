package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.AppUiState
import com.example.game.PlayerLoadout
import com.example.game.WorkshopTab
import com.example.ui.components.BrassIconButton
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperCard
import com.example.ui.components.SkinPreviewCanvas
import com.example.ui.components.craftTableBackdrop
import com.example.ui.theme.BrassEdge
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

@Composable
fun HomeScreen(
    uiState: AppUiState,
    onQuickDuel: () -> Unit,
    onOpenWorkshop: (WorkshopTab, Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "home_float")
    val bob by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamCardstock)
            .craftTableBackdrop()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            // Top craft bar with sound & haptics brass brads
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    color = PressedIvory,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StitchedBrown.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "2P FACE-TO-FACE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    BrassIconButton(
                        icon = Icons.Rounded.Vibration,
                        contentDescription = stringResource(R.string.cd_toggle_haptics),
                        onClick = onToggleHaptics,
                        backgroundColor = if (uiState.hapticsEnabled) BrassShine else KraftTan,
                        borderColor = if (uiState.hapticsEnabled) BrassEdge else StitchedBrown.copy(alpha = 0.5f),
                        tint = if (uiState.hapticsEnabled) WarmInk else SoftInk,
                        visualSize = 36.dp,
                        testTag = "home_haptics_button",
                    )
                    BrassIconButton(
                        icon = if (uiState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_toggle_sound),
                        onClick = onToggleSound,
                        backgroundColor = if (uiState.soundEnabled) BrassShine else KraftTan,
                        borderColor = if (uiState.soundEnabled) BrassEdge else StitchedBrown.copy(alpha = 0.5f),
                        tint = if (uiState.soundEnabled) WarmInk else SoftInk,
                        visualSize = 36.dp,
                        testTag = "home_sound_button",
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Hero Paper Diorama Banner Card
            PaperCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                shadowOffsetDp = 6.dp,
                borderColor = StitchedBrown.copy(alpha = 0.55f),
                contentPadding = PaddingValues(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(18.dp)),
                ) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_hero_banner_1798260465006)
                    } else null

                    AsyncImage(
                        model = R.drawable.img_hero_banner_1798260465006,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Soft sunlit scrim along bottom/top edges for crisp title readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to WarmInk.copy(alpha = 0.08f),
                                    0.45f to Color.Transparent,
                                    1f to WarmInk.copy(alpha = 0.34f),
                                ),
                            ),
                    )
                    // Floating stitched paper title stamp
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                            .offset(y = (bob * 0.6f).dp)
                            .rotate(-1.5f),
                    ) {
                        Surface(
                            color = PressedIvory.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(2.5.dp, WarmInk.copy(alpha = 0.85f)),
                            shadowElevation = 6.dp,
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = Terracotta,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // Bottom tagline ribbon
                    Surface(
                        color = WarmInk.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                    ) {
                        Text(
                            text = "Pull back, snap & unleash shockwaves!",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // P1 vs P2 Live Matchup Cards (tappable to jump into Skins Workshop!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                PlayerMatchupTile(
                    label = "P1",
                    loadout = uiState.p1Loadout,
                    bobOffset = bob,
                    modifier = Modifier.weight(1f),
                    testTag = "home_p1_skin_tile",
                    onClick = { onOpenWorkshop(WorkshopTab.SKINS, 1) },
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(MarigoldFoil, CircleShape)
                        .padding(2.dp),
                ) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmInk,
                    )
                }
                PlayerMatchupTile(
                    label = "P2",
                    loadout = uiState.p2Loadout,
                    bobOffset = -bob,
                    modifier = Modifier.weight(1f),
                    testTag = "home_p2_skin_tile",
                    onClick = { onOpenWorkshop(WorkshopTab.SKINS, 2) },
                )
            }

            Spacer(Modifier.height(14.dp))

            // Active Rules Snapshot Pills (tap jumps straight to Workshop!)
            val activeHazardsCount = listOf(
                uiState.rules.hazards.pinwheelsEnabled,
                uiState.rules.hazards.windVentsEnabled,
                uiState.rules.hazards.origamiSpikesEnabled,
                uiState.rules.hazards.springBumpersEnabled,
                uiState.rules.hazards.shrinkingEdgeEnabled,
            ).count { it }

            PaperCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenWorkshop(WorkshopTab.RULES, 1) },
                backgroundColor = KraftTan.copy(alpha = 0.65f),
                cornerRadius = 18.dp,
                shadowOffsetDp = 3.dp,
                stitched = true,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text(
                            text = uiState.rules.arena.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmInk,
                        )
                        Text(
                            text = "${uiState.rules.winPreset.shortLabel} • Best of ${uiState.rules.bestOfRounds} • ${uiState.rules.physics.gravityMode.shortLabel} • $activeHazardsCount hazards",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftInk,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        tint = SageFern,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Primary Action Buttons
            PaperButton(
                text = stringResource(R.string.action_quick_duel),
                onClick = onQuickDuel,
                containerColor = Terracotta,
                shadowColor = Color(0xFF8E3016),
                icon = Icons.Rounded.PlayArrow,
                height = 60.dp,
                cornerRadius = 20.dp,
                testTag = "quick_duel_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))

            PaperButton(
                text = stringResource(R.string.action_workshop),
                onClick = { onOpenWorkshop(WorkshopTab.SKINS, 1) },
                containerColor = CobaltInk,
                shadowColor = Color(0xFF163A57),
                icon = Icons.Rounded.Tune,
                height = 54.dp,
                cornerRadius = 18.dp,
                testTag = "workshop_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Place phone flat between both players.\nPull anywhere on your end & release to snap!",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftInk,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PlayerMatchupTile(
    label: String,
    loadout: PlayerLoadout,
    bobOffset: Float,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
) {
    PaperCard(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        shadowOffsetDp = 4.dp,
        borderColor = loadout.dye.primary.copy(alpha = 0.65f),
        contentPadding = PaddingValues(10.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    color = loadout.dye.primary,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = PaperWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = "Tap",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftInk,
                )
            }
            SkinPreviewCanvas(
                skin = loadout.skin,
                dye = loadout.dye,
                modifier = Modifier
                    .size(72.dp)
                    .offset(y = bobOffset.dp),
            )
            Text(
                text = loadout.skin.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = WarmInk,
                maxLines = 1,
            )
            Text(
                text = loadout.shockwave.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = SoftInk,
                maxLines = 1,
            )
        }
    }
}
