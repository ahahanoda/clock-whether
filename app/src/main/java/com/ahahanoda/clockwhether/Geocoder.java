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
        Place[] places = request(query, code);
        // API は 2 文字だと完全一致になるため、"大阪" のような名前は "大阪市" でも探す
        if (places.length == 0 && query.length() == 2 && isHan(query.charAt(0))) {
            places = request(query + "\u5E02", code);
        }
        return places;
    }

    private static boolean isHan(char c) {
        return c >= '\u4E00' && c <= '\u9FFF';
    }

    private static Place[] request(String query, String language)
            throws IOException, JSONException {
        URL url = new URL("http://geocoding-api.open-meteo.com/v1/search?count=10&format=json"
                + "&language=" + URLEncoder.encode(language, "UTF-8")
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
