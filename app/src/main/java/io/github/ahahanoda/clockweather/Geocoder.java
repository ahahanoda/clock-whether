package io.github.ahahanoda.clockweather;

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
        // API は 2 文字だと完全一致になるので、"大阪市" "부산광역시" のように行政区分を補って再検索する
        if (places.length == 0 && query.length() == 2) {
            String[] suffixes = suffixes(query.charAt(0));
            for (int i = 0; i < suffixes.length && places.length == 0; i++) {
                places = request(query + suffixes[i], code);
            }
        }
        return places;
    }

    private static String[] suffixes(char first) {
        if (first >= '\u4E00' && first <= '\u9FFF') {
            // 漢字: 市, 都
            return new String[] {"\u5E02", "\u90FD"};
        }
        if (first >= '\uAC00' && first <= '\uD7A3') {
            // ハングル: 특별시, 광역시, 시
            return new String[] {"\uD2B9\uBCC4\uC2DC", "\uAD11\uC5ED\uC2DC", "\uC2DC"};
        }
        return new String[0];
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
