package dev.hiarni.wifidisabler

import dev.hiarni.wifidisabler.core.Guard
import dev.hiarni.wifidisabler.data.SettingsRepository
import dev.hiarni.wifidisabler.service.GuardService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GuardServiceTest {
    private val app = RuntimeEnvironment.getApplication()
    private val repo = SettingsRepository.get(app)

    /**
     * Goes through Guard.sync like the app does: the app start also runs a sync in the background,
     * and with the settings stored first it decides the same way, whenever it runs.
     */
    private fun reliableMode(on: Boolean) = runBlocking {
        repo.addBlocked("Car Hotspot")
        repo.setEnabled(true)
        repo.setReliableMode(on)
        Guard.sync(app)
    }

    /** Brings the service up the way Android does after start(): create, then onStartCommand. */
    private fun comeUp() = Robolectric.buildService(GuardService::class.java).create().startCommand(0, 1).get()

    @Test fun `a stop that comes before the service is up still ends it`() {
        reliableMode(true)
        reliableMode(false)
        assertTrue(shadowOf(comeUp()).isStoppedBySelf)
    }

    @Test fun `a wanted service keeps running`() {
        reliableMode(true)
        assertFalse(shadowOf(comeUp()).isStoppedBySelf)
    }
}
