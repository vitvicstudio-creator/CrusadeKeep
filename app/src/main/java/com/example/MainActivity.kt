package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.CameraState
import com.example.game.GamePhase
import com.example.game.IsometricRenderer
import com.example.ui.GameViewModel
import com.example.ui.components.BottomCommandDock
import com.example.ui.components.DefeatOverlay
import com.example.ui.components.PauseOverlay
import com.example.ui.components.TitleOverlay
import com.example.ui.components.TopResourceHud
import com.example.ui.theme.CrusadeKeepTheme
import kotlin.math.max

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrusadeKeepTheme {
                CrusadeKeepScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun CrusadeKeepScreen(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var camera by remember { mutableStateOf(CameraState(zoom = 1.0f)) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    BackHandler(enabled = state.selectedBuildType != null || state.selectedBuildingId != null) {
        viewModel.cancelSelection()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed live sunlit desert isometric battlefield canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val nextZoom = (camera.zoom * zoomChange).coerceIn(0.65f, 2.0f)
                        val maxPanX = 360f * nextZoom
                        val maxPanY = 260f * nextZoom
                        camera = CameraState(
                            panX = (camera.panX + pan.x).coerceIn(-maxPanX, maxPanX),
                            panY = (camera.panY + pan.y).coerceIn(-maxPanY, maxPanY),
                            zoom = nextZoom
                        )
                    }
                }
                .pointerInput(state.phase, state.selectedBuildType) {
                    detectTapGestures(
                        onDoubleTap = { camera = CameraState(zoom = 1.0f) },
                        onTap = { offset ->
                            if (canvasSize.width > 0 && canvasSize.height > 0) {
                                val scale = camera.zoom * (max(canvasSize.width.toFloat(), 400f) / 480f).coerceIn(0.85f, 1.55f)
                                val (ox, oy) = IsometricRenderer.computeOrigin(
                                    canvasSize.width.toFloat(),
                                    canvasSize.height.toFloat(),
                                    camera.copy(zoom = scale)
                                )
                                val (gx, gy) = IsometricRenderer.screenToGrid(offset.x, offset.y, ox, oy, scale)
                                viewModel.handleTileTap(gx, gy)
                            }
                        }
                    )
                }
        ) {
            drawIntoCanvas { composeCanvas ->
                IsometricRenderer.drawWorld(
                    canvas = composeCanvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    state = state,
                    camera = camera
                )
            }
        }

        if (state.phase == GamePhase.TITLE) {
            TitleOverlay(
                hasSavedGame = state.hasSavedGame,
                bestWave = state.bestWave,
                onContinue = viewModel::continueSavedGame,
                onNewGame = viewModel::startNewGame
            )
        } else {
            TopResourceHud(
                state = state,
                onToggleSpeed = viewModel::toggleSpeed,
                onToggleSound = viewModel::toggleSound,
                onPause = viewModel::togglePause,
                onCenterCamera = { camera = CameraState(zoom = 1.0f) },
                onStartWaveNow = viewModel::startWaveNow,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            BottomCommandDock(
                state = state,
                onSelectTab = viewModel::selectDockTab,
                onToggleBuild = viewModel::toggleBuildSelection,
                onRecruit = viewModel::recruitUnit,
                onTrade = viewModel::tradeMarket,
                onUpgrade = viewModel::upgradeSelectedBuilding,
                onRepair = viewModel::repairSelectedBuilding,
                onDemolish = viewModel::demolishSelectedBuilding,
                onCancelSelection = viewModel::cancelSelection,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        if (state.isPaused && state.phase != GamePhase.TITLE && state.phase != GamePhase.DEFEAT) {
            PauseOverlay(
                onResume = viewModel::togglePause,
                onTitle = viewModel::returnToTitle
            )
        }

        if (state.phase == GamePhase.DEFEAT) {
            DefeatOverlay(
                waveReached = state.wave,
                totalKills = state.totalKills,
                onRetry = viewModel::startNewGame,
                onTitle = viewModel::returnToTitle
            )
        }
    }
}
