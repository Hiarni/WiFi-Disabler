<div align="center">

<picture><img src="docs/flags/de.png" height="14" alt=""></picture> <b>Deutsch</b> &nbsp;·&nbsp; <picture><img src="docs/flags/gb.png" height="14" alt=""></picture> <a href="CHANGELOG.en.md">English</a>

<picture><img src="docs/icon.png" width="72" alt="WiFi Disabler"></picture>

# Änderungen

**Alle Neuerungen im WiFi Disabler, die neueste Version zuerst.**

[Download](../../releases/latest) · [README](README.md)

</div>

## 1.2.0

- **Neuer Signierschlüssel:** Der bisherige war öffentlich, damit hätte jeder ein falsches Update unterschieben können. Vor dem Update die alte Version einmal deinstallieren und die Netzwerke neu eintragen
- Ist der WLAN-Name nicht lesbar (etwa ohne Standortzugriff), meldet die App das, statt still nichts zu tun

<details>
<summary><picture><img align="absmiddle" src="https://cdn.jsdelivr.net/gh/Hiarni/WiFi-Disabler@main/docs/badges/fix-de-1.svg" alt="1 Fehlerbehebung – Liste anzeigen"></picture></summary>

<br>

| Bereich | Was jetzt besser ist |
|:--|:--|
| <picture><img src="https://img.shields.io/badge/Bedienung-8B5CF6?style=flat-square" alt="Bedienung"></picture> | Schnelles Ein- und Ausschalten des zuverlässigen Modus lässt die App nicht mehr abstürzen |

</details>

## 1.1.2

<details>
<summary><picture><img align="absmiddle" src="https://cdn.jsdelivr.net/gh/Hiarni/WiFi-Disabler@main/docs/badges/fix-de-10.svg" alt="10 Fehlerbehebungen – Liste anzeigen"></picture></summary>

<br>

| Bereich | Was jetzt besser ist |
|:--|:--|
| <picture><img src="https://img.shields.io/badge/Erkennung-3B82F6?style=flat-square" alt="Erkennung"></picture> | Ein einmal gelesener Netzwerkname geht durch einen späteren Fehlversuch nicht mehr verloren, WLAN wird trotzdem ausgeschaltet |
| <picture><img src="https://img.shields.io/badge/Einrichtung-F59E0B?style=flat-square" alt="Einrichtung"></picture> | Ab Android 13 fragt die App rechtzeitig nach Benachrichtigungen, damit Meldungen über fehlgeschlagenes Abschalten ankommen |
| <picture><img src="https://img.shields.io/badge/Netzwerke-EC4899?style=flat-square" alt="Netzwerke"></picture> | Zu lange Namen mit Umlauten oder Emojis werden beim Eintippen erkannt, statt still nie zu passen |
| <picture><img src="https://img.shields.io/badge/Netzwerke-EC4899?style=flat-square" alt="Netzwerke"></picture> | Das erste Netz in der Liste startet die Überwachung, eine alte Pause bleibt nicht hängen |
| <picture><img src="https://img.shields.io/badge/Bedienung-8B5CF6?style=flat-square" alt="Bedienung"></picture> | Ohne Netze lässt sich die Überwachung auf der Startseite nicht mehr versehentlich pausieren |
| <picture><img src="https://img.shields.io/badge/Bedienung-8B5CF6?style=flat-square" alt="Bedienung"></picture> | Die Tastatur verdeckt das Feld für den Netzwerknamen nicht mehr |
| <picture><img src="https://img.shields.io/badge/Bedienung-8B5CF6?style=flat-square" alt="Bedienung"></picture> | Im Querformat liegt nichts mehr unter der Kamera-Aussparung |
| <picture><img src="https://img.shields.io/badge/Kachel-14B8A6?style=flat-square" alt="Kachel"></picture> | Auf dem Sperrbildschirm öffnet die Kachel ohne Netze die App nach dem Entsperren, statt unsichtbar dahinter |
| <picture><img src="https://img.shields.io/badge/Kachel-14B8A6?style=flat-square" alt="Kachel"></picture> | Ein Tipp direkt nach dem Öffnen der Schnelleinstellungen pausiert ohne Netze nicht mehr |
| <picture><img src="https://img.shields.io/badge/Kleinigkeiten-64748B?style=flat-square" alt="Kleinigkeiten"></picture> | Das Protokoll zeigt alle 20 gespeicherten Abschaltungen statt nur der letzten 8 |

