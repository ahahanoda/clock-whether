# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · **Türkçe** · [Polski](README.pl.md)

Android 1.5 (API 3) – 2.3 ve üzeri için hava durumlu retro masa saati. Harici kütüphane yok.

## Özellikler

- Siyah ekranda CRT yeşili veya kehribar renginde büyük saat, tarih, sıcaklık ve hava durumu
- Dünyadaki herhangi bir şehri arayın, hazır listeden seçin ya da koordinat girin
- °C / °F, 12 / 24 saat biçimi, cihazınıza uyan tarih biçimi
- Ekran yanmasına karşı koruma: görüntü her dakika birkaç piksel kayar, ekran açık kalır
- Ayarlar için ekrana dokunun veya Menü tuşuna basın
- Dil ayarlardan değiştirilebilir (14 dil)

## Kurulum

1. En son APK'yı [Releases](https://github.com/ahahanoda/clock-whether/releases/latest) sayfasından indirin.
2. Eski cihazlar GitHub'ı açamaz: yeni bir cihazda indirip kopyalayın (USB, SD kart veya Bluetooth).
3. Eski cihazda bilinmeyen kaynaklara izin verip APK'yı açın.
4. Güncelleme kurulmazsa önce eski sürümü kaldırın.

Saat, cihazın saatini ve saat dilimini kullanır; şehir yalnızca hava durumunu değiştirir. Veriler [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) adresinden şifresiz HTTP ile alınır; koordinatlar ve aramalar şifrelenmez.

## Derleme

`main` dalına her push, GitHub Actions ile APK'yı derleyip Releases'e yayımlar.
