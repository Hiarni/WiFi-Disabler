package dev.hiarni.wifidisabler

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import dev.hiarni.wifidisabler.core.GuardEvent
import dev.hiarni.wifidisabler.core.SetupState
import dev.hiarni.wifidisabler.data.Settings
import dev.hiarni.wifidisabler.ui.MainActions
import dev.hiarni.wifidisabler.ui.MainScreen
import dev.hiarni.wifidisabler.ui.UiState
import dev.hiarni.wifidisabler.ui.theme.WifiDisablerTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en")
class MainScreenTest {
    @get:Rule val compose = createComposeRule()

    private val ready = SetupState(true, true, true, true)

    private fun show(settings: Settings, onEnabled: (Boolean) -> Unit = {}) = compose.setContent {
        WifiDisablerTheme(dynamicColor = false) {
            MainScreen(
                UiState(settings = settings, setup = ready, loaded = true),
                MainActions(onEnabledChange = onEnabled),
            )
        }
    }

    @Test fun `status card cannot pause without networks`() {
        val changes = mutableListOf<Boolean>()
        show(Settings()) { changes += it }
        compose.onNodeWithText("No networks yet").performClick()
        assertEquals(emptyList<Boolean>(), changes)
    }

    @Test fun `status card pauses with networks`() {
        val changes = mutableListOf<Boolean>()
        show(Settings(blocked = setOf("Office"))) { changes += it }
        compose.onNodeWithText("Active").performClick()
        assertEquals(listOf(false), changes)
    }

    @Test fun `log shows every stored entry`() {
        val events = (1..GuardEvent.MAX_ENTRIES).map { GuardEvent(it * 60_000L, "Net $it", true) }
        show(Settings(blocked = setOf("Office"), events = events))
        compose.onNode(hasScrollAction()).performScrollToKey("history")
        // The last entry, far beyond the 8 shown before 1.1.2.
        compose.onNodeWithText("Net ${GuardEvent.MAX_ENTRIES}").assertExists()
    }
}
