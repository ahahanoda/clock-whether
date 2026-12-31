# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · **Italiano** · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Orologio da tavolo retrò con meteo per Android 1.5 (API 3) fino a 2.3 e successivi. Nessuna libreria esterna.

## Funzioni

- Ora, data, temperatura e meteo in grande, in verde o ambra CRT su sfondo nero
- Cerca qualsiasi città del mondo, scegline una predefinita o inserisci le coordinate
- °C / °F, formato 12 / 24 ore, formato data del dispositivo
- Protezione burn-in: l'immagine si sposta di pochi pixel ogni minuto e lo schermo resta acceso
- Tocca lo schermo o premi Menu per le impostazioni
- Lingua modificabile nelle impostazioni (14 lingue)

## Installazione

1. Scarica l'ultimo APK da [Releases](https://github.com/ahahanoda/clock-whether/releases/latest).
2. I vecchi dispositivi non aprono GitHub: scaricalo su uno recente e copialo (USB, scheda SD o Bluetooth).
3. Sul vecchio dispositivo consenti le origini sconosciute e apri l'APK.
4. Se un aggiornamento non si installa, disinstalla prima la versione precedente.

L'orologio usa ora e fuso del dispositivo; la città cambia solo il meteo. I dati arrivano da [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) via HTTP non cifrato, quindi coordinate e ricerche non sono cifrate.

## Compilazione

Ogni push su `main` compila l'APK con GitHub Actions e lo pubblica in Releases.
