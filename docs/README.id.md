# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · **Bahasa Indonesia** · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Jam meja retro dengan cuaca untuk Android 1.5 (API 3) hingga 2.3 dan yang lebih baru. Tanpa pustaka eksternal.

## Fitur

- Jam, tanggal, suhu, dan cuaca berukuran besar dengan warna hijau atau amber CRT di layar hitam
- Cari kota mana pun di dunia, pilih dari daftar, atau masukkan koordinat
- °C / °F, format 12 / 24 jam, format tanggal mengikuti perangkat
- Pencegah burn-in: tampilan bergeser beberapa piksel tiap menit dan layar tetap menyala
- Ketuk layar atau tekan Menu untuk membuka setelan
- Bahasa bisa diganti di setelan (14 bahasa)

## Pemasangan

1. Unduh APK terbaru dari [Releases](https://github.com/ahahanoda/clock-whether/releases/latest).
2. Perangkat lama tidak bisa membuka GitHub: unduh di perangkat baru lalu salin (USB, kartu SD, atau Bluetooth).
3. Di perangkat lama, izinkan sumber tidak dikenal lalu buka APK.
4. Jika pembaruan gagal dipasang, copot versi lama terlebih dahulu.

Jam memakai waktu dan zona waktu perangkat; kota hanya mengubah cuaca. Data cuaca berasal dari [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) melalui HTTP biasa, jadi koordinat dan pencarian tidak dienkripsi.

## Build

Setiap push ke `main` membangun APK dengan GitHub Actions dan menerbitkannya di Releases.
