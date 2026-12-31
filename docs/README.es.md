# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · **Español** · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Reloj de escritorio retro con el tiempo para Android 1.5 (API 3) a 2.3 y posteriores. Sin bibliotecas externas.

## Funciones

- Hora, fecha, temperatura y tiempo en grande, en verde o ámbar CRT sobre fondo negro
- Busca cualquier ciudad del mundo, elige una predefinida o escribe las coordenadas
- °C / °F, formato de 12 / 24 horas y fecha según tu dispositivo
- Protección contra quemado: la imagen se desplaza unos píxeles cada minuto y la pantalla no se apaga
- Toca la pantalla o pulsa Menú para abrir los ajustes
- Cambia el idioma en los ajustes (14 idiomas)

## Instalación

1. Descarga el APK más reciente desde [Releases](https://github.com/ahahanoda/clock-whether/releases/latest).
2. Los dispositivos antiguos no pueden abrir GitHub: descárgalo en uno moderno y cópialo (USB, tarjeta SD o Bluetooth).
3. En el dispositivo antiguo, permite orígenes desconocidos y abre el APK.
4. Si una actualización no se instala, desinstala antes la versión anterior.

El reloj usa la hora y zona horaria del dispositivo; la ciudad solo cambia el tiempo. Los datos vienen de [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) por HTTP sin cifrar, así que tus coordenadas y búsquedas no van cifradas.

## Compilación

Cada push a `main` compila el APK con GitHub Actions y lo publica en Releases.
