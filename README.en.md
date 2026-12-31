<div align="center">

<picture><img src="docs/flags/de.png" height="14" alt=""></picture> <a href="README.md">Deutsch</a> &nbsp;·&nbsp; <picture><img src="docs/flags/gb.png" height="14" alt=""></picture> <b>English</b>

<picture><img src="docs/icon.png" width="112" alt="WiFi Disabler"></picture>

# WiFi Disabler

**Turns Wi-Fi off automatically as soon as your Android device connects to a network you chose.**

![Version](https://img.shields.io/github/v/release/Hiarni/WiFi-Disabler?label=Version&color=5b6cff)
![Android](https://img.shields.io/badge/Android-8%2B-3ddc84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-7f52ff?logo=kotlin&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-f5a623)

[**Download APK**](../../releases/latest) · [**All versions**](../../releases) · [**Changelog**](CHANGELOG.en.md)

<sub>Android 8 and newer · no root · English and German</sub>

</div>

<table>
<tr>
<td width="25%"><img src="docs/en/start.png" alt="Home"></td>
<td width="25%"><img src="docs/en/dark.png" alt="Reliable mode and log in the dark theme"></td>
<td width="25%"><img src="docs/en/setup.png" alt="Setup"></td>
<td width="25%"><img src="docs/en/reliability.png" alt="Battery and autostart steps"></td>
</tr>
</table>

## Quick start

1. [Download the APK](../../releases/latest) and install it. If Play Protect warns about an older Android version, choose *Install anyway* (see [What works, what doesn't](#what-works-what-doesnt)).
2. **Add a network:** tap *Add “…”* while connected, or type its name (SSID). If the device is connected to it right now, Wi-Fi goes off as soon as location is allowed.
3. **Location › Allow all the time** and keep location on, otherwise Android hides Wi-Fi names.
4. **Allow notifications** when Android asks (Android 13+), otherwise error reports stay invisible.

The app shows the location steps until both are done. It doesn't have to keep running: Android wakes it when the device connects to a Wi-Fi network.

> **Updating from 1.1.x:** new signing key. Uninstall the old version once and add your networks again.

## Features

| Area | What it does |
|---|---|
| **Network list** | Add the current network with one tap or type an SSID, also car hotspots without internet; the bin removes it again |
| **Pause** | With a switch in the app or the Quick Settings tile; on Android 10+ it also shows the number of networks or “Paused” |
| **Notices** | Always reports when Wi-Fi can't be switched off or the name can't be read; optionally every switch-off, always without sound |
| **Reliable mode** | Optional silent background service: always reacts at once and helps on systems that stop apps. *Hide notification* below it opens the matching setting |
| **Log** | The last 20 switch-offs with time, including failed ones; *Clear* deletes them |
| **Design** | Light or dark following the system, on Android 12+ in your wallpaper colours |
| **Language** | English or German following the system, English for any other language; on Android 13+ you can also choose it for this app alone in the Android settings |

## What works, what doesn't

- **Targets Android 9:** since Android 10 only apps targeting API 28 may switch Wi-Fi off via `setWifiEnabled()`, otherwise it takes root or Shizuku. That works from Android 8 without root, but rules out Google Play.
- **Only after connecting:** Wi-Fi goes off once the connection exists. A few seconds of traffic are possible. From Android 9 the system may later turn Wi-Fi back on by itself near saved networks; you can disable that in the Wi-Fi settings.
- **Switching directly from one Wi-Fi to the next:** Android only reports connections if the app could sign up again after the last Wi-Fi. From Android 9 this usually happens at once when mobile data takes over, otherwise about every minute, but only while the screen is on. Without mobile data or with battery restrictions, switching off can therefore come much later. In reliable mode it always happens at once.
- **By name only:** any network with the same SSID triggers.
- **Battery and autostart:** the app shows these steps until you dismiss them: battery only while it is restricted, autostart only on devices with their own block, such as Xiaomi, Huawei, Oppo or Vivo. If the system still stops the app, reliable mode helps; more on [dontkillmyapp.com](https://dontkillmyapp.com).
- **Force stop** and cleaner apps stop the app until you open it again. Fix: lock the app in the recent apps overview or exclude it in the cleaner. *Clear storage* also deletes the network list.
- **Never connecting again** needs no app: forget the network in the Wi-Fi settings.

## What you can rely on

- Only ever switches Wi-Fi off, never on, and only for networks on your list.
- Reacts to every connection to a network on your list, not just the first, even with the phone in your pocket. When it can come later is explained under [What works, what doesn't](#what-works-what-doesnt).
- Active again on its own after a restart or update. Only reliable mode shows a permanent notification, and you can hide it.
- Location is only used to read the Wi-Fi name; the app never requests a position.
- No account, no ads, no tracking. No internet permission: the app talks to no server, everything stays on the device (and in Android's device backup, if enabled).

## License

[MIT](LICENSE), without warranty. Bundled libraries have their own licenses, see [third-party notices](THIRD_PARTY_NOTICES.md). Only use on your own devices or with permission.

Wi-Fi® is a trademark of the Wi-Fi Alliance, Android a trademark of Google LLC. WiFi Disabler is not affiliated with either.

## Build

With JDK 17 and the Android SDK:

```sh
./gradlew testDebugUnitTest lintRelease assembleRelease
```

Screenshots without an emulator: `./gradlew recordRoborazziDebug`. Signing uses `SIGNING_KEYSTORE` and `SIGNING_PASSWORD`, otherwise the APK is unsigned. A push to `main` with a new version publishes a release.
