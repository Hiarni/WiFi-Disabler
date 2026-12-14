package dev.hiarni.wifidisabler.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import dev.hiarni.wifidisabler.core.Notifier

/**
 * Optional "reliable mode": a foreground service that does nothing but keep the process alive,
 * for systems that kill background apps aggressively. Detection itself still runs through the
 * system-held network callback. Its notification uses the lowest importance (no status bar icon).
 */
class GuardService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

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
