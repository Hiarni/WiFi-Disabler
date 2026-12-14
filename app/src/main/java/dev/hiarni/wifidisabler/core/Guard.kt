package dev.hiarni.wifidisabler.core

import android.content.Context
import dev.hiarni.wifidisabler.data.SettingsRepository
import dev.hiarni.wifidisabler.service.GuardService
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Central decision logic: is this a blocked network, and if so, switch Wi-Fi off. */
object Guard {
    private const val SSID_RETRIES = 8
    private const val SSID_RETRY_DELAY_MS = 400L

    /** Two reports in a row (e.g. re-registration plus a real connect) must not switch off and log twice. */
    private val eventLock = Mutex()

    /** Overlapping syncs could otherwise unregister after a newer sync registered (or the reverse). */
    private val syncLock = Mutex()

    /** Called whenever the system reports an available Wi-Fi network. */
    suspend fun onWifiAvailable(
        context: Context,
        wifiSwitch: WifiSwitch = LegacyWifiSwitch(context),
        read: (Context) -> String? = WifiReader::currentSsid,
    ) = eventLock.withLock {
        val repo = SettingsRepository.get(context)
        val settings = repo.snapshot()
        if (!settings.isActive) return@withLock

        val name = readSsid(context, read)
        if (name == null) {
            // Connected, but Android hides the name: the guard cannot protect – "errors are always reported".
            if (WifiReader.isWifiConnected(context)) Notifier.showUnreadable(context)
            return@withLock
        }
        if (!Ssid.isBlocked(name, settings.blocked)) return@withLock
        // Already switched off by a previous report – nothing to do, nothing to log.
        if (!WifiReader.isWifiEnabled(context)) return@withLock

        val success = wifiSwitch.disable()
        repo.addEvent(GuardEvent(System.currentTimeMillis(), name, success))
        if (settings.notifyOnDisable || !success) Notifier.showDisabled(context, name, success)
    }

    /**
     * Right after association the SSID can briefly be unavailable – retry for a few seconds.
     * Stops at the first readable name, so a later failed read cannot discard it again.
     */
    internal suspend fun readSsid(
        context: Context,
        read: (Context) -> String? = WifiReader::currentSsid,
    ): String? {
        for (attempt in 1..SSID_RETRIES) {
            read(context)?.let { return it }
            if (attempt < SSID_RETRIES) delay(SSID_RETRY_DELAY_MS)
        }
        return null
    }

    /**
     * Brings system registrations in line with the stored settings. Idempotent.
     * @param force see [NetworkWatcher.register]; `false` only for plain process starts.
     */
    suspend fun sync(context: Context, force: Boolean = true) = syncLock.withLock {
        val settings = SettingsRepository.get(context).snapshot()
        if (settings.isActive) NetworkWatcher.register(context, force) else NetworkWatcher.unregister(context)
        if (settings.isActive && settings.reliableMode) GuardService.start(context) else GuardService.stop(context)
    }
}
