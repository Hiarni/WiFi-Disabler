<div align="center">

<picture><img src="docs/flags/de.png" height="14" alt=""></picture> <a href="CHANGELOG.md">Deutsch</a> &nbsp;·&nbsp; <picture><img src="docs/flags/gb.png" height="14" alt=""></picture> <b>English</b>

<picture><img src="docs/icon.png" width="72" alt="WiFi Disabler"></picture>

# Changelog

[Download](../../releases/latest) · [README](README.en.md)

</div>

## 1.2.1

- **Wi-Fi now goes off on every connection to a listed network.** Until now the app often reacted only to the first one and then stopped. Also with the phone in your pocket; without mobile data it can come later, in reliable mode it always happens at once
- On phones set to neither German nor English, the app appears in English

<details>
<summary><picture><img align="absmiddle" src="https://cdn.jsdelivr.net/gh/Hiarni/WiFi-Disabler@main/docs/badges/fix-en-7.svg" alt="7 bug fixes – Show list"></picture></summary>

<br>

| Area | What is better now |
|:--|:--|
| <picture><img src="https://img.shields.io/badge/Detection-3B82F6?style=flat-square" alt="Detection"></picture> | Pausing also counts while the app is still reading the network name |
| <picture><img src="https://img.shields.io/badge/Setup-F59E0B?style=flat-square" alt="Setup"></picture> | If you are already on a listed network during setup, Wi-Fi goes off once location access is granted |
| <picture><img src="https://img.shields.io/badge/Setup-F59E0B?style=flat-square" alt="Setup"></picture> | The notice about an unreadable Wi-Fi name goes away once the name can be read |
| <picture><img src="https://img.shields.io/badge/Tile-14B8A6?style=flat-square" alt="Tile"></picture> | Two quick taps on the tile toggle twice |
| <picture><img src="https://img.shields.io/badge/Reliable_mode-10B981?style=flat-square" alt="Reliable mode"></picture> | The text in the app now says that this mode always reacts at once |
| <picture><img src="https://img.shields.io/badge/Log-8B5CF6?style=flat-square" alt="Log"></picture> | A switch-off that keeps failing is logged only once |
| <picture><img src="https://img.shields.io/badge/Minor-64748B?style=flat-square" alt="Minor"></picture> | No more crash when storage is full |

</details>

## 1.2.0

- **New signing key:** uninstall the old version once and add your networks again
- Reports when the Wi-Fi name can't be read

<details>
<summary><picture><img align="absmiddle" src="https://cdn.jsdelivr.net/gh/Hiarni/WiFi-Disabler@main/docs/badges/fix-en-1.svg" alt="1 bug fix – Show list"></picture></summary>

<br>

| Area | What is better now |
|:--|:--|
| <picture><img src="https://img.shields.io/badge/Controls-8B5CF6?style=flat-square" alt="Controls"></picture> | Quickly switching reliable mode on and off no longer crashes the app |

</details>

## 1.1.2

<details>
<summary><picture><img align="absmiddle" src="https://cdn.jsdelivr.net/gh/Hiarni/WiFi-Disabler@main/docs/badges/fix-en-10.svg" alt="10 bug fixes – Show list"></picture></summary>

<br>

