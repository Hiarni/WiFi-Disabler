package dev.hiarni.wifidisabler.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager

/** Reads the currently connected Wi-Fi network name. Requires location access + location enabled. */
object WifiReader {
    @Suppress("DEPRECATION")
    fun currentSsid(context: Context): String? {
        val app = context.applicationContext
        if (!isWifiConnected(app)) return null
        val wifi = app.getSystemService(WifiManager::class.java) ?: return null
        return Ssid.normalize(runCatching { wifi.connectionInfo?.ssid }.getOrNull())
    }

    @Suppress("DEPRECATION")
    fun isWifiConnected(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(ConnectivityManager::class.java) ?: return false
        return cm.allNetworks.any { network ->
            cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
    }

    /** `false` while Wi-Fi is off or already switching off. */
    fun isWifiEnabled(context: Context): Boolean {
        val wifi = context.applicationContext.getSystemService(WifiManager::class.java) ?: return false
        return wifi.wifiState == WifiManager.WIFI_STATE_ENABLED
    }
}
