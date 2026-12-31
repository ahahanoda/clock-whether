# clock & weather

[English](../README.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [한국어](README.ko.md) · [Español](README.es.md) · **Português** · [Français](README.fr.md) · [Deutsch](README.de.md) · [Italiano](README.it.md) · [Русский](README.ru.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Polski](README.pl.md)

Relógio de mesa retrô com previsão do tempo para Android 1.5 (API 3) a 2.3 e posteriores. Sem bibliotecas externas.

## Recursos

- Hora, data, temperatura e tempo em letras grandes, em verde ou âmbar CRT sobre fundo preto
- Busque qualquer cidade do mundo, escolha uma pronta ou digite as coordenadas
- °C / °F, relógio de 12 / 24 horas e formato de data do aparelho
- Proteção contra burn-in: a imagem se move alguns pixels a cada minuto e a tela fica ligada
- Toque na tela ou aperte Menu para abrir as configurações
- Mude o idioma nas configurações (14 idiomas)

## Instalação

1. Baixe o APK mais recente em [Releases](https://github.com/ahahanoda/clock-whether/releases/latest).
2. Aparelhos antigos não abrem o GitHub: baixe em um novo e copie o arquivo (USB, cartão SD ou Bluetooth).
3. No aparelho antigo, permita fontes desconhecidas e abra o APK.
4. Se a atualização não instalar, desinstale a versão antiga primeiro.

O relógio usa a hora e o fuso do aparelho; a cidade só altera o tempo. Os dados vêm de [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0) por HTTP sem criptografia, portanto coordenadas e buscas não são criptografadas.

## Compilação

Cada push na `main` compila o APK com GitHub Actions e o publica em Releases.