| Area | What is better now |
|:--|:--|
| <picture><img src="https://img.shields.io/badge/Detection-3B82F6?style=flat-square" alt="Detection"></picture> | A network name read once is no longer lost to a later failed read, so Wi-Fi is still switched off |
| <picture><img src="https://img.shields.io/badge/Setup-F59E0B?style=flat-square" alt="Setup"></picture> | On Android 13+, the app asks for notifications in time, so reports about failed switch-offs arrive |
| <picture><img src="https://img.shields.io/badge/Networks-EC4899?style=flat-square" alt="Networks"></picture> | Names too long because of accented letters or emoji are caught when typed instead of silently never matching |
| <picture><img src="https://img.shields.io/badge/Networks-EC4899?style=flat-square" alt="Networks"></picture> | The first network on the list starts the guard; a leftover pause no longer sticks |
| <picture><img src="https://img.shields.io/badge/Controls-8B5CF6?style=flat-square" alt="Controls"></picture> | Without networks, the guard can no longer be paused by accident on the start screen |
| <picture><img src="https://img.shields.io/badge/Controls-8B5CF6?style=flat-square" alt="Controls"></picture> | The keyboard no longer covers the network name field |
| <picture><img src="https://img.shields.io/badge/Controls-8B5CF6?style=flat-square" alt="Controls"></picture> | In landscape, nothing sits under the camera cutout anymore |
| <picture><img src="https://img.shields.io/badge/Tile-14B8A6?style=flat-square" alt="Tile"></picture> | On the lock screen, the tile without networks opens the app after unlocking instead of invisibly behind it |
| <picture><img src="https://img.shields.io/badge/Tile-14B8A6?style=flat-square" alt="Tile"></picture> | A tap right after opening Quick Settings no longer pauses the guard without networks |
| <picture><img src="https://img.shields.io/badge/Minor-64748B?style=flat-square" alt="Minor"></picture> | The log shows all 20 stored switch-offs instead of only the last 8 |

</details>

## 1.1.1

<details>
<summary><picture><img align="absmiddle" src="https://cdn.jsdelivr.net/gh/Hiarni/WiFi-Disabler@main/docs/badges/fix-en-13.svg" alt="13 bug fixes – Show list"></picture></summary>

<br>

| Area | What is better now |
|:--|:--|
| <picture><img src="https://img.shields.io/badge/Detection-3B82F6?style=flat-square" alt="Detection"></picture> | If Android reports a network twice in quick succession, Wi-Fi is switched off and logged only once |
| <picture><img src="https://img.shields.io/badge/Detection-3B82F6?style=flat-square" alt="Detection"></picture> | Several changes in quick succession no longer leave the watcher in the wrong state |
| <picture><img src="https://img.shields.io/badge/Detection-3B82F6?style=flat-square" alt="Detection"></picture> | Closing the app right after a change no longer leaves the network unwatched |
| <picture><img src="https://img.shields.io/badge/Detection-3B82F6?style=flat-square" alt="Detection"></picture> | A damaged settings file no longer crashes the app on every start |
| <picture><img src="https://img.shields.io/badge/Setup-F59E0B?style=flat-square" alt="Setup"></picture> | Approximate location is enough: the step no longer stays open when “precise location” is off |
| <picture><img src="https://img.shields.io/badge/Setup-F59E0B?style=flat-square" alt="Setup"></picture> | After allowing location, the page for “Allow all the time” now opens reliably |
| <picture><img src="https://img.shields.io/badge/Setup-F59E0B?style=flat-square" alt="Setup"></picture> | If location access was denied for good, “Allow” opens the app settings instead of doing nothing |
| <picture><img src="https://img.shields.io/badge/Networks-EC4899?style=flat-square" alt="Networks"></picture> | “Add …” takes the name exactly, including outer spaces and special characters |
| <picture><img src="https://img.shields.io/badge/Networks-EC4899?style=flat-square" alt="Networks"></picture> | A newly joined network and location changes show up right away, without reopening the app |
| <picture><img src="https://img.shields.io/badge/Networks-EC4899?style=flat-square" alt="Networks"></picture> | Hidden networks without a name no longer show up as “0x” on older Android versions |
| <picture><img src="https://img.shields.io/badge/Tile-14B8A6?style=flat-square" alt="Tile"></picture> | Without networks, the tile opens the app instead of silently pausing the guard |
| <picture><img src="https://img.shields.io/badge/Tile-14B8A6?style=flat-square" alt="Tile"></picture> | Pause and resume also take effect when Quick Settings is closed right away |
| <picture><img src="https://img.shields.io/badge/Minor-64748B?style=flat-square" alt="Minor"></picture> | Opening the app no longer briefly flashes “No networks yet” |

</details>

## 1.1.0

- “Allow autostart” only on devices with this setting, straight to the right page
- Reliable mode notification can be hidden
- License is now MIT

## 1.0.0

- First release: Wi-Fi off as soon as the device joins a chosen network
- Background detection without a permanent notification
- Reliable mode, tile and local log
