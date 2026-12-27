package dev.hiarni.wifidisabler.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.os.IBinder
import dev.hiarni.wifidisabler.WifiDisablerApp
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.core.NetworkWatcher
import dev.hiarni.wifidisabler.core.Notifier
import dev.hiarni.wifidisabler.core.WifiReader
import kotlinx.coroutines.launch

/**
 * Reliable mode: keeps the process alive on systems that kill background apps and sees every
 * connection at once, without the re-arm gap of [NetworkWatcher].
 */
class GuardService : Service() {
    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = check()

        /** Two networks overlapped during a switch: now the name of the remaining one can be read. */
        override fun onLost(network: Network) {
            if (WifiReader.isWifiConnected(applicationContext)) check()
        }

        private fun check() {
            (application as WifiDisablerApp).appScope.launch { Guard.onWifiAvailable(applicationContext) }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        runCatching {
            getSystemService(ConnectivityManager::class.java)
                ?.registerNetworkCallback(NetworkWatcher.wifiRequest, networkCallback)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Android crashes the app if a service started this way stops before startForeground().
        startForeground(Notifier.ID_SERVICE, Notifier.serviceNotification(this))
        foreground = true
        // A stop() that came too early is carried out here. After a sticky restart `wanted` is false too;
        // the app start that comes with it (Guard.sync) starts the service again if it is still wanted.
        if (!wanted) stopSelf(startId) // with the id: a start() that is already on its way wins
        return START_STICKY
    }

    override fun onDestroy() {
        foreground = false
        runCatching { getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(networkCallback) }
        super.onDestroy()
    }

    companion object {
        @Volatile private var wanted = false
        @Volatile private var foreground = false

        fun start(context: Context) {
            wanted = true
            runCatching {
                context.startForegroundService(Intent(context, GuardService::class.java))
            }
        }

        fun stop(context: Context) {
            wanted = false
            // Not yet in the foreground: stopping now would crash; onStartCommand stops it instead.
            if (foreground) context.stopService(Intent(context, GuardService::class.java))
        }
    }
}
