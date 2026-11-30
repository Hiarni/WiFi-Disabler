<div align="center">

<picture><img src="docs/flags/de.png" height="14" alt=""></picture> <a href="CHANGELOG.md">Deutsch</a> &nbsp;·&nbsp; <picture><img src="docs/flags/gb.png" height="14" alt=""></picture> <b>English</b>

<picture><img src="docs/icon.png" width="72" alt="WiFi Disabler"></picture>

# Changelog

**Everything new in WiFi Disabler, latest version first.**

[Download](../../releases/latest) · [README](README.en.md)

</div>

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

- “Allow autostart” only on devices that have this setting, and opens the right page directly
- Reliable mode: hide its notification with one tap, the service keeps running
- License is now MIT

## 1.0.0

- First release
- Wi-Fi off as soon as the device joins a chosen network
- Add the current network with one tap or type a name
- Background detection without a permanent notification
- Optional: reliable mode and switch-off notice
- Quick Settings tile and local activity log
- German and English, light and dark theme
