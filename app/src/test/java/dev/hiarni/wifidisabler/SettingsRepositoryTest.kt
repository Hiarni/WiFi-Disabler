package dev.hiarni.wifidisabler

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dev.hiarni.wifidisabler.core.GuardEvent
import dev.hiarni.wifidisabler.data.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsRepositoryTest {
    @Test fun `the first network starts the guard, later ones keep a pause`() = runBlocking {
        val repo = SettingsRepository.get(RuntimeEnvironment.getApplication())
        repo.snapshot().blocked.forEach { repo.removeBlocked(it) }

        // A pause left over from an empty list must not survive the first network.
        repo.setEnabled(false)
        repo.addBlocked("Office")
        assertTrue(repo.snapshot().enabled)

        repo.setEnabled(false)
        repo.addBlocked("Car")
        assertFalse(repo.snapshot().enabled)
        assertEquals(setOf("Office", "Car"), repo.snapshot().blocked)
    }

    @Test fun `parallel toggles are not lost`() = runBlocking {
        val repo = SettingsRepository.get(RuntimeEnvironment.getApplication())
        val before = repo.snapshot().enabled
        List(20) { launch(Dispatchers.IO) { repo.toggleEnabled() } }.joinAll()
        assertEquals(before, repo.snapshot().enabled)
    }

    @Test fun `a full storage does not crash`() = runBlocking {
        val full = object : DataStore<Preferences> {
            override val data = flowOf(emptyPreferences())
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) = throw IOException("ENOSPC")
        }
        SettingsRepository(full).addEvent(GuardEvent(1L, "Office", false))
    }
}
