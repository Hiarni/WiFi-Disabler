package dev.hiarni.wifidisabler

import android.app.AlarmManager
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.core.NetworkWatcher
import dev.hiarni.wifidisabler.core.WifiReader
import dev.hiarni.wifidisabler.data.SettingsRepository
import dev.hiarni.wifidisabler.service.GuardService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetwork
import org.robolectric.shadows.ShadowNetworkCapabilities

/** Android drops the registration after its first report; without re-arming, the guard would work only once. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RearmTest {
    private val app = RuntimeEnvironment.getApplication()
    private val repo = SettingsRepository.get(app)
    private val cm = app.getSystemService(ConnectivityManager::class.java)
    private val alarms = shadowOf(app.getSystemService(AlarmManager::class.java))

    @Before fun setUp(): Unit = runBlocking {
        repo.addBlocked("Car Hotspot")
        repo.setEnabled(true)
        repo.setReliableMode(false)
        shadowOf(cm).clearAllNetworks()
        Guard.sync(app)
    }

    private fun connect(id: Int): Network = ShadowNetwork.newInstance(id).also {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(cm).addNetwork(it, null)
        shadowOf(cm).setNetworkCapabilities(it, caps)
    }

    private val registered get() = shadowOf(cm).networkCallbackPendingIntents.isNotEmpty()

    /** What Android does: report once, then drop the registration. */
    private fun report() {
        runBlocking { Guard.onReported(app) }
        shadowOf(cm).networkCallbackPendingIntents.toList().forEach { cm.unregisterNetworkCallback(it) }
        assertFalse(registered)
    }

    /** Runs the pending alarm the way the receiver does. */
    private fun fireRearm() {
        val intent: Intent = shadowOf(alarms.scheduledAlarms.single().operation).savedIntent
        alarms.nextScheduledAlarm
        assertEquals(NetworkWatcher.ACTION_REARM, intent.action)
        runBlocking { Guard.rearm(app, intent.getLongArrayExtra(NetworkWatcher.EXTRA_HANDLED)!!.toSet()) }
    }

    @Test fun `registers again once the reported network is gone`() {
        val home = connect(101)
        report()
        shadowOf(cm).removeNetwork(home)
        fireRearm()
        assertTrue(registered)
    }

    @Test fun `waits while the same network stays, then catches a direct switch`() {
        val home = connect(101)
        report()
        fireRearm()
        // Registering now would report the same network again, in an endless loop.
        assertFalse(registered)

        shadowOf(cm).removeNetwork(home)
        connect(102)
        fireRearm()
        assertTrue(registered)
    }

    @Test fun `a pause ends the checks`() {
        connect(101)
        report()
        runBlocking { repo.setEnabled(false) }
        fireRearm()
        assertFalse(registered)
        assertTrue(alarms.scheduledAlarms.isEmpty())
    }

    @Test fun `reliable mode listens itself`() {
        val before = shadowOf(cm).networkCallbacks.size
        val service = Robolectric.buildService(GuardService::class.java).create()
        assertEquals(before + 1, shadowOf(cm).networkCallbacks.size)
        service.destroy()
        assertEquals(before, shadowOf(cm).networkCallbacks.size)
        assertTrue(WifiReader.wifiNetworks(app).isEmpty())
    }
}
