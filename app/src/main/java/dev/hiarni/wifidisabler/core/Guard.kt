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

    /** Connection, name and result last logged: the same outcome is not logged and reported again. */
    private data class Outcome(val networks: Set<Long>, val name: String, val success: Boolean)

    private var lastOutcome: Outcome? = null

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

        val networks = WifiReader.wifiNetworks(context)
        val success = wifiSwitch.disable()
        val outcome = Outcome(networks, name, success)
        if (networks.isNotEmpty() && outcome == lastOutcome) return@withLock
        lastOutcome = outcome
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
        val stays = WifiReader.isWifiEnabled(context)
        rearmLater(context, handled, if (stays) NetworkWatcher.SETTLE_MS else NetworkWatcher.REARM_MS)
    }

    /**
     * @param mobile mobile data has just taken over; `false` for the alarm.
     * @param weak see [NetworkWatcher.EXTRA_WEAK]
     * @param last see [NetworkWatcher.EXTRA_LAST]
     */
    suspend fun rearm(context: Context, handled: Set<Long>, mobile: Boolean, weak: Boolean, last: Boolean) {
        // The alarm that led here is used up. If the app is killed now, or the system drops the new
        // registration, this one repairs it; it runs once and is never cancelled, so it cannot hit a newer alarm.
        if (!mobile && !last) rearmLater(context, handled, NetworkWatcher.REARM_FALLBACK_MS, weak = weak, last = true)
        // Any difference counts: with two networks at once, only the name of the main one was read.
        if (handled.isEmpty() || WifiReader.wifiNetworks(context) != handled) return sync(context)

        // The name may have become readable, or switching off failed before.
        val blocked = SettingsRepository.get(context).snapshot().blocked
        if (Ssid.isBlocked(WifiReader.currentSsid(context), blocked)) onWifiAvailable(context)
        when {
            !WifiReader.isWifiEnabled(context) -> rearmLater(context, handled, NetworkWatcher.REARM_MS)
            // Usually Wi-Fi is about to go: look again soon. If it stays, it just has no internet.
            mobile -> rearmLater(
                context, handled, if (weak) NetworkWatcher.WEAK_WIFI_MS else NetworkWatcher.SETTLE_MS, weak = true,
            )
            else -> rearmLater(context, handled, NetworkWatcher.RECHECK_MS, wake = false, weak = weak)
        }
    }

    private suspend fun rearmLater(
        context: Context, handled: Set<Long>, delayMs: Long, wake: Boolean = true, weak: Boolean = false,
        last: Boolean = false,
    ) = syncLock.withLock {
        if (!SettingsRepository.get(context).snapshot().isActive) return@withLock
        // Without waking, the watch below decides: if it stays silent, Wi-Fi is no longer weak.
        NetworkWatcher.scheduleRearm(context, handled, delayMs, wake, weak && wake, last)
        if (!wake) NetworkWatcher.watchMobile(context, handled, weak)
    }

    /** Idempotent. [force]: see [NetworkWatcher.register], `false` only for plain process starts. */
    suspend fun sync(context: Context, force: Boolean = true) = syncLock.withLock {
        val settings = SettingsRepository.get(context).snapshot()
        if (settings.isActive) NetworkWatcher.register(context, force) else NetworkWatcher.unregister(context)
        if (settings.isActive && settings.reliableMode) GuardService.start(context) else GuardService.stop(context)
    }
}
