package dev.hiarni.wifidisabler.core

import android.content.Context
import android.net.wifi.WifiManager

/** Swappable for tests or a later Shizuku/root backend. */
fun interface WifiSwitch {
    /** @return `true` if the system accepted the request. */
    fun disable(): Boolean
}

/** Since Android 10 [WifiManager.setWifiEnabled] only works for apps targeting API 28 or lower, hence targetSdk 28. */
class LegacyWifiSwitch(context: Context) : WifiSwitch {
    private val wifiManager = context.applicationContext.getSystemService(WifiManager::class.java)

    @Suppress("DEPRECATION")
    override fun disable(): Boolean = runCatching { wifiManager.setWifiEnabled(false) }.getOrDefault(false)
}
