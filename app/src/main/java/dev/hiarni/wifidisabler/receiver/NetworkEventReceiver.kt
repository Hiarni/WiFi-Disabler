package dev.hiarni.wifidisabler.receiver

import android.content.Context
import android.content.Intent
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.core.NetworkWatcher

/** Target of the system-held network callback and of the re-arm alarm, both set by [NetworkWatcher]. */
class NetworkEventReceiver : AsyncReceiver() {
    override suspend fun handle(context: Context, intent: Intent) {
        when (intent.action) {
            NetworkWatcher.ACTION_WIFI_AVAILABLE -> Guard.onReported(context)
            NetworkWatcher.ACTION_REARM ->
                Guard.rearm(context, intent.getLongArrayExtra(NetworkWatcher.EXTRA_HANDLED)?.toSet().orEmpty())
        }
    }
}
