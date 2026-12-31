# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · **한국어** · [Español](README.es.md) · [Português](README.pt.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Android 1.5 (API 3) ~ 2.3 이상에서 동작하는 레트로 날씨 탁상시계입니다. 외부 라이브러리를 쓰지 않습니다.

## 기능

- 검은 화면에 CRT 풍 초록 또는 호박색으로 시각, 날짜, 현재 기온과 날씨를 크게 표시
- 전 세계 도시 검색, 프리셋 선택 또는 좌표 직접 입력
- 섭씨 / 화씨, 12 / 24시간 표시, 날짜 형식은 기기 설정을 따름
- 번인 방지: 1분마다 화면 위치가 몇 픽셀 이동하며 화면이 꺼지지 않음
- 화면 터치 또는 메뉴 버튼으로 설정 열기
- 설정에서 언어 변경 가능 (14개 언어)

## 설치

1. [Releases](https://github.com/ahahanoda/clock-whether/releases/latest)에서 최신 APK를 받습니다.
2. 구형 기기에서는 GitHub가 열리지 않으므로 다른 기기에서 받아 옮기세요 (USB, SD 카드, 블루투스).
3. 구형 기기에서 '알 수 없는 소스' 설치를 허용한 뒤 APK를 엽니다.
4. 업데이트가 설치되지 않으면 이전 버전을 먼저 삭제하세요.

시계는 기기의 시간과 시간대를 사용하며, 도시 설정은 날씨에만 적용됩니다. 날씨 데이터는 [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0)에서 암호화되지 않은 HTTP로 받으므로 좌표와 검색어가 암호화되지 않습니다.

## 빌드

`main`에 push할 때마다 GitHub Actions가 APK를 빌드해 Releases에 게시합니다.
