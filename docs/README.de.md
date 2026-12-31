# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · **Deutsch** · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Retro-Tischuhr mit Wetter für Android 1.5 (API 3) bis 2.3 und neuer. Ohne externe Bibliotheken.

## Funktionen

- Uhrzeit, Datum, Temperatur und Wetter groß in CRT-Grün oder Bernstein auf Schwarz
- Jede Stadt der Welt suchen, Vorauswahl nutzen oder Koordinaten eingeben
- °C / °F, 12- / 24-Stunden-Format, Datumsformat wie auf dem Gerät
- Einbrennschutz: Die Anzeige wandert jede Minute um einige Pixel, der Bildschirm bleibt an
- Bildschirm antippen oder Menü drücken für die Einstellungen
- Sprache in den Einstellungen wählbar (14 Sprachen)

## Installation

1. Die neueste APK unter [Releases](https://github.com/ahahanoda/clock-whether/releases/latest) herunterladen.
2. Alte Geräte können GitHub nicht öffnen: auf einem neueren laden und übertragen (USB, SD-Karte oder Bluetooth).
3. Auf dem alten Gerät unbekannte Quellen erlauben und die APK öffnen.
4. Falls ein Update nicht installiert wird, zuerst die alte Version deinstallieren.

Die Uhr nutzt Zeit und Zeitzone des Geräts; die Stadt ändert nur das Wetter. Wetterdaten kommen von [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) per unverschlüsseltem HTTP, Koordinaten und Suchbegriffe sind also nicht verschlüsselt.

## Build

Jeder Push auf `main` baut die APK mit GitHub Actions und veröffentlicht sie unter Releases.
