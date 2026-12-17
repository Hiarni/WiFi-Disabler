<div align="center">

<picture><img src="docs/flags/de.png" height="14" alt=""></picture> <b>Deutsch</b> &nbsp;·&nbsp; <picture><img src="docs/flags/gb.png" height="14" alt=""></picture> <a href="README.en.md">English</a>

<picture><img src="docs/icon.png" width="112" alt="WiFi Disabler"></picture>

# WiFi Disabler

**Schaltet WLAN automatisch aus, sobald sich dein Android-Gerät mit einem gewählten Netz verbindet.**

[Download](../../releases/latest) · [Einrichten](#einrichten) · [Funktionen](#funktionen) · [Änderungen](CHANGELOG.md)

</div>

<table>
<tr>
<td width="33%"><img src="docs/start.png" alt="Startseite"></td>
<td width="33%"><img src="docs/dunkel.png" alt="Dunkles Design"></td>
<td width="33%"><img src="docs/einrichtung.png" alt="Einrichtung"></td>
</tr>
</table>

## Einrichten

Unter [Releases](../../releases/latest) die Datei `WiFi-Disabler-vX.Y.Z.apk` laden und installieren. Android bzw.
Play Protect warnt dabei, die App sei für eine ältere Android-Version gebaut. Das ist Absicht (siehe
[Warum Android 9?](#warum-android-9)), also *Trotzdem installieren* wählen.

> **Von 1.1.x auf 1.2.0:** Die App hat einen neuen Signierschlüssel, Android nimmt sie darum nicht als Update an.
> Die alte Version einmal deinstallieren, 1.2.0 installieren und die Netzwerke neu eintragen.

1. **Netz hinzufügen:** Während der Verbindung *„…“ hinzufügen* tippen oder den Namen (SSID) eintippen.
2. **Standort › Immer zulassen:** Android verrät WLAN-Namen nur Apps mit Standortzugriff, auch im Hintergrund.
3. **Standort eingeschaltet lassen:** Ist er aus, verbirgt Android Netzwerknamen vor allen Apps.
4. **Benachrichtigungen erlauben** (ab Android 13): Android fragt danach, sobald das erste Netz in der Liste steht.
   Nur so erfährst du, wenn WLAN einmal nicht ausgeschaltet werden konnte oder der WLAN-Name nicht lesbar ist.

Fertig. Die App zeigt nur Schritte an, die noch fehlen. Laufen muss sie dafür nicht: Android weckt sie, sobald
sich das Gerät mit einem WLAN verbindet.

### Wenn das System die App beendet

- **Akku › Nicht eingeschränkt:** Die App zeigt diesen Schritt an, solange er fehlt.
- **Autostart:** Gibt es nur bei Xiaomi (auch Redmi, POCO), Huawei, Honor, Oppo, Realme, OnePlus, Vivo (auch iQOO),
  Meizu, Tecno, Infinix und itel. Die App öffnet dort direkt die passende Seite. Samsung, Pixel, Motorola und Co. haben diese Einstellung nicht und
  brauchen sie auch nicht. Bei Samsung die App aber nicht unter *Akku › Hintergrundnutzungslimits* als ruhend führen.
- **Aufräumen und *Beenden erzwingen*:** Speicher-Booster, Reinigungs-Apps und *Beenden erzwingen* in der App-Info
  stoppen die App komplett. Android löscht dabei auch die WLAN-Überwachung, und keine App darf sich danach selbst
  wieder starten. Bis zum nächsten Öffnen ist WiFi Disabler dann aus. Abhilfe: die App in der Übersicht der
  letzten Apps sperren (Schloss-Symbol bzw. *Geöffnet lassen*) oder im Reinigungs-Tool ausnehmen. *Cache leeren* ist
  unbedenklich, *Speicher löschen* entfernt dagegen auch deine Netzwerkliste.
- **Zuverlässiger Modus:** Ein stiller Hintergrunddienst, den Android nach normalem Beenden neu startet. Android
  verlangt dafür eine Benachrichtigung. *Benachrichtigung ausblenden* in der App schaltet sie ab, der Dienst läuft
  weiter.

Gerätespezifische Anleitungen gibt es auf [dontkillmyapp.com](https://dontkillmyapp.com).

> Wer nur nie wieder mit einem Netz verbunden werden will, braucht keine App: In den WLAN-Einstellungen das Netz
> entfernen oder *Automatisch verbinden* ausschalten.

## Funktionen

| | |
|---|---|
| **Netzwerkliste** | Aktuelles Netz mit einem Tipp hinzufügen oder SSID eintippen, auch Netze ohne Internet wie Auto-Hotspots |
| **Unauffällig** | Keine Dauerbenachrichtigung, keine Rückfragen nach der Einrichtung, nach Neustart und Update von selbst wieder aktiv |
| **Pausieren** | Per Schalter in der App oder per Kachel in den Schnelleinstellungen, ohne Netze öffnet die Kachel die App |
| **Hinweise** | Meldet immer, wenn WLAN nicht ausgeschaltet oder der WLAN-Name nicht gelesen werden kann, auf Wunsch still auch jede Abschaltung |
| **Zuverlässiger Modus** | Optionaler stiller Hintergrunddienst für Systeme, die Apps beenden |
| **Protokoll** | Die letzten 20 Abschaltungen, nur lokal |
| **Design** | Hell oder dunkel wie das System, ab Android 12 in den Farben des Hintergrundbilds |
| **Sprache** | Deutsch oder Englisch, wie das System |

## Warum Android 9?

Seit Android 10 dürfen nur noch Apps, die auf Android 9 (API 28) zielen, WLAN per `setWifiEnabled()` ausschalten.
Bei allen anderen passiert stillschweigend nichts, einen offiziellen Ersatz gibt es nur mit Root, Shizuku/ADB oder
Device-Owner. Die App zielt deshalb bewusst auf API 28. Das funktioniert ohne Root von Android 8 bis heute, verhindert
aber eine Veröffentlichung in Google Play. Sollte Android Apps mit diesem Ziel irgendwann nicht mehr installieren,
lässt sich ein Shizuku- oder Root-Weg ergänzen.

Grenzen: WLAN lässt sich erst *nach* dem Verbindungsaufbau ausschalten, ein paar Sekunden Datenverkehr über das Netz
sind also möglich. WLAN bleibt danach aus. Erkannt wird nur am Namen, jedes Netz mit derselben SSID löst aus.

## Datenschutz

Kein Konto, keine Werbung, kein Tracking und keine Internet-Berechtigung. Gespeichert werden nur die Netzwerkliste,
die Einstellungen und das Protokoll, ausschließlich auf dem Gerät.

Die Standortberechtigung dient nur dazu, den WLAN-Namen zu lesen, die App fragt nie eine Position ab.
Benachrichtigungen und Vordergrunddienst werden nur für den zuverlässigen Modus, Fehlermeldungen und die optionalen
Hinweise genutzt.
Ist die Gerätesicherung von Android aktiv, kann das System die Einstellungen darin aufnehmen.

## Bauen

Mit JDK 17 und Android SDK:

```sh
./gradlew testDebugUnitTest lintRelease assembleRelease
```

Die Screenshots oben entstehen ohne Emulator aus den Tests: `./gradlew recordRoborazziDebug`.

Ohne Signierschlüssel entsteht eine unsignierte APK. Signiert wird mit den Umgebungsvariablen `SIGNING_KEYSTORE` und
`SIGNING_PASSWORD`; der Workflow holt beides aus GitHub-Secrets. Jeder Push auf `main` mit neuer Version baut die
signierte APK und veröffentlicht sie als Release.

## Lizenz

Der Code steht unter der [MIT-Lizenz](LICENSE). Mitgelieferte Bibliotheken haben eigene Lizenzen, siehe
[Drittanbieter-Hinweise](THIRD_PARTY_NOTICES.md).

Wi-Fi® ist eine eingetragene Marke der Wi-Fi Alliance, Android eine Marke von Google LLC. WiFi Disabler ist ein
unabhängiges Projekt und steht mit keinem davon in Verbindung. Das Icon ist eine eigene Gestaltung und nicht das
Wi-Fi-Logo.
