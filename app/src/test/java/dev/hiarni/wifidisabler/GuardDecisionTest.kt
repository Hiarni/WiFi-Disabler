package dev.hiarni.wifidisabler

import android.app.NotificationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.data.SettingsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GuardDecisionTest {
    private val app = RuntimeEnvironment.getApplication()
    private val repo = SettingsRepository.get(app)
    private val wifi = app.getSystemService(WifiManager::class.java)
    private var switchOffs = 0

    /** Stands in for setWifiEnabled(false): counts and really turns the (shadow) Wi-Fi off. */
    private val fakeSwitch = { switchOffs++; wifi.setWifiEnabled(false); true }

    @Before fun setUp(): Unit = runBlocking {
        repo.snapshot().blocked.forEach { repo.removeBlocked(it) }
        repo.clearEvents()
        repo.addBlocked("Car Hotspot")
        wifi.setWifiEnabled(true)
    }

    private fun connectWifi() {
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    private fun connected(name: String?) = runBlocking { Guard.onWifiAvailable(app, fakeSwitch) { name } }

    @Test fun `a blocked network is switched off and logged once, even when reported twice`() {
        connected("Car Hotspot")
        connected("Car Hotspot")
        assertEquals(1, switchOffs)
        assertEquals(listOf("Car Hotspot"), runBlocking { repo.snapshot().events.map { it.ssid } })
    }

    @Test fun `other networks and a paused guard leave Wi-Fi alone`() {
        connected("Home")
        runBlocking { repo.setEnabled(false) }
        connected("Car Hotspot")
        assertEquals(0, switchOffs)
    }

    @Test fun `a repeated failure on the same connection is logged once`() {
        connectWifi()
        repeat(3) { runBlocking { Guard.onWifiAvailable(app, { false }) { "Car Hotspot" } } }
        assertEquals(1, runBlocking { repo.snapshot().events.size })
    }

    @Test fun `a pause while the name is still being read counts`() {
        runBlocking {
            Guard.onWifiAvailable(app, fakeSwitch) { runBlocking { repo.setEnabled(false) }; "Car Hotspot" }
        }
        assertEquals(0, switchOffs)
    }

    @Test fun `an unreadable name while connected is reported`() {
        connectWifi()
        connected(null)
        assertEquals(0, switchOffs)
        val notifications = shadowOf(app.getSystemService(NotificationManager::class.java))
        assertEquals(1, notifications.allNotifications.size)

        connected("Home")
        assertEquals("the notice goes once a name is readable", 0, notifications.allNotifications.size)
    }
}
