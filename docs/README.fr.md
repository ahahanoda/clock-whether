# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · **Français** · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Horloge de bureau rétro avec météo pour Android 1.5 (API 3) à 2.3 et plus. Aucune bibliothèque externe.

## Fonctions

- Heure, date, température et météo en grand, en vert ou ambre CRT sur fond noir
- Recherche de n'importe quelle ville, choix prédéfini ou saisie des coordonnées
- °C / °F, format 12 / 24 heures, format de date de l'appareil
- Protection contre le marquage : l'affichage bouge de quelques pixels chaque minute, l'écran reste allumé
- Touchez l'écran ou appuyez sur Menu pour les réglages
- Langue modifiable dans les réglages (14 langues)

## Installation

1. Téléchargez le dernier APK depuis [Releases](https://github.com/ahahanoda/clock-whether/releases/latest).
2. Les anciens appareils ne peuvent pas ouvrir GitHub : téléchargez sur un appareil récent puis copiez le fichier (USB, carte SD ou Bluetooth).
3. Sur l'ancien appareil, autorisez les sources inconnues puis ouvrez l'APK.
4. Si une mise à jour refuse de s'installer, désinstallez d'abord l'ancienne version.

L'horloge suit l'heure et le fuseau de l'appareil ; la ville ne change que la météo. Les données viennent d'[Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) en HTTP simple : coordonnées et recherches ne sont pas chiffrées.

## Compilation

Chaque push sur `main` compile l'APK avec GitHub Actions et le publie dans Releases.
