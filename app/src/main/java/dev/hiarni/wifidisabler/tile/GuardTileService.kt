package dev.hiarni.wifidisabler.tile

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dev.hiarni.wifidisabler.R
import dev.hiarni.wifidisabler.WifiDisablerApp
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.data.Settings
import dev.hiarni.wifidisabler.data.SettingsRepository
import dev.hiarni.wifidisabler.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Quick Settings tile to pause/resume the guard without opening the app. */
class GuardTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Last rendered state; without networks a tap opens the app instead of silently pausing it. */
    @Volatile private var noNetworks = false

    override fun onStartListening() {
        super.onStartListening()
        scope.launch { render(SettingsRepository.get(this@GuardTileService).snapshot()) }
    }

    override fun onClick() {
        super.onClick()
        if (noNetworks) {
            openApp()
            return
        }
        // Process-wide scope: closing the panel right after the tap destroys this service, but the
        // watcher must still be re-armed or released.
        (application as WifiDisablerApp).appScope.launch {
            val repo = SettingsRepository.get(this@GuardTileService)
            repo.setEnabled(!repo.snapshot().enabled)
            Guard.sync(this@GuardTileService)
            render(repo.snapshot())
        }
    }

    // The Intent variant is only blocked for targetSdk 34+; this app stays at 28.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivityAndCollapse(intent) }
    }

    private suspend fun render(settings: Settings) = withContext(Dispatchers.Main) {
        noNetworks = settings.blocked.isEmpty()
        val tile = qsTile ?: return@withContext
        tile.state = if (settings.isActive) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.app_name)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                settings.blocked.isEmpty() -> getString(R.string.tile_no_networks)
                settings.enabled -> resources.getQuantityString(
                    R.plurals.networks_count, settings.blocked.size, settings.blocked.size,
                )
                else -> getString(R.string.status_paused)
            }
        }
        tile.updateTile()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
