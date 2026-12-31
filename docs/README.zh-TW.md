# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · **繁體中文** · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

適用於 Android 1.5 (API 3) 至 2.3 及更新版本的復古風天氣桌面時鐘，未使用任何外部函式庫。

## 功能

- 黑色畫面上以復古綠色或琥珀色大字顯示時間、日期、目前氣溫與天氣
- 搜尋世界任何城市、選擇預設城市或輸入經緯度
- 攝氏 / 華氏、12 / 24 小時制，日期格式依裝置設定
- 防烙印：畫面每分鐘移動幾個像素，並保持螢幕開啟
- 輕觸畫面或按選單鍵開啟設定
- 可在設定中切換語言（14 種）

## 安裝

1. 從 [Releases](https://github.com/ahahanoda/clock-whether/releases/latest) 下載最新的 APK。
2. 舊裝置無法開啟 GitHub，請用較新的裝置下載後傳過去（USB、SD 卡或藍牙）。
3. 在舊裝置上允許安裝「未知的來源」，再開啟 APK。
4. 若無法直接更新，請先解除安裝舊版本。

時鐘使用裝置的時間與時區，城市設定只影響天氣。天氣資料以未加密的 HTTP 從 [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) 取得，因此座標與搜尋內容不會加密。

## 建置

每次推送到 `main`，GitHub Actions 會建置 APK 並發布到 Releases。
