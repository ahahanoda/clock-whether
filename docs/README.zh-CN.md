# clock & weather

[English](../README.md) · [日本語](README.ja.md) · **简体中文** · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

适用于 Android 1.5 (API 3) 至 2.3 及更高版本的复古风天气桌面时钟，不使用任何外部库。

## 功能

- 黑色屏幕上以复古绿色或琥珀色大字显示时间、日期、当前气温和天气
- 搜索世界上任意城市、选择预设城市或输入经纬度
- 摄氏 / 华氏、12 / 24 小时制，日期格式跟随设备设置
- 防烧屏：画面每分钟移动几个像素，并保持屏幕常亮
- 点击屏幕或按菜单键打开设置
- 可在设置中切换语言（14 种）

## 安装

1. 从 [Releases](https://github.com/ahahanoda/clock-whether/releases/latest) 下载最新的 APK。
2. 旧设备无法打开 GitHub，请用较新的设备下载后传过去（USB、SD 卡或蓝牙）。
3. 在旧设备上允许安装“未知来源”应用，然后打开 APK。
4. 如果无法覆盖安装，请先卸载旧版本。

时钟使用设备的时间和时区，城市设置只影响天气。天气数据通过未加密的 HTTP 从 [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) 获取，因此坐标和搜索内容不会加密。

## 构建

每次推送到 `main`，GitHub Actions 都会构建 APK 并发布到 Releases。
