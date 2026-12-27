package dev.hiarni.wifidisabler.core

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.SystemClock
import dev.hiarni.wifidisabler.receiver.NetworkEventReceiver

/**
 * System-held callback: Android wakes the app on demand, no service needed.
 * Lost on reboot or app update; [dev.hiarni.wifidisabler.receiver.BootReceiver] re-arms it.
 *
 * Android reports only once per registration and drops it 5 s after the broadcast has finished, including a
 * newer registration made in the meantime. A new one while still connected reports the same network at once.
 * So [scheduleRearm] registers again later, once the reported network is gone (see [Guard.rearm]).
 */
object NetworkWatcher {
    const val ACTION_WIFI_AVAILABLE = "dev.hiarni.wifidisabler.action.WIFI_AVAILABLE"
    const val ACTION_REARM = "dev.hiarni.wifidisabler.action.REARM"
    const val EXTRA_HANDLED = "handled"
    private const val REQUEST_CODE = 1

    /** Covers a slow or killed receiver: its time limit plus the 5 s until Android drops the registration. */
    const val REARM_FALLBACK_MS = 15_000L
    const val REARM_MS = 8_000L

    /** While the same network stays connected. */
    const val RECHECK_MS = 60_000L

    /** Every Wi-Fi network, also local-only ones without internet (e.g. car or device hotspots). */
    val wifiRequest: NetworkRequest = NetworkRequest.Builder()
        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .build()

    private fun mutableFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0

    private fun pendingIntent(context: Context, flags: Int): PendingIntent? {
        val intent = Intent(context, NetworkEventReceiver::class.java).setAction(ACTION_WIFI_AVAILABLE)
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags or mutableFlag())
    }

    /**
     * @param force re-register anyway; the system then reports the current network again.
     * Wanted after settings changes, not on every process start.
     */
    fun register(context: Context, force: Boolean = true) {
        val app = context.applicationContext
        if (!force && pendingIntent(app, PendingIntent.FLAG_NO_CREATE) != null) return
        val cm = app.getSystemService(ConnectivityManager::class.java) ?: return
        val pi = pendingIntent(app, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        // Re-registering the same PendingIntent replaces the previous request – safe to call repeatedly.
        runCatching { cm.registerNetworkCallback(wifiRequest, pi) }
    }

    /**
     * @param handled networks already dealt with; only another one is worth a new report.
     * Does not wake the device: joining a network wakes it anyway.
     */
    fun scheduleRearm(context: Context, handled: Set<Long>, delayMs: Long) {
        val app = context.applicationContext
        val intent = Intent(app, NetworkEventReceiver::class.java).setAction(ACTION_REARM)
            .putExtra(EXTRA_HANDLED, handled.toLongArray())
        val pi = PendingIntent.getBroadcast(
            app, REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        app.getSystemService(AlarmManager::class.java)
            ?.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + delayMs, pi)
    }

    /** A pending re-arm stays: it ends by itself while paused and heals a quick pause and resume. */
    fun unregister(context: Context) {
        val app = context.applicationContext
        val cm = app.getSystemService(ConnectivityManager::class.java) ?: return
        val pi = pendingIntent(app, PendingIntent.FLAG_NO_CREATE) ?: return
        runCatching { cm.unregisterNetworkCallback(pi) }
        pi.cancel()
    }
}
