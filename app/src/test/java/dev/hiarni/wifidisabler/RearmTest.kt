package dev.hiarni.wifidisabler

import android.app.AlarmManager
import android.content.ContextWrapper
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.SystemClock
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.core.NetworkWatcher
import dev.hiarni.wifidisabler.core.Ssid
import dev.hiarni.wifidisabler.data.SettingsRepository
import dev.hiarni.wifidisabler.receiver.BootReceiver
import dev.hiarni.wifidisabler.receiver.NetworkEventReceiver
import dev.hiarni.wifidisabler.service.GuardService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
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
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

/** Android drops the registration after its first report; without re-arming, the guard would work only once. */
@Suppress("DEPRECATION")
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RearmTest {
    private val app = RuntimeEnvironment.getApplication()
    private val repo = SettingsRepository.get(app)
    private val cm = app.getSystemService(ConnectivityManager::class.java)
    private val wifi = app.getSystemService(WifiManager::class.java)
    private val alarms = shadowOf(app.getSystemService(AlarmManager::class.java))

    @Before fun setUp(): Unit = runBlocking {
        repo.addBlocked("Car Hotspot")
        repo.setEnabled(true)
        repo.setReliableMode(false)
        repo.clearEvents()
        wifi.setWifiEnabled(true)
        shadowOf(wifi.connectionInfo).setSSID("Home")
        shadowOf(cm).clearAllNetworks()
        Guard.sync(app)
    }

    private fun connect(id: Int): Network = ShadowNetwork.newInstance(id).also {
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(cm).addNetwork(it, null)
        shadowOf(cm).setNetworkCapabilities(it, caps)
    }

    private fun registrations(action: String) =
        shadowOf(cm).networkCallbackPendingIntents.filter { shadowOf(it).savedIntent.action == action }

    private val registered get() = registrations(NetworkWatcher.ACTION_WIFI_AVAILABLE).isNotEmpty()

    private fun receive(intent: Intent) = runBlocking { NetworkEventReceiver().handle(app, intent) }

    /** What Android does: report once, then drop the registration. */
    private fun report() {
        receive(Intent(NetworkWatcher.ACTION_WIFI_AVAILABLE))
        registrations(NetworkWatcher.ACTION_WIFI_AVAILABLE).forEach { cm.unregisterNetworkCallback(it) }
        assertFalse(registered)
    }

    /** Runs the pending alarm the way the receiver does. */
    private fun fireRearm() {
        val intent: Intent = shadowOf(alarms.scheduledAlarms.single().operation).savedIntent
        alarms.nextScheduledAlarm
        assertEquals(NetworkWatcher.ACTION_REARM, intent.action)
        receive(intent)
    }

    private fun mobileReport() = shadowOf(registrations(NetworkWatcher.ACTION_MOBILE_AVAILABLE).single()).savedIntent

    private fun nextDelay() = alarms.scheduledAlarms.single().triggerAtMs - SystemClock.elapsedRealtime()

    @Test fun `registers again once the reported network is gone`() {
        val home = connect(101)
        report()
        shadowOf(cm).removeNetwork(home)
        fireRearm()
        assertTrue(registered)
        // One fallback in case the new registration was dropped, then silence.
        fireRearm()
        assertTrue(registered)
        assertTrue(alarms.scheduledAlarms.isEmpty())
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

    @Test fun `mobile data taking over registers again at once`() {
        val home = connect(101)
        report()
        fireRearm()
        val mobile = mobileReport()

        shadowOf(cm).removeNetwork(home)
        receive(mobile)
        assertTrue(registered)
    }

    @Test fun `Wi-Fi that stays although mobile data took over is checked soon once, then rarely`() {
        val home = connect(101)
        report()
        fireRearm()

        receive(mobileReport())
        assertEquals(NetworkWatcher.SETTLE_MS, nextDelay())
        fireRearm()
        receive(mobileReport())
        assertEquals(NetworkWatcher.WEAK_WIFI_MS, nextDelay())
        assertFalse(registered)

        shadowOf(cm).removeNetwork(home)
        fireRearm()
        assertTrue(registered)
    }

    @Test fun `two networks at once are looked at again when one goes`() {
        val home = connect(101)
        connect(102)
        report()
        shadowOf(cm).removeNetwork(home)
        fireRearm()
        assertTrue(registered)
    }

    @Test fun `a process start does not report the same network again`() {
        connect(101)
        report()
        registrations(NetworkWatcher.ACTION_WIFI_AVAILABLE).forEach { it.cancel() }
        runBlocking { Guard.sync(app, force = false) }
        assertFalse(registered)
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
        val known = shadowOf(cm).networkCallbacks.toSet()
        val service = Robolectric.buildService(GuardService::class.java).create()
        val callback = (shadowOf(cm).networkCallbacks - known).single()

        val car = connect(103)
        shadowOf(wifi.connectionInfo).setSSID("Car Hotspot")
        callback.onAvailable(car)
        runBlocking { withTimeout(10_000) { repo.settings.first { it.events.isNotEmpty() } } }
        assertFalse(wifi.isWifiEnabled)

        service.destroy()
        assertEquals(before, shadowOf(cm).networkCallbacks.size)
    }

    @Test fun `a receiver killed while reading the name leaves an alarm behind`() {
        connect(101)
        shadowOf(wifi.connectionInfo).setSSID(Ssid.UNKNOWN)
        runBlocking {
            withTimeoutOrNull(500) { NetworkEventReceiver().handle(app, Intent(NetworkWatcher.ACTION_WIFI_AVAILABLE)) }
        }
        assertEquals(1, alarms.scheduledAlarms.size)
    }

    @Test fun `a late alarm of the old network does not leave the watch dead`() {
        val home = connect(101)
        report()
        fireRearm()
        val late = Intent(shadowOf(alarms.scheduledAlarms.single().operation).savedIntent)
        shadowOf(cm).removeNetwork(home)
        receive(mobileReport())
        val car = connect(102)
        receive(Intent(NetworkWatcher.ACTION_WIFI_AVAILABLE))
        shadowOf(cm).removeNetwork(car)
        receive(late)
        // The system now drops the registration made too soon after the report.
        registrations(NetworkWatcher.ACTION_WIFI_AVAILABLE).forEach { cm.unregisterNetworkCallback(it) }
        fireRearm()
        assertTrue(registered)
    }

    @Test fun `Wi-Fi that recovered is checked soon again when mobile data takes over later`() {
        connect(101)
        report()
        fireRearm()
        receive(mobileReport())
        fireRearm()
        ShadowSystemClock.advanceBy(Duration.ofMinutes(10))
        receive(mobileReport())
        assertEquals(NetworkWatcher.SETTLE_MS, nextDelay())
    }

    @Test fun `a check killed on the way leaves an alarm behind`() {
        connect(101)
        report()
        val intent = shadowOf(alarms.scheduledAlarms.single().operation).savedIntent
        alarms.nextScheduledAlarm
        val dying = object : ContextWrapper(app) {
            override fun getApplicationContext() = this
            override fun getSystemService(name: String): Any? =
                if (name == WIFI_SERVICE) error("killed") else super.getSystemService(name)
        }
        assertThrows(IllegalStateException::class.java) { runBlocking { NetworkEventReceiver().handle(dying, intent) } }
        assertEquals(NetworkWatcher.REARM_FALLBACK_MS, nextDelay())
    }

    @Test fun `a reboot registers again`() {
        registrations(NetworkWatcher.ACTION_WIFI_AVAILABLE).forEach { cm.unregisterNetworkCallback(it) }
        runBlocking { BootReceiver().handle(app, Intent(Intent.ACTION_BOOT_COMPLETED)) }
        assertTrue(registered)
    }
}
