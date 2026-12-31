package io.github.ahahanoda.clockweather;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;

import org.json.JSONException;
import org.json.JSONObject;

/** Open-Meteo から現在の天気を平文 HTTP で取得する。ブロッキングするので UI スレッドで呼ばない。 */
final class Weather {
    final double temperature;
    final int code;

    private Weather(double temperature, int code) {
        this.temperature = temperature;
        this.code = code;
    }

    static Weather fetch(double latitude, double longitude) throws IOException, JSONException {
        URL url = new URL(String.format(Locale.US,
                "http://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f"
                        + "&current=temperature_2m,weather_code",
                Double.valueOf(latitude), Double.valueOf(longitude)));
        JSONObject current = Http.getJson(url).getJSONObject("current");
        return new Weather(current.getDouble("temperature_2m"), current.getInt("weather_code"));
    }

    /** WMO 天気コードの ASCII アイコン。 */
    static String icon(int code) {
        switch (textId(code)) {
            case R.string.sunny:
                return "(*)";
            case R.string.cloudy:
                return "(~)";
            case R.string.fog:
                return "===";
            case R.string.drizzle:
                return ",,,";
            case R.string.rain:
                return "///";
            case R.string.snow:
                return "***";
            case R.string.thunder:
                return "/!/";
            default:
                return "???";
        }
    }

    /** WMO 天気コードに対応する文字列リソース。未知のコードは 0。 */
    static int textId(int code) {
        if (code == 0 || code == 1) {
            return R.string.sunny;
        } else if (code == 2 || code == 3) {
            return R.string.cloudy;
        } else if (code == 45 || code == 48) {
            return R.string.fog;
        } else if (code >= 51 && code <= 57) {
            return R.string.drizzle;
        } else if ((code >= 61 && code <= 67) || (code >= 80 && code <= 82)) {
            return R.string.rain;
        } else if ((code >= 71 && code <= 77) || code == 85 || code == 86) {
            return R.string.snow;
        } else if (code >= 95 && code <= 99) {
            return R.string.thunder;
        }
        return 0;
    }
}
