<div align="center">

<picture><img src="docs/flags/de.png" height="14" alt=""></picture> <a href="README.md">Deutsch</a> &nbsp;·&nbsp; <picture><img src="docs/flags/gb.png" height="14" alt=""></picture> <b>English</b>

<picture><img src="docs/icon.png" width="112" alt="WiFi Disabler"></picture>

# WiFi Disabler

**Turns Wi-Fi off automatically as soon as your Android device connects to a network you chose.**

[Download](../../releases/latest) · [Setup](#setup) · [Features](#features) · [Changelog](CHANGELOG.en.md)

</div>

<table>
<tr>
<td width="33%"><img src="docs/en/start.png" alt="Home"></td>
<td width="33%"><img src="docs/en/dark.png" alt="Dark theme"></td>
<td width="33%"><img src="docs/en/setup.png" alt="Setup"></td>
</tr>
</table>

## Setup

Download `WiFi-Disabler-vX.Y.Z.apk` from [Releases](../../releases/latest) and install it. Android or Play Protect
will warn that the app was built for an older version of Android. That is intended (see
[Why Android 9?](#why-android-9)), so choose *Install anyway*.

> **From 1.1.x to 1.2.0:** the app has a new signing key, so Android won't accept it as an update. Uninstall the old
> version once, install 1.2.0 and add your networks again.

1. **Add a network:** tap *Add “…”* while connected, or type its name (SSID).
2. **Location › Allow all the time:** Android only reveals Wi-Fi names to apps with location access, also in the background.
3. **Keep location turned on:** with location off, Android hides network names from every app.
4. **Allow notifications** (Android 13+): Android asks as soon as the first network is on the list. It's the only
   way to learn when Wi-Fi could not be switched off or the Wi-Fi name can't be read.

That's it. The app only shows steps that are still missing. It doesn't have to keep running: Android wakes it as
soon as the device joins a Wi-Fi network.

### If the system stops the app

- **Battery › Unrestricted:** the app shows this step while it is missing.
- **Autostart:** only exists on Xiaomi (including Redmi, POCO), Huawei, Honor, Oppo, Realme, OnePlus, Vivo (including
  iQOO), Meizu, Tecno, Infinix and itel, where the app opens the right page directly. Samsung, Pixel, Motorola and others don't have this setting and don't need
  it. On Samsung, just don't list the app as sleeping under *Battery › Background usage limits*.
- **Cleaning and *Force stop*:** memory boosters, cleaner apps and *Force stop* in the app info stop the app
  completely. Android also drops the Wi-Fi watch, and no app may restart itself after that. WiFi Disabler stays off
  until you open it again. Fix: lock the app in the recent apps overview (lock icon or *Keep open*) or exclude it in
  the cleaner. *Clear cache* is harmless, *Clear storage* also deletes your network list.
- **Reliable mode:** a silent background service that Android restarts after a normal stop. Android requires a
  notification for it. *Hide notification* in the app switches it off, the service keeps running.

Device-specific guides are on [dontkillmyapp.com](https://dontkillmyapp.com).

> If you only never want to join a network again, you don't need an app: forget the network or turn off
> *Auto-connect* in the Wi-Fi settings.

## Features

| | |
|---|---|
| **Network list** | Add the current network with one tap or type an SSID, also networks without internet such as car hotspots |
| **Unobtrusive** | No permanent notification, no questions after setup, active again on its own after a restart or update |
| **Pause** | With a switch in the app or the Quick Settings tile; without networks the tile opens the app |
| **Notices** | Always reports when Wi-Fi can't be switched off or the Wi-Fi name can't be read; optionally a silent notice for every switch-off |
| **Reliable mode** | Optional silent background service for systems that stop apps |
| **Log** | The last 20 switch-offs, stored locally only |
| **Design** | Light or dark following the system, on Android 12+ in your wallpaper colours |
| **Language** | German or English, following the system |

## Why Android 9?

Since Android 10, only apps that target Android 9 (API 28) may switch Wi-Fi off via `setWifiEnabled()`. For all
others it silently does nothing; the only official alternatives are root, Shizuku/ADB or device owner. The app
therefore targets API 28 on purpose. That works without root from Android 8 to today, but rules out Google Play.
Should Android ever stop installing apps with this target, a Shizuku or root path can be added.

Limits: Wi-Fi can only be switched off *after* the connection exists, so a few seconds of traffic through that
network are possible. Wi-Fi then stays off. Matching is by name only, any network with the same SSID triggers.

## Privacy

No account, no ads, no tracking and no internet permission. Only the network list, settings and log are stored,
on the device only.

The location permission is used solely to read the Wi-Fi name; the app never requests a position. Notifications
and the foreground service are only used for reliable mode, error reports and the optional notices. If Android's
device backup is enabled, the system may include the settings in it.

## Build

With JDK 17 and the Android SDK:

```sh
./gradlew testDebugUnitTest lintRelease assembleRelease
```

The screenshots above are rendered from the tests, without an emulator: `./gradlew recordRoborazziDebug`.

Without a signing key the APK is built unsigned. Signing uses the environment variables `SIGNING_KEYSTORE` and
`SIGNING_PASSWORD`; the workflow takes both from GitHub secrets. Every push to `main` with a new version builds the
signed APK and publishes it as a release.

## License

The code is licensed under the [MIT License](LICENSE). Bundled libraries have their own licenses, see
[third-party notices](THIRD_PARTY_NOTICES.md).

Wi-Fi® is a registered trademark of the Wi-Fi Alliance, Android a trademark of Google LLC. WiFi Disabler is an
independent project and not affiliated with any of them. The icon is original artwork, not the Wi-Fi logo.
