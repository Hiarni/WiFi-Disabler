package dev.hiarni.wifidisabler.receiver

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.core.NetworkWatcher

/** Target of the system-held network callbacks and of the re-arm alarm, all set by [NetworkWatcher]. */
class NetworkEventReceiver : AsyncReceiver() {
    override suspend fun handle(context: Context, intent: Intent) {
        val handled = intent.getLongArrayExtra(NetworkWatcher.EXTRA_HANDLED)?.toSet().orEmpty()
        when (intent.action) {
            NetworkWatcher.ACTION_WIFI_AVAILABLE -> Guard.onReported(context)
            NetworkWatcher.ACTION_REARM -> Guard.rearm(
                context, handled, mobile = false,
                weak = intent.getBooleanExtra(NetworkWatcher.EXTRA_WEAK, false),
                last = intent.getBooleanExtra(NetworkWatcher.EXTRA_LAST, false),
            )
            NetworkWatcher.ACTION_MOBILE_AVAILABLE -> Guard.rearm(
                context, handled, mobile = true,
                weak = SystemClock.elapsedRealtime() < intent.getLongExtra(NetworkWatcher.EXTRA_WEAK_UNTIL, 0L),
                last = false,
            )
        }
    }
}
