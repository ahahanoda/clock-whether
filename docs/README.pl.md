# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · **Polski**

Retro zegar biurkowy z pogodą dla Androida 1.5 (API 3) – 2.3 i nowszych. Bez zewnętrznych bibliotek.

## Funkcje

- Duży zegar, data, temperatura i pogoda w zielonym lub bursztynowym kolorze CRT na czarnym tle
- Wyszukiwanie dowolnego miasta, lista gotowych lub własne współrzędne
- °C / °F, format 12 / 24-godzinny, format daty jak w urządzeniu
- Ochrona przed wypaleniem: obraz co minutę przesuwa się o kilka pikseli, ekran nie gaśnie
- Dotknij ekranu lub naciśnij Menu, aby otworzyć ustawienia
- Język można zmienić w ustawieniach (14 języków)

## Instalacja

1. Pobierz najnowszy APK z [Releases](https://github.com/ahahanoda/clock-whether/releases/latest).
2. Stare urządzenia nie otworzą GitHuba: pobierz na nowszym i skopiuj plik (USB, karta SD lub Bluetooth).
3. Na starym urządzeniu zezwól na nieznane źródła i otwórz APK.
4. Jeśli aktualizacja się nie instaluje, najpierw odinstaluj starą wersję.

Zegar korzysta z czasu i strefy urządzenia; miasto zmienia tylko pogodę. Dane pochodzą z [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) przez nieszyfrowany HTTP, więc współrzędne i wyszukiwania nie są szyfrowane.

## Budowanie

Każdy push do `main` buduje APK w GitHub Actions i publikuje go w Releases.