</details>

## 1.1.1

<details>
<summary><picture><img align="absmiddle" src="https://cdn.jsdelivr.net/gh/Hiarni/WiFi-Disabler@main/docs/badges/fix-de-13.svg" alt="13 Fehlerbehebungen – Liste anzeigen"></picture></summary>

<br>

| Bereich | Was jetzt besser ist |
|:--|:--|
| <picture><img src="https://img.shields.io/badge/Erkennung-3B82F6?style=flat-square" alt="Erkennung"></picture> | Meldet Android ein Netz zweimal kurz hintereinander, wird WLAN nur einmal ausgeschaltet und nur einmal protokolliert |
| <picture><img src="https://img.shields.io/badge/Erkennung-3B82F6?style=flat-square" alt="Erkennung"></picture> | Mehrere Änderungen kurz hintereinander bringen die Überwachung nicht mehr durcheinander |
| <picture><img src="https://img.shields.io/badge/Erkennung-3B82F6?style=flat-square" alt="Erkennung"></picture> | Wer die App direkt nach einer Änderung schließt, verliert die Überwachung nicht mehr |
| <picture><img src="https://img.shields.io/badge/Erkennung-3B82F6?style=flat-square" alt="Erkennung"></picture> | Eine beschädigte Einstellungsdatei lässt die App nicht mehr bei jedem Start abstürzen |
| <picture><img src="https://img.shields.io/badge/Einrichtung-F59E0B?style=flat-square" alt="Einrichtung"></picture> | Ungefährer Standort reicht: Der Schritt bleibt nicht mehr offen, wenn „Genauer Standort“ aus ist |
| <picture><img src="https://img.shields.io/badge/Einrichtung-F59E0B?style=flat-square" alt="Einrichtung"></picture> | Nach dem Erlauben öffnet sich zuverlässig die Seite für „Immer zulassen“ |
| <picture><img src="https://img.shields.io/badge/Einrichtung-F59E0B?style=flat-square" alt="Einrichtung"></picture> | Wurde der Standortzugriff dauerhaft abgelehnt, öffnet „Erlauben“ die App-Einstellungen, statt nichts zu tun |
| <picture><img src="https://img.shields.io/badge/Netzwerke-EC4899?style=flat-square" alt="Netzwerke"></picture> | „… hinzufügen“ übernimmt den Namen genau, auch mit Leerzeichen am Rand oder Sonderzeichen |
| <picture><img src="https://img.shields.io/badge/Netzwerke-EC4899?style=flat-square" alt="Netzwerke"></picture> | Ein neu verbundenes Netz und Änderungen am Standort erscheinen sofort, ohne die App neu zu öffnen |
| <picture><img src="https://img.shields.io/badge/Netzwerke-EC4899?style=flat-square" alt="Netzwerke"></picture> | Versteckte Netze ohne Namen erscheinen auf älteren Android-Versionen nicht mehr als „0x“ |
| <picture><img src="https://img.shields.io/badge/Kachel-14B8A6?style=flat-square" alt="Kachel"></picture> | Ohne Netze öffnet die Kachel die App, statt die Überwachung unbemerkt zu pausieren |
| <picture><img src="https://img.shields.io/badge/Kachel-14B8A6?style=flat-square" alt="Kachel"></picture> | Pausieren und Fortsetzen wirkt auch, wenn die Schnelleinstellungen sofort geschlossen werden |
| <picture><img src="https://img.shields.io/badge/Kleinigkeiten-64748B?style=flat-square" alt="Kleinigkeiten"></picture> | Beim Öffnen blitzt nicht mehr kurz „Noch keine Netzwerke“ auf |

</details>

## 1.1.0

- „Autostart erlauben“ nur noch auf Geräten, die diese Einstellung haben, und öffnet direkt die passende Seite
- Zuverlässiger Modus: Benachrichtigung mit einem Tipp ausblenden, der Dienst läuft weiter
- Lizenz jetzt MIT

## 1.0.0

- Erste Veröffentlichung
- WLAN aus, sobald sich das Gerät mit einem gewählten Netz verbindet
- Aktuelles Netz mit einem Tipp hinzufügen oder Namen eintippen
- Erkennung im Hintergrund ohne Dauerbenachrichtigung
- Optional: zuverlässiger Modus und Hinweis beim Abschalten
- Schnelleinstellungs-Kachel und lokales Protokoll
- Deutsch und Englisch, helles und dunkles Design
