# clock & weather

**English** · [日本語](docs/README.ja.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [한국어](docs/README.ko.md) · [Español](docs/README.es.md) · [Português](docs/README.pt.md) · [Français](docs/README.fr.md) · [Deutsch](docs/README.de.md) · [Italiano](docs/README.it.md) · [Русский](docs/README.ru.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Polski](docs/README.pl.md)

A retro desktop clock with weather for Android 1.5 (API 3) to 2.3, and newer. No external libraries.

## Features

- Large clock, date, current temperature and weather in CRT green or amber on a black screen
- Search any city in the world, pick a preset, or enter coordinates
- °C / °F, 12 / 24-hour clock, date format that follows your device
- Burn-in protection: the display moves a few pixels every minute, and the screen stays on
- Tap the screen or press Menu to open settings
- Change the language in settings (14 languages)

## Install

1. Download the latest APK from [Releases](https://github.com/ahahanoda/clock-whether/releases/latest).
2. Old devices cannot open GitHub, so download on a newer device and copy the file over (USB, SD card or Bluetooth).
3. On the old device, allow installation from unknown sources, then open the APK.
4. If an update refuses to install, uninstall the old version first.

The clock uses the device's time and time zone; the city only changes the weather. Weather data comes from [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) over plain HTTP, so your coordinates and searches are not encrypted.

## Build

Every push to `main` builds the APK with GitHub Actions and publishes it to Releases.
