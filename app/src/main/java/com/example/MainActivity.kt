package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameViewModel
import com.example.game.ScreenRoute
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WorkshopScreen
import com.example.ui.theme.PapercrashTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PapercrashTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val arenaState by viewModel.arenaState.collectAsStateWithLifecycle()

                AnimatedContent(
                    targetState = uiState.route,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                    label = "screen_transition",
                ) { route ->
                    when (route) {
                        ScreenRoute.Home -> HomeScreen(
                            uiState = uiState,
                            onQuickDuel = viewModel::startDuel,
                            onOpenWorkshop = viewModel::openWorkshop,
                            onToggleSound = viewModel::toggleSound,
                            onToggleHaptics = viewModel::toggleHaptics,
                        )
                        is ScreenRoute.Workshop -> WorkshopScreen(
                            uiState = uiState,
                            onBack = viewModel::navigateHome,
                            onSelectTab = viewModel::selectWorkshopTab,
                            onSelectPlayer = viewModel::selectWorkshopPlayer,
                            onUpdateLoadout = viewModel::updatePlayerLoadout,
                            onUpdateRules = viewModel::updateRules,
                            onRandomize = viewModel::randomizeRules,
                            onReset = viewModel::resetDefaults,
                            onStartDuel = viewModel::startDuel,
                        )
                        ScreenRoute.Arena -> ArenaScreen(
                            uiState = uiState,
                            arenaState = arenaState,
                            onFrameTick = viewModel::onFrameTick,
                            onPointerDown = viewModel::onPointerDown,
                            onPointerMove = viewModel::onPointerMove,
                            onPointerUp = viewModel::onPointerUp,
                            onTriggerPulse = viewModel::onTriggerPulse,
                            onTogglePause = viewModel::togglePause,
                            onToggleSound = viewModel::toggleSound,
                            onRematch = viewModel::startDuel,
                            onOpenWorkshop = { tab -> viewModel.openWorkshop(tab, 1) },
                            onExitHome = viewModel::navigateHome,
                        )
                    }
                }
            }
        }
    }
}
