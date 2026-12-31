# clock & weather

[English](../README.md) · **日本語** · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Android 1.5 (API 3) 〜 2.3 以降で動く、レトロ風の天気つきデスクトップ時計です。外部ライブラリは使っていません。

## 機能

- 黒い画面に CRT 風のグリーンまたはアンバーで、時刻・日付・現在の気温と天気を大きく表示
- 世界中の都市を検索、プリセットから選択、または緯度経度を入力
- 摂氏 / 華氏、12 / 24時間表示、日付形式は端末の設定に従う
- 焼き付き防止: 1分ごとに表示が数ピクセル移動し、画面は消えない
- 画面タップまたはメニューボタンで設定
- 表示言語を設定から変更可能 (14言語)

## インストール

1. [Releases](https://github.com/ahahanoda/clock-whether/releases/latest) から最新の APK をダウンロードします。
2. 古い端末では GitHub を開けないので、新しい端末で保存して転送してください (USB、SDカード、Bluetooth)。
3. 古い端末で「提供元不明のアプリ」を許可してから APK を開きます。
4. 更新できないときは、古い版をアンインストールしてから入れてください。

時刻は端末の時計とタイムゾーンに従い、都市の設定は天気にだけ反映されます。天気データは [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) から平文 HTTP で取得するため、座標と検索語は暗号化されません。

## ビルド

`main` に push するたびに GitHub Actions が APK をビルドし、Releases に公開します。
