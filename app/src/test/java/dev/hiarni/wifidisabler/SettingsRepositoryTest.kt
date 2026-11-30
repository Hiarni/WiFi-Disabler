package dev.hiarni.wifidisabler

import dev.hiarni.wifidisabler.data.SettingsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsRepositoryTest {
    @Test fun `the first network starts the guard, later ones keep a pause`() = runBlocking {
        val repo = SettingsRepository.get(RuntimeEnvironment.getApplication())
        repo.snapshot().blocked.forEach { repo.removeBlocked(it) }

        // A pause left over from an empty list (e.g. the tile in 1.1.0) must not survive the first network.
        repo.setEnabled(false)
        repo.addBlocked("Office")
        assertTrue(repo.snapshot().enabled)

        repo.setEnabled(false)
        repo.addBlocked("Car")
        assertFalse(repo.snapshot().enabled)
        assertEquals(setOf("Office", "Car"), repo.snapshot().blocked)
    }
}
