package dev.hiarni.wifidisabler.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager

/** Needs location access and location switched on. */
object WifiReader {
    @Suppress("DEPRECATION")
    fun currentSsid(context: Context): String? {
        val app = context.applicationContext
        if (!isWifiConnected(app)) return null
        val wifi = app.getSystemService(WifiManager::class.java) ?: return null
        return Ssid.normalize(runCatching { wifi.connectionInfo?.ssid }.getOrNull())
    }

    fun isWifiConnected(context: Context): Boolean = wifiNetworks(context).isNotEmpty()

    /** Handles of all connected Wi-Fi networks; every new connection gets a new one. */
    @Suppress("DEPRECATION")
    fun wifiNetworks(context: Context): Set<Long> {
        val cm = context.applicationContext.getSystemService(ConnectivityManager::class.java) ?: return emptySet()
        return cm.allNetworks.filter { network ->
            cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }.map { it.networkHandle }.toSet()
    }

    /** `false` while Wi-Fi is off or already switching off. */
    fun isWifiEnabled(context: Context): Boolean {
        val wifi = context.applicationContext.getSystemService(WifiManager::class.java) ?: return false
        return wifi.wifiState == WifiManager.WIFI_STATE_ENABLED
    }
}
