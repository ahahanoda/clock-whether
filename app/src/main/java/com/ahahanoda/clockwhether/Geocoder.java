package com.ahahanoda.clockwhether;

import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Open-Meteo の Geocoding API で都市名から座標を調べる。 */
final class Geocoder {
    static final class Place {
        final String name;
        /** 一覧表示用: 都市名, 地域, 国 */
        final String label;
        final String latitude;
        final String longitude;

        private Place(JSONObject json) throws JSONException {
            name = json.getString("name");
            StringBuilder text = new StringBuilder(name);
            append(text, json.optString("admin1"));
            append(text, json.optString("country"));
            label = text.toString();
            latitude = coordinate(json.getDouble("latitude"));
            longitude = coordinate(json.getDouble("longitude"));
        }

        private static void append(StringBuilder text, String part) {
            if (part.length() > 0) {
                text.append(", ").append(part);
            }
        }

        private static String coordinate(double value) {
            return String.format(Locale.US, "%.4f", Double.valueOf(value));
        }
    }

    private Geocoder() {
    }

    static Place[] search(String query, String language) throws IOException, JSONException {
        // Java はインドネシア語を旧コード "in" で返す
        String code = "in".equals(language) ? "id" : language;
        URL url = new URL("http://geocoding-api.open-meteo.com/v1/search?count=10&format=json"
                + "&language=" + URLEncoder.encode(code, "UTF-8")
                + "&name=" + URLEncoder.encode(query, "UTF-8"));
        JSONArray results = Http.getJson(url).optJSONArray("results");
        if (results == null) {
            return new Place[0];
        }
        Place[] places = new Place[results.length()];
        for (int i = 0; i < places.length; i++) {
            places[i] = new Place(results.getJSONObject(i));
        }
        return places;
    }
}
