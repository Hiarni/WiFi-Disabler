package dev.hiarni.wifidisabler.core

import android.content.Context
import dev.hiarni.wifidisabler.data.SettingsRepository
import dev.hiarni.wifidisabler.service.GuardService
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object Guard {
    private const val SSID_RETRIES = 8
    private const val SSID_RETRY_DELAY_MS = 400L

    /** Two reports in a row (e.g. re-registration plus a real connect) must not switch off and log twice. */
    private val eventLock = Mutex()

    /** Overlapping syncs could otherwise unregister after a newer sync registered (or the reverse). */
    private val syncLock = Mutex()

    suspend fun onWifiAvailable(
        context: Context,
        wifiSwitch: WifiSwitch = LegacyWifiSwitch(context),
        read: (Context) -> String? = WifiReader::currentSsid,
    ) = eventLock.withLock {
        val repo = SettingsRepository.get(context)
        if (!repo.snapshot().isActive) return@withLock

        val name = readSsid(context, read)
        if (name == null) {
            // Connected but the name is hidden: the guard is blind, so this is always reported.
            if (WifiReader.isWifiConnected(context)) Notifier.showUnreadable(context)
            return@withLock
        }
        Notifier.clearUnreadable(context)
        // Read only now: the list may have changed or been paused while waiting for the name.
        val settings = repo.snapshot()
        if (!settings.isActive || !Ssid.isBlocked(name, settings.blocked)) return@withLock
        // Already switched off by a previous report – nothing to do, nothing to log.
        if (!WifiReader.isWifiEnabled(context)) return@withLock

        val success = wifiSwitch.disable()
        repo.addEvent(GuardEvent(System.currentTimeMillis(), name, success))
        if (settings.notifyOnDisable || !success) Notifier.showDisabled(context, name, success)
    }

    /** The SSID can be unreadable right after association: retry briefly, keep the first readable name. */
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

    /** The system's report used up the registration, see [NetworkWatcher]. */
    suspend fun onReported(context: Context) {
        // Taken before the name is read: a network that joins meanwhile must not count as handled.
        val handled = WifiReader.wifiNetworks(context)
        rearmLater(context, handled, NetworkWatcher.REARM_FALLBACK_MS)
        onWifiAvailable(context)
        rearmLater(context, handled, NetworkWatcher.REARM_MS)
    }

    suspend fun rearm(context: Context, handled: Set<Long>) {
        val connected = WifiReader.wifiNetworks(context)
        if (connected.isNotEmpty() && handled.containsAll(connected)) {
            rearmLater(context, connected, NetworkWatcher.RECHECK_MS)
        } else {
            sync(context)
        }
    }

    private suspend fun rearmLater(context: Context, handled: Set<Long>, delayMs: Long) = syncLock.withLock {
        if (SettingsRepository.get(context).snapshot().isActive) NetworkWatcher.scheduleRearm(context, handled, delayMs)
    }

    /** Idempotent. [force]: see [NetworkWatcher.register], `false` only for plain process starts. */
    suspend fun sync(context: Context, force: Boolean = true) = syncLock.withLock {
        val settings = SettingsRepository.get(context).snapshot()
        if (settings.isActive) NetworkWatcher.register(context, force) else NetworkWatcher.unregister(context)
        if (settings.isActive && settings.reliableMode) GuardService.start(context) else GuardService.stop(context)
    }
}
