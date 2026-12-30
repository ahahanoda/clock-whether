# clock and whether

Android 1.5 (API 3) 〜 2.3 (API 10) 向けのレトロ風時計・天気アプリ。外部ライブラリは使っていません。

## 機能

- 時刻・日付・現在の気温と天気を表示 (横画面固定、スリープ防止)
- 1分ごとに表示位置をずらす焼き付き防止
- 画面タップまたはメニューボタンで設定: 都市プリセット / 緯度経度の手入力、Green / Amber、12/24時間表示
- 天気は30分ごとに更新 (失敗時は1分後に再試行)

時刻は端末の時計とタイムゾーンに従います。地点の設定は天気にだけ反映されます。

## ビルド

`main` に push すると GitHub Actions がビルドします。実行結果の Artifacts から `app-debug` をダウンロードしてください。

手元でビルドする場合は JDK 11、`platforms;android-10`、`build-tools;30.0.3` を用意して `./gradlew assembleDebug`。

デバッグ鍵は Actions の実行ごとに作り直されるため、新しいビルドを入れる前に古いアプリのアンインストールが必要です (設定は消えます)。

## 天気データ

[Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0)。`http://api.open-meteo.com/v1/forecast` に平文 HTTP で接続します。
