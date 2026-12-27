package dev.hiarni.wifidisabler

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import dev.hiarni.wifidisabler.data.SettingsRepository
import dev.hiarni.wifidisabler.ui.MainViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities

@Suppress("DEPRECATION")
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MainViewModelTest {
    private val app = RuntimeEnvironment.getApplication()
    private val repo = SettingsRepository.get(app)

    @Test fun `a listed network joined before the setup was finished is switched off on return`() = runBlocking {
        repo.clearEvents()
        repo.addBlocked("Car Hotspot")
        repo.setEnabled(true)
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
        val wifi = app.getSystemService(WifiManager::class.java)
        wifi.setWifiEnabled(true)
        shadowOf(wifi.connectionInfo).setSSID("Car Hotspot")

        MainViewModel(app).refresh()

        val events = withTimeout(10_000) { repo.settings.first { it.events.isNotEmpty() } }.events
        assertEquals(listOf("Car Hotspot"), events.map { it.ssid })
        assertFalse(wifi.isWifiEnabled)
    }
}
