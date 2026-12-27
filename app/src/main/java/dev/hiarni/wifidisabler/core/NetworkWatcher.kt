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
 * So the app registers again later, once the reported network is gone (see [Guard.rearm]): [scheduleRearm]
 * checks by alarm, [watchMobile] reacts at once when mobile data takes over from Wi-Fi.
 */
object NetworkWatcher {
    const val ACTION_WIFI_AVAILABLE = "dev.hiarni.wifidisabler.action.WIFI_AVAILABLE"
    const val ACTION_REARM = "dev.hiarni.wifidisabler.action.REARM"
    const val ACTION_MOBILE_AVAILABLE = "dev.hiarni.wifidisabler.action.MOBILE_AVAILABLE"
    const val EXTRA_HANDLED = "handled"

    /** Mobile data had already taken over at the last look, with Wi-Fi still connected. */
    const val EXTRA_WEAK = "weak"

    /** Like [EXTRA_WEAK] for [watchMobile]: only a report before this time (elapsedRealtime) means "still weak". */
    const val EXTRA_WEAK_UNTIL = "weakUntil"
    private const val WEAK_REPORT_MS = 10_000L

    /** The alarm is only a fallback and sets no further one, otherwise it would repeat forever. */
    const val EXTRA_LAST = "last"
    private const val REQUEST_CODE = 1

    /** Covers a slow or killed receiver: its time limit plus the 5 s until Android drops the registration. */
    const val REARM_FALLBACK_MS = 15_000L
    const val REARM_MS = 8_000L

    /** Mobile data counts as in use for up to 30 s after Wi-Fi took over; watching it earlier reports it at once. */
    const val SETTLE_MS = 45_000L

    /** While the same network stays connected; only with the device awake. */
    const val RECHECK_MS = 60_000L

    /** Mobile data took over although Wi-Fi is still connected, e.g. Wi-Fi without internet. */
    const val WEAK_WIFI_MS = 300_000L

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
     * Wanted after settings changes, not on every process start: a known re-arm alarm takes care of it.
     */
    fun register(context: Context, force: Boolean = true) {
        val app = context.applicationContext
        if (!force &&
            (pendingIntent(app, PendingIntent.FLAG_NO_CREATE) ?: rearmIntent(app, PendingIntent.FLAG_NO_CREATE)) != null
        ) {
            return
        }
        val cm = app.getSystemService(ConnectivityManager::class.java) ?: return
        val pi = pendingIntent(app, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        // Re-registering the same PendingIntent replaces the previous request – safe to call repeatedly.
        runCatching { cm.registerNetworkCallback(wifiRequest, pi) }
    }

    /**
     * @param handled networks already dealt with; only another one is worth a new report.
     * @param wake without it, Android may hold the alarm back for an hour or more while the screen is off.
     */
    fun scheduleRearm(context: Context, handled: Set<Long>, delayMs: Long, wake: Boolean, weak: Boolean, last: Boolean) {
        val app = context.applicationContext
        val pi = rearmIntent(app, PendingIntent.FLAG_UPDATE_CURRENT, handled, weak, last) ?: return
        val type = if (wake) AlarmManager.ELAPSED_REALTIME_WAKEUP else AlarmManager.ELAPSED_REALTIME
        app.getSystemService(AlarmManager::class.java)?.set(type, SystemClock.elapsedRealtime() + delayMs, pi)
    }

    private fun rearmIntent(
        context: Context, flags: Int, handled: Set<Long> = emptySet(), weak: Boolean = false,
        last: Boolean = false,
    ): PendingIntent? =
        PendingIntent.getBroadcast(
            context, REQUEST_CODE,
            Intent(context, NetworkEventReceiver::class.java).setAction(ACTION_REARM)
                .putExtra(EXTRA_HANDLED, handled.toLongArray()).putExtra(EXTRA_WEAK, weak).putExtra(EXTRA_LAST, last),
            flags or PendingIntent.FLAG_IMMUTABLE,
        )

    /** FOREGROUND: also reported when mobile data was kept running beside Wi-Fi and now takes over. */
    fun watchMobile(context: Context, handled: Set<Long>, weak: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val app = context.applicationContext
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_FOREGROUND)
            .build()
        val intent = Intent(app, NetworkEventReceiver::class.java).setAction(ACTION_MOBILE_AVAILABLE)
            .putExtra(EXTRA_HANDLED, handled.toLongArray())
            .putExtra(EXTRA_WEAK_UNTIL, if (weak) SystemClock.elapsedRealtime() + WEAK_REPORT_MS else 0L)
        val pi = PendingIntent.getBroadcast(app, REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT or mutableFlag())
        runCatching { app.getSystemService(ConnectivityManager::class.java)?.registerNetworkCallback(request, pi) }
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
