package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.BuildingType
import com.example.game.DockTab
import com.example.game.GameEngine
import com.example.game.GamePhase
import com.example.game.GameSaveStore
import com.example.game.GameState
import com.example.game.SoundFx
import com.example.game.UnitType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val saveStore = GameSaveStore(application)
    private val sound = SoundFx()

    private val _state = MutableStateFlow(
        GameEngine.createNewGame(
            bestWave = saveStore.loadBestWave(),
            startOnTitle = true,
            hasSavedGame = saveStore.hasSave()
        )
    )
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var saveCooldown = 0f

    init {
        startSimulationLoop()
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            var lastNanos = System.nanoTime()
            while (true) {
                delay(16L)
                val now = System.nanoTime()
                val rawDt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now

                val current = _state.value
                sound.enabled = current.soundEnabled
                val dt = rawDt * current.gameSpeed
                val prevPhase = current.phase
                val next = GameEngine.step(current, dt, sound)
                _state.value = next

                saveCooldown += rawDt
                val phaseChanged = prevPhase != next.phase
                if ((saveCooldown >= 8f || phaseChanged) &&
                    (next.phase == GamePhase.PREP || next.phase == GamePhase.VICTORY_BANNER)
                ) {
                    saveCooldown = 0f
                    saveStore.save(next)
                }
            }
        }
    }

    fun startNewGame() {
        val best = maxOf(saveStore.loadBestWave(), _state.value.bestWave)
        saveStore.clearSave()
        val fresh = GameEngine.createNewGame(bestWave = best, startOnTitle = false, hasSavedGame = false)
            .copy(soundEnabled = _state.value.soundEnabled)
        _state.value = fresh
        saveStore.save(fresh)
        sound.playHorn()
    }

    fun continueSavedGame() {
        val loaded = saveStore.load()
        if (loaded != null) {
            sound.enabled = loaded.soundEnabled
            _state.value = loaded
            sound.playBuild()
        } else {
            startNewGame()
        }
    }

    fun returnToTitle() {
        val current = _state.value
        if (current.phase == GamePhase.PREP || current.phase == GamePhase.SIEGE || current.phase == GamePhase.VICTORY_BANNER) {
            saveStore.save(current)
        }
        _state.update {
            it.copy(
                phase = GamePhase.TITLE,
                isPaused = false,
                selectedBuildType = null,
                selectedBuildingId = null,
                hasSavedGame = saveStore.hasSave()
            )
        }
    }

    fun selectDockTab(tab: DockTab) {
        _state.update {
            it.copy(
                dockTab = tab,
                selectedBuildType = if (tab == DockTab.BUILD) it.selectedBuildType else null
            )
        }
    }

    fun toggleBuildSelection(type: BuildingType) {
        _state.update {
            val next = if (it.selectedBuildType == type) null else type
            it.copy(selectedBuildType = next, selectedBuildingId = null, statusNotice = null)
        }
    }

    fun cancelSelection() {
        _state.update { it.copy(selectedBuildType = null, selectedBuildingId = null, statusNotice = null) }
    }

    fun handleTileTap(gx: Int, gy: Int) {
        val current = _state.value
        if (current.phase == GamePhase.TITLE || current.phase == GamePhase.DEFEAT) return
        val buildType = current.selectedBuildType
        if (buildType != null) {
            val updated = GameEngine.placeBuilding(current, buildType, gx, gy, sound)
            _state.value = updated
            if (updated.statusNotice == null) {
                saveStore.save(updated)
            }
        } else {
            val tapped = current.buildingAt(gx, gy)
            _state.update { it.copy(selectedBuildingId = tapped?.id, statusNotice = null) }
        }
    }

    fun recruitUnit(type: UnitType) {
        val updated = GameEngine.recruitUnit(_state.value, type, sound)
        _state.value = updated
        if (updated.statusNotice == null) saveStore.save(updated)
    }

    fun upgradeSelectedBuilding() {
        val id = _state.value.selectedBuildingId ?: return
        val updated = GameEngine.upgradeBuilding(_state.value, id, sound)
        _state.value = updated
        saveStore.save(updated)
    }

    fun repairSelectedBuilding() {
        val id = _state.value.selectedBuildingId ?: return
        val updated = GameEngine.repairBuilding(_state.value, id, sound)
        _state.value = updated
        saveStore.save(updated)
    }

    fun demolishSelectedBuilding() {
        val id = _state.value.selectedBuildingId ?: return
        val updated = GameEngine.demolishBuilding(_state.value, id)
        _state.value = updated
        saveStore.save(updated)
    }

    fun tradeMarket(resourceKey: String, selling: Boolean) {
        val updated = GameEngine.tradeMarket(_state.value, resourceKey, selling, sound)
        _state.value = updated
        saveStore.save(updated)
    }

    fun startWaveNow() {
        val updated = GameEngine.triggerNextWave(_state.value, earlyBonus = true, sound = sound)
        _state.value = updated
    }

    fun toggleSpeed() {
        _state.update { it.copy(gameSpeed = if (it.gameSpeed == 1) 2 else 1) }
    }

    fun togglePause() {
        _state.update { it.copy(isPaused = !it.isPaused) }
    }

    fun toggleSound() {
        _state.update {
            val next = !it.soundEnabled
            sound.enabled = next
            it.copy(soundEnabled = next)
        }
    }

    fun clearNotice() {
        _state.update { it.copy(statusNotice = null) }
    }

    override fun onCleared() {
        super.onCleared()
        saveStore.save(_state.value)
    }
}
