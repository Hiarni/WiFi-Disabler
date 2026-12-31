package dev.hiarni.wifidisabler

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToKey
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hiarni.wifidisabler.core.GuardEvent
import dev.hiarni.wifidisabler.core.SetupState
import dev.hiarni.wifidisabler.data.Settings
import dev.hiarni.wifidisabler.ui.MainActions
import dev.hiarni.wifidisabler.ui.MainScreen
import dev.hiarni.wifidisabler.ui.UiState
import dev.hiarni.wifidisabler.ui.theme.WifiDisablerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** README screenshots on the JVM, no emulator. Re-record: ./gradlew recordRoborazziDebug */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-$PHONE")
class ScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val now = 1_795_500_000_000L

    /** From the merged manifest, so the footer follows app/build.gradle.kts. */
    private val version = BuildConfigInfo.versionName(RuntimeEnvironment.getApplication())

    private val configured = UiState(
        settings = Settings(
            enabled = true,
            blocked = setOf("Office-Guest", "Car Hotspot", "Hotel_Lobby"),
            events = listOf(
                GuardEvent(now - 25 * 60_000L, "Car Hotspot", true),
                GuardEvent(now - 26 * 3_600_000L, "Office-Guest", true),
            ),
        ),
        setup = SetupState(locationGranted = true, backgroundLocationGranted = true, locationServiceOn = true, batteryUnrestricted = true),
        currentSsid = "Corner Cafe",
        versionName = version,
        loaded = true,
    )

    /** Options and log: reliable mode on, one switch-off failed. */
    private val inUse = configured.copy(
        settings = configured.settings.copy(
            reliableMode = true,
            notifyOnDisable = true,
            events = listOf(
                25 to "Car Hotspot", 190 to "Office-Guest", 1_480 to "Car Hotspot", 1_610 to "Hotel_Lobby",
                1_700 to "Office-Guest", 2_950 to "Car Hotspot", 3_120 to "Office-Guest", 4_390 to "Car Hotspot",
                4_560 to "Office-Guest", 5_830 to "Car Hotspot", 6_010 to "Office-Guest",
            ).map { (minutes, ssid) -> GuardEvent(now - minutes * 60_000L, ssid, ssid != "Hotel_Lobby") },
        ),
    )

    /** Battery restricted, on a device with its own autostart switch. */
    private val restricted = configured.copy(
        setup = configured.setup.copy(batteryUnrestricted = false),
        hasAutostart = true,
    )

    private val fresh = UiState(
        settings = Settings(),
        setup = SetupState(locationGranted = false, backgroundLocationGranted = false, locationServiceOn = true, batteryUnrestricted = false),
        versionName = version,
        loaded = true,
    )

    private fun shoot(dir: String, name: String, state: UiState, dark: Boolean = false, scrollTo: String? = null) {
        compose.setContent {
            WifiDisablerTheme(darkTheme = dark, dynamicColor = false) { MainScreen(state, MainActions()) }
        }
        if (scrollTo != null) compose.onNode(hasScrollAction()).performScrollToKey(scrollTo)
        compose.onRoot().captureRoboImage("../docs/$dir$name.png")
    }

    @Test fun main_de() = shoot("", "start", configured)

    @Test fun options_de_dark() = shoot("", "dunkel", inUse, dark = true, scrollTo = "options")

    @Test fun reliability_de() = shoot("", "zuverlaessigkeit", restricted)

    @Test fun setup_de() = shoot("", "einrichtung", fresh)

    @Config(qualifiers = "en-$PHONE")
    @Test fun main_en() = shoot("en/", "start", configured)

    @Config(qualifiers = "en-$PHONE")
    @Test fun options_en_dark() = shoot("en/", "dark", inUse, dark = true, scrollTo = "options")

    @Config(qualifiers = "en-$PHONE")
    @Test fun reliability_en() = shoot("en/", "reliability", restricted)

    @Config(qualifiers = "en-$PHONE")
    @Test fun setup_en() = shoot("en/", "setup", fresh)
}

private const val PHONE = "w411dp-h891dp-xxhdpi"
