package dev.hiarni.wifidisabler.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.hiarni.wifidisabler.BuildConfigInfo
import dev.hiarni.wifidisabler.WifiDisablerApp
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.core.Notifier
import dev.hiarni.wifidisabler.core.SetupState
import dev.hiarni.wifidisabler.core.Ssid
import dev.hiarni.wifidisabler.core.Vendor
import dev.hiarni.wifidisabler.core.WifiReader
import dev.hiarni.wifidisabler.data.Settings
import dev.hiarni.wifidisabler.data.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiState(
    val settings: Settings = Settings(),
    val setup: SetupState = SetupState(true, true, true, true),
    val currentSsid: String? = null,
    val hasAutostart: Boolean = false,
    val versionName: String = "",
    val loaded: Boolean = false,
) {
    val showReliabilityCard: Boolean
        get() = settings.isActive && !settings.reliabilityHintDismissed &&
            (!setup.batteryUnrestricted || hasAutostart)
}

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepository.get(app)
    private val setup = MutableStateFlow(SetupState.read(app))
    private val currentSsid = MutableStateFlow<String?>(null)
    private var ssidJob: Job? = null

    // Fixed for the process lifetime – not worth a package manager call on every settings change.
    private val hasAutostart = Vendor.hasAutostart()
    private val versionName = BuildConfigInfo.versionName(app)

    val state: StateFlow<UiState> = combine(repo.settings, setup, currentSsid) { s, setupState, ssid ->
        UiState(
            settings = s,
            setup = setupState,
            currentSsid = ssid,
            hasAutostart = hasAutostart,
            versionName = versionName,
            loaded = true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    init {
        // Existing lists from older versions: let Android ask for notifications while the app is on screen.
        viewModelScope.launch {
            if (repo.snapshot().blocked.isNotEmpty()) Notifier.ensureEventChannel(app)
        }
    }

    /** Re-reads system state (permissions, location toggle, current network). Main thread only. */
    fun refresh() {
        val app = getApplication<Application>()
        setup.value = SetupState.read(app)
        ssidJob?.cancel()
        ssidJob = viewModelScope.launch(Dispatchers.Default) {
            // Right after connecting, the name can briefly be unreadable – try again for a moment.
            repeat(SSID_RETRIES) {
                val ssid = WifiReader.currentSsid(app)
                currentSsid.value = ssid
                if (ssid != null || !WifiReader.isWifiConnected(app)) return@launch
                delay(SSID_RETRY_DELAY_MS)
            }
        }
    }

    /**
     * Runs in the process-wide scope, not [viewModelScope]: leaving the screen right after a change
     * must not cancel the write or the re-registration of the watcher.
     */
    private fun mutate(syncWatcher: Boolean = true, block: suspend SettingsRepository.() -> Unit) {
        val app = getApplication<WifiDisablerApp>()
        app.appScope.launch {
            repo.block()
            if (syncWatcher) Guard.sync(app)
        }
    }

    fun setEnabled(value: Boolean) = mutate { setEnabled(value) }
    fun setReliableMode(value: Boolean) = mutate { setReliableMode(value) }

    // These don't affect the watcher; a sync would only make the system report the current network again.
    fun setNotifyOnDisable(value: Boolean) {
        if (value) Notifier.ensureEventChannel(getApplication())
        mutate(syncWatcher = false) { setNotifyOnDisable(value) }
    }
    fun dismissReliabilityHint() = mutate(syncWatcher = false) { dismissReliabilityHint() }
    fun clearEvents() = mutate(syncWatcher = false) { clearEvents() }

    fun removeNetwork(ssid: String) = mutate { removeBlocked(ssid) }

    /** @return false if the input was not a valid network name. */
    fun addNetwork(input: String): Boolean {
        val ssid = Ssid.fromUserInput(input) ?: return false
        block(ssid)
        return true
    }

    /**
     * Adds the connected network exactly as Android reports it – no trimming or length check,
     * otherwise names with outer spaces or non-UTF-8 (hex) names would never match.
     */
    fun addCurrentNetwork(ssid: String) = block(ssid)

    private fun block(ssid: String) {
        // Failed switch-offs are always reported – make sure Android can ask for notifications now, on screen.
        Notifier.ensureEventChannel(getApplication())
        mutate { addBlocked(ssid) }
    }

    private companion object {
        const val SSID_RETRIES = 6
        const val SSID_RETRY_DELAY_MS = 500L
    }
}
