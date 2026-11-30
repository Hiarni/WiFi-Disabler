package dev.hiarni.wifidisabler

import android.Manifest
import dev.hiarni.wifidisabler.core.SetupState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SetupStateTest {
    private val app = RuntimeEnvironment.getApplication()

    @Test fun `approximate location is enough for targetSdk 28`() {
        shadowOf(app).grantPermissions(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
        )
        val setup = SetupState.read(app)
        assertTrue(setup.locationGranted)
        assertTrue(setup.backgroundLocationGranted)
    }

    @Test fun `background access without location access does not count`() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        val setup = SetupState.read(app)
        assertFalse(setup.locationGranted)
        assertFalse(setup.backgroundLocationGranted)
    }
}
