<div align="center">

<picture><img src="docs/flags/de.png" height="14" alt=""></picture> <b>Deutsch</b> &nbsp;·&nbsp; <picture><img src="docs/flags/gb.png" height="14" alt=""></picture> <a href="README.en.md">English</a>

<picture><img src="docs/icon.png" width="112" alt="WiFi Disabler"></picture>

# WiFi Disabler

**Schaltet WLAN automatisch aus, sobald sich dein Android-Gerät mit einem gewählten Netz verbindet.**

![Version](https://img.shields.io/github/v/release/Hiarni/WiFi-Disabler?label=Version&color=5b6cff)
![Android](https://img.shields.io/badge/Android-8%2B-3ddc84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-7f52ff?logo=kotlin&logoColor=white)
![Lizenz](https://img.shields.io/badge/Lizenz-MIT-f5a623)

[**APK herunterladen**](../../releases/latest) · [**Alle Versionen**](../../releases) · [**Änderungen**](CHANGELOG.md)

<sub>Android 8 und neuer · ohne Root · Deutsch und Englisch</sub>

</div>

<table>
<tr>
<td width="25%"><img src="docs/start.png" alt="Startseite"></td>
<td width="25%"><img src="docs/dunkel.png" alt="Zuverlässiger Modus und Protokoll im dunklen Design"></td>
<td width="25%"><img src="docs/einrichtung.png" alt="Einrichtung"></td>
<td width="25%"><img src="docs/zuverlaessigkeit.png" alt="Schritte für Akku und Autostart"></td>
</tr>
</table>

## Schnellstart

1. [APK laden](../../releases/latest) und installieren. Warnt Play Protect vor einer älteren Android-Version: *Trotzdem installieren* (siehe [Was geht, was nicht](#was-geht-was-nicht)).
2. **Netz hinzufügen:** während der Verbindung *„…“ hinzufügen* tippen oder den Namen (SSID) eintippen. Ist das Gerät gerade damit verbunden, geht WLAN gleich aus, sobald der Standort freigegeben ist.
3. **Standort › Immer zulassen** und Standort eingeschaltet lassen, sonst verrät Android keine WLAN-Namen.
4. **Benachrichtigungen erlauben**, wenn Android danach fragt (ab Android 13), sonst bleiben Fehlermeldungen unsichtbar.

Die App zeigt die Standort-Schritte, bis beide erledigt sind. Sie muss nicht laufen: Android weckt sie, wenn sich das Gerät mit einem WLAN verbindet.

> **Update von 1.1.x:** neuer Signierschlüssel. Die alte Version einmal deinstallieren und die Netzwerke neu eintragen.

## Funktionen

| Bereich | Was es tut |
|---|---|
| **Netzwerkliste** | Aktuelles Netz mit einem Tipp hinzufügen oder SSID eintippen, auch Auto-Hotspots ohne Internet; der Papierkorb entfernt es wieder |
| **Pausieren** | Per Schalter in der App oder per Kachel in den Schnelleinstellungen; ab Android 10 zeigt sie auch die Zahl der Netze oder „Pausiert“ |
| **Hinweise** | Meldet immer, wenn WLAN nicht ausgeschaltet oder der Name nicht gelesen werden kann; auf Wunsch jede Abschaltung, immer ohne Ton |
| **Zuverlässiger Modus** | Optionaler stiller Hintergrunddienst: reagiert immer sofort und hilft auf Systemen, die Apps beenden. *Benachrichtigung ausblenden* darunter führt zur passenden Einstellung |
| **Protokoll** | Die letzten 20 Abschaltungen mit Uhrzeit, auch fehlgeschlagene; *Leeren* löscht sie |
| **Design** | Hell oder dunkel wie das System, ab Android 12 in den Farben des Hintergrundbilds |
| **Sprache** | Deutsch oder Englisch wie das System, bei jeder anderen Sprache Englisch; ab Android 13 auch nur für diese App in den Android-Einstellungen wählbar |

## Was geht, was nicht

- **Ziel Android 9:** Seit Android 10 dürfen nur Apps mit Ziel API 28 WLAN per `setWifiEnabled()` ausschalten, sonst bräuchte es Root oder Shizuku. Das klappt ab Android 8 ohne Root, schließt aber Google Play aus.
- **Erst nach dem Verbinden:** WLAN geht aus, sobald die Verbindung steht. Ein paar Sekunden Datenverkehr sind möglich. Ab Android 9 kann das System WLAN später in der Nähe gespeicherter Netze selbst wieder einschalten; das lässt sich in den WLAN-Einstellungen abstellen.
- **Direkter Wechsel von einem WLAN ins nächste:** Android meldet Verbindungen nur, wenn die App sich nach dem letzten WLAN neu anmelden konnte. Das geht ab Android 9 meist sofort, sobald mobile Daten übernehmen, sonst etwa jede Minute, aber nur bei eingeschaltetem Bildschirm. Ohne mobile Daten oder mit Akku-Einschränkungen kann das Abschalten daher deutlich später kommen. Im zuverlässigen Modus geht es immer sofort.
- **Nur am Namen:** Jedes Netz mit derselben SSID löst aus.
- **Akku und Autostart:** Die App zeigt diese Schritte an, bis du sie ausblendest: Akku nur, solange er eingeschränkt ist, Autostart nur auf Geräten mit eigener Sperre, etwa Xiaomi, Huawei, Oppo oder Vivo. Beendet das System die App trotzdem, hilft der zuverlässige Modus; mehr auf [dontkillmyapp.com](https://dontkillmyapp.com).
- **Beenden erzwingen** und Aufräum-Apps stoppen die App bis zum nächsten Öffnen. Abhilfe: die App in der Übersicht der letzten Apps sperren oder im Reinigungs-Tool ausnehmen. *Speicher löschen* entfernt auch die Netzwerkliste.
- **Nie wieder verbinden** geht auch ohne App: das Netz in den WLAN-Einstellungen entfernen.

## Darauf ist Verlass

- Schaltet WLAN nur aus, nie ein, und nur bei Netzen aus deiner Liste.
- Reagiert auf jede Verbindung mit einem Netz aus der Liste, nicht nur auf die erste, auch mit dem Handy in der Tasche. Wann es später kommen kann, steht unter [Was geht, was nicht](#was-geht-was-nicht).
- Nach Neustart und Update von selbst wieder aktiv. Eine Dauerbenachrichtigung gibt es nur im zuverlässigen Modus, und sie lässt sich ausblenden.
- Der Standort dient nur zum Lesen des WLAN-Namens; eine Position wird nie abgefragt.
- Kein Konto, keine Werbung, kein Tracking. Keine Internet-Berechtigung: Die App spricht mit keinem Server, alles bleibt auf dem Gerät (und in der Android-Gerätesicherung, falls aktiv).

## Lizenz

[MIT](LICENSE), ohne Gewähr. Mitgelieferte Bibliotheken stehen unter eigenen Lizenzen, siehe [Drittanbieter-Hinweise](THIRD_PARTY_NOTICES.md). Nur auf eigenen Geräten oder mit Erlaubnis verwenden.

Wi-Fi® ist eine Marke der Wi-Fi Alliance, Android eine Marke von Google LLC. WiFi Disabler steht mit keiner davon in Verbindung.

## Bauen

Mit JDK 17 und Android SDK:

```sh
./gradlew testDebugUnitTest lintRelease assembleRelease
```

Screenshots ohne Emulator: `./gradlew recordRoborazziDebug`. Signiert wird mit `SIGNING_KEYSTORE` und `SIGNING_PASSWORD`, sonst entsteht eine unsignierte APK. Ein Push auf `main` mit neuer Version veröffentlicht ein Release.
