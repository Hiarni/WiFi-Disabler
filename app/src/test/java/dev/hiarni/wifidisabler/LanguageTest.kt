package dev.hiarni.wifidisabler

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LanguageTest {
    private val title get() = RuntimeEnvironment.getApplication().getString(R.string.option_reliable_title)

    @Config(qualifiers = "fr")
    @Test fun `other languages get English`() = assertEquals("Reliable mode", title)

    @Config(qualifiers = "de-rAT")
    @Test fun `German stays German`() = assertEquals("Zuverlässiger Modus", title)
}
