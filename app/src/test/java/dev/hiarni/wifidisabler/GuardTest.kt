package dev.hiarni.wifidisabler

import dev.hiarni.wifidisabler.core.Guard
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GuardTest {
    private val app = RuntimeEnvironment.getApplication()

    @Test fun `a name read once is not lost by a later failed read`() = runBlocking {
        val reads = ArrayDeque(listOf(null, "Car Hotspot", null, null))
        var calls = 0
        val name = Guard.readSsid(app) { calls++; reads.removeFirstOrNull() }
        assertEquals("Car Hotspot", name)
        assertEquals(2, calls)
    }

    @Test fun `gives up when the name stays unreadable`() = runBlocking {
        var calls = 0
        assertNull(Guard.readSsid(app) { calls++; null })
        assertEquals(8, calls)
    }
}
