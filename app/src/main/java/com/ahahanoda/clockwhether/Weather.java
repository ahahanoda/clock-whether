package com.ahahanoda.clockwhether;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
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
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + status);
            }
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"));
            StringBuilder body = new StringBuilder();
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            } finally {
                reader.close();
            }
            JSONObject current = new JSONObject(body.toString()).getJSONObject("current");
            return new Weather(current.getDouble("temperature_2m"), current.getInt("weather_code"));
        } finally {
            connection.disconnect();
        }
    }

    /** WMO 天気コードを ASCII アイコン付きのラベルに変換する。 */
    static String label(int code) {
        if (code == 0 || code == 1) {
            return "(*) SUNNY";
        } else if (code == 2 || code == 3) {
            return "(~) CLOUDY";
        } else if (code == 45 || code == 48) {
            return "=== FOG";
        } else if (code >= 51 && code <= 57) {
            return ",,, DRIZZLE";
        } else if ((code >= 61 && code <= 67) || (code >= 80 && code <= 82)) {
            return "/// RAIN";
        } else if ((code >= 71 && code <= 77) || code == 85 || code == 86) {
            return "*** SNOW";
        } else if (code >= 95 && code <= 99) {
            return "/!/ THUNDER";
        }
        return "??? WMO " + code;
    }
}
