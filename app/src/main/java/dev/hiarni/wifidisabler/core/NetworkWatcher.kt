package dev.hiarni.wifidisabler.core

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import dev.hiarni.wifidisabler.receiver.NetworkEventReceiver

/**
 * System-held callback: Android wakes the app on demand, no service needed.
 * Lost on reboot or app update; [dev.hiarni.wifidisabler.receiver.BootReceiver] re-arms it.
 */
object NetworkWatcher {
    const val ACTION_WIFI_AVAILABLE = "dev.hiarni.wifidisabler.action.WIFI_AVAILABLE"
    private const val REQUEST_CODE = 1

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

    fun unregister(context: Context) {
        val app = context.applicationContext
        val cm = app.getSystemService(ConnectivityManager::class.java) ?: return
        val pi = pendingIntent(app, PendingIntent.FLAG_NO_CREATE) ?: return
        runCatching { cm.unregisterNetworkCallback(pi) }
        pi.cancel()
    }
}
