package com.jeysi.pawstry

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jeysi.pawstry.audio.CozyAudioEngine
import com.jeysi.pawstry.engine.BakeryPersistence
import com.jeysi.pawstry.engine.BakerySimulation
import com.jeysi.pawstry.engine.SimEvent
import com.jeysi.pawstry.model.DecorId
import com.jeysi.pawstry.model.GameState
import com.jeysi.pawstry.model.HelperId
import com.jeysi.pawstry.model.MilestoneId
import com.jeysi.pawstry.model.RecipeId
import com.jeysi.pawstry.model.StationType
import com.jeysi.pawstry.updater.GitHubUpdater
import com.jeysi.pawstry.updater.ReleaseInfo
import com.jeysi.pawstry.updater.UpdateState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BakeryViewModel(application: Application) : AndroidViewModel(application) {

    private val persistence = BakeryPersistence(application)
    private val audio = CozyAudioEngine(application)

    private val _state = MutableStateFlow(persistence.load())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _animTimeSec = MutableStateFlow(0f)
    val animTimeSec: StateFlow<Float> = _animTimeSec.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private var saveAccumulatorSec = 0f

    init {
        startSimulationLoop()
        checkForUpdates(silent = true)
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            var lastNanos = System.nanoTime()
            while (isActive) {
                delay(33L) // Smooth ~30fps state & animation heartbeat
                val now = System.nanoTime()
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.005f, 0.12f)
                lastNanos = now

                _animTimeSec.value += dt
                val result = BakerySimulation.tick(_state.value, dt)
                _state.value = result.state
                dispatchEvents(result.events, result.state, isPassiveTick = true)

                saveAccumulatorSec += dt
                if (saveAccumulatorSec >= 6f) {
                    saveAccumulatorSec = 0f
                    persistence.save(_state.value)
                }
            }
        }
    }

    fun tapStation(station: StationType) {
        val result = BakerySimulation.tapStation(_state.value, station)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
    }

    fun tapGuest(guestId: Long) {
        val result = BakerySimulation.serveGuestByTap(_state.value, guestId)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
    }

    fun quickServeOrCollect() {
        val result = BakerySimulation.quickServeOrCollect(_state.value)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
    }

    fun tapTip(tipId: Long) {
        val result = BakerySimulation.collectTip(_state.value, tipId)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
    }

    fun welcomeSpecialVisitor() {
        val result = BakerySimulation.welcomeSpecialVisitor(_state.value)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
        persistence.save(_state.value)
    }

    fun upgradeOrUnlockRecipe(recipe: RecipeId) {
        val result = BakerySimulation.upgradeOrUnlockRecipe(_state.value, recipe)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
        persistence.save(_state.value)
    }

    fun hireOrUpgradeHelper(helper: HelperId) {
        val result = BakerySimulation.hireOrUpgradeHelper(_state.value, helper)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
        persistence.save(_state.value)
    }

    fun purchaseDecor(decor: DecorId) {
        val result = BakerySimulation.purchaseDecor(_state.value, decor)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
        persistence.save(_state.value)
    }

    fun claimMilestone(milestone: MilestoneId) {
        val result = BakerySimulation.claimMilestone(_state.value, milestone)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
        persistence.save(_state.value)
    }

    fun hostHarvestFestival() {
        val result = BakerySimulation.hostHarvestFestival(_state.value)
        _state.value = result.state
        dispatchEvents(result.events, result.state, isPassiveTick = false)
        persistence.save(_state.value)
    }

    fun cycleWeatherMode() {
        _state.value = BakerySimulation.cycleWeatherMode(_state.value)
        audio.playStationTap(_state.value.soundEnabled, _state.value.hapticsEnabled)
        persistence.save(_state.value)
    }

    fun toggleSound() {
        val next = !_state.value.soundEnabled
        _state.value = _state.value.copy(soundEnabled = next)
        if (next) audio.playStationTap(true, false)
        persistence.save(_state.value)
    }

    fun toggleHaptics() {
        val next = !_state.value.hapticsEnabled
        _state.value = _state.value.copy(hapticsEnabled = next)
        if (next) audio.playStationTap(false, true)
        persistence.save(_state.value)
    }

    fun dismissOfflineReport() {
        _state.value = _state.value.copy(offlineReport = null)
        persistence.save(_state.value)
    }

    fun resetCafeProgress() {
        persistence.clear()
        val fresh = GameState(
            soundEnabled = _state.value.soundEnabled,
            hapticsEnabled = _state.value.hapticsEnabled
        )
        _state.value = fresh
        persistence.save(fresh)
    }

    fun saveNow() {
        persistence.save(_state.value)
    }

    fun checkForUpdates(silent: Boolean = false) {
        if (_updateState.value is UpdateState.Checking || _updateState.value is UpdateState.Downloading) return
        viewModelScope.launch {
            if (!silent) _updateState.value = UpdateState.Checking
            val result = GitHubUpdater.checkForUpdates()
            if (silent && result is UpdateState.Error) {
                // Don't bother user with offline network errors on silent startup check
                _updateState.value = UpdateState.Idle
            } else {
                _updateState.value = result
            }
        }
    }

    fun downloadUpdate(release: ReleaseInfo) {
        if (_updateState.value is UpdateState.Downloading) return
        viewModelScope.launch {
            _updateState.value = UpdateState.Downloading(release, 0)
            val result = GitHubUpdater.downloadApk(getApplication(), release) { pct ->
                _updateState.value = UpdateState.Downloading(release, pct)
            }
            result.onSuccess { file ->
                _updateState.value = UpdateState.ReadyToInstall(release, file)
                GitHubUpdater.launchApkInstaller(getApplication(), file)
            }.onFailure { err ->
                _updateState.value = UpdateState.Error(err.message ?: "Download failed")
            }
        }
    }

    fun installDownloadedUpdate() {
        val ready = _updateState.value as? UpdateState.ReadyToInstall ?: return
        GitHubUpdater.launchApkInstaller(getApplication(), ready.apkFile)
    }

    private fun dispatchEvents(events: List<SimEvent>, current: GameState, isPassiveTick: Boolean) {
        if (events.isEmpty()) return
        val snd = current.soundEnabled
        val hap = current.hapticsEnabled && !isPassiveTick
        for (ev in events) {
            when (ev) {
                SimEvent.TAP_STATION -> audio.playStationTap(snd, hap)
                SimEvent.TREAT_BAKED -> if (!isPassiveTick) audio.playOvenDing(snd)
                SimEvent.GUEST_ARRIVED -> audio.playGuestArrived(snd)
                SimEvent.GUEST_SERVED -> audio.playGuestServed(snd, hap)
                SimEvent.TIP_COLLECTED -> audio.playTipCollected(snd, hap)
                SimEvent.UPGRADE_PURCHASED, SimEvent.MILESTONE_CLAIMED -> audio.playUpgrade(snd, hap)
                SimEvent.OVEN_RUSH_STARTED, SimEvent.FESTIVAL_STARTED -> audio.playRushFanfare(snd, true && current.hapticsEnabled)
            }
        }
    }

    override fun onCleared() {
        persistence.save(_state.value)
        audio.release()
        super.onCleared()
    }
}
