package io.github.ahahanoda.clockweather;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.text.format.DateFormat;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int GREEN = 0xFF00FF41;
    private static final int AMBER = 0xFFFFB000;

    private static final long SHIFT_INTERVAL = 60 * 1000L;
    private static final long REFRESH_INTERVAL = 30 * 60 * 1000L;
    private static final long RETRY_INTERVAL = 60 * 1000L;

    /** res の string-array "cities" と同じ順番 */
    private static final String[][] CITY_COORDS = {
            {"35.6895", "139.6917"}, {"37.5665", "126.9780"}, {"39.9042", "116.4074"},
            {"1.3521", "103.8198"}, {"28.6139", "77.2090"}, {"55.7558", "37.6173"},
            {"41.0082", "28.9784"}, {"30.0444", "31.2357"}, {"51.5074", "-0.1278"},
            {"48.8566", "2.3522"}, {"52.5200", "13.4050"}, {"40.4168", "-3.7038"},
            {"40.7128", "-74.0060"}, {"34.0522", "-118.2437"}, {"19.4326", "-99.1332"},
            {"-23.5505", "-46.6333"}, {"-33.8688", "151.2093"}};
    private static final int CUSTOM = CITY_COORDS.length;
    /** 華氏を標準で使う国・地域 */
    private static final String FAHRENHEIT_COUNTRIES = " US LR BS KY PW FM MH ";

    /** 設定で選べる言語。空文字は端末の設定に従う。LANGUAGE_NAMES と同じ順番 */
    private static final String[] LANGUAGES = {
            "", "en", "ja", "zh_CN", "zh_TW", "ko", "es", "pt",
            "fr", "de", "it", "ru", "in", "tr", "pl"};
    /** それぞれの言語自身での名前。先頭は翻訳した "system_default" に置き換える */
    private static final String[] LANGUAGE_NAMES = {
            "", "English", "日本語", "简体中文", "繁體中文", "한국어", "Español", "Português",
            "Français", "Deutsch", "Italiano", "Русский", "Bahasa Indonesia", "Türkçe", "Polski"};

    /** 端末側のロケールと、このアプリが最後に適用したロケール */
    private static Locale systemLocale;
    private static Locale appliedLocale;

    private final Handler handler = new Handler();
    private final Random random = new Random();

    private View root;
    private TextView ampmView;
    private TextView clockView;
    private TextView dateView;
    private TextView weatherView;
    private TextView statusView;
    private AlertDialog dialog;
    private SharedPreferences prefs;

    private String latitude;
    private String longitude;
    private boolean amber;
    private boolean hour24;
    private boolean fahrenheit;
    /** 検索で選んだ都市の名前。プリセットや手入力では空 */
    private String placeName;
    private String language;
    /** 最後に取得した天気。null は未取得 */
    private Weather current;
    private java.text.DateFormat dateFormat;
    private AlertDialog results;
    private int screenWidth;
    private int screenHeight;

    private int shiftRange;
    private int shiftX;
    private int shiftY;
    private boolean resumed;
    /** 古いリクエストの結果を捨てるための通し番号 */
    private int requestId;
    /** 最後に取得に成功した時刻。0 は未取得 */
    private long fetchedAt;

    private final Runnable clockTask = new Runnable() {
        public void run() {
            updateClock();
            // 次の秒の切り替わりに合わせる
            handler.postDelayed(this, 1000 - System.currentTimeMillis() % 1000);
        }
    };

    private final Runnable shiftTask = new Runnable() {
        public void run() {
            shiftPixels();
            handler.postDelayed(this, SHIFT_INTERVAL);
        }
    };

    private final Runnable refreshTask = new Runnable() {
        public void run() {
            refreshWeather();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android 2.2 より前の HttpURLConnection は keep-alive に不具合がある
        System.setProperty("http.keepAlive", "false");
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        language = prefs.getString("language", "");
        // 画面を組み立てる前に言語を切り替える
        applyLanguage();
        setContentView(R.layout.main);

        root = findViewById(R.id.root);
        ampmView = (TextView) findViewById(R.id.ampm);
        clockView = (TextView) findViewById(R.id.clock);
        dateView = (TextView) findViewById(R.id.date);
        weatherView = (TextView) findViewById(R.id.weather);
        statusView = (TextView) findViewById(R.id.status);

        latitude = prefs.getString("latitude", CITY_COORDS[0][0]);
        longitude = prefs.getString("longitude", CITY_COORDS[0][1]);
        amber = prefs.getBoolean("amber", false);
        hour24 = prefs.getBoolean("hour24", DateFormat.is24HourFormat(this));
        fahrenheit = prefs.getBoolean("fahrenheit",
                FAHRENHEIT_COUNTRIES.indexOf(" " + Locale.getDefault().getCountry() + " ") >= 0
                        && Locale.getDefault().getCountry().length() == 2);
        placeName = prefs.getString("place", "");
        dateFormat = DateFormat.getDateFormat(this);

        applyTextSizes();
        applyColor();
        clearWeather();

        root.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showSettings();
            }
        });
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // キーボードの開閉などで端末の言語に戻るので適用し直す
        applyLanguage();
    }

    private void applyLanguage() {
        Locale current = Locale.getDefault();
        if (appliedLocale == null || !current.equals(appliedLocale)) {
            systemLocale = current;
        }
        Locale target = systemLocale;
        if (language.length() > 0) {
            int split = language.indexOf('_');
            target = split < 0 ? new Locale(language)
                    : new Locale(language.substring(0, split), language.substring(split + 1));
        }
        Locale.setDefault(target);
        Resources resources = getResources();
        Configuration config = new Configuration(resources.getConfiguration());
        config.locale = target;
        resources.updateConfiguration(config, resources.getDisplayMetrics());
        appliedLocale = target;
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        // 端末の日付形式の設定が変わっていれば反映する
        dateFormat = DateFormat.getDateFormat(this);
        handler.post(clockTask);
        handler.postDelayed(shiftTask, SHIFT_INTERVAL);
        refreshWeather();
        if (!prefs.getBoolean("configured", false)) {
            // 初回は設定を開いて地点を選んでもらう (ウィンドウ表示後に実行)
            handler.post(new Runnable() {
                public void run() {
                    if (resumed) {
                        prefs.edit().putBoolean("configured", true).commit();
                        showSettings();
                        // 閉じた後の開き方を案内する
                        Toast.makeText(MainActivity.this, R.string.hint, Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }

    @Override
    protected void onPause() {
        resumed = false;
        handler.removeCallbacks(clockTask);
        handler.removeCallbacks(shiftTask);
        handler.removeCallbacks(refreshTask);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (results != null) {
            results.dismiss();
        }
        if (dialog != null) {
            dialog.dismiss();
        }
        super.onDestroy();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            showSettings();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void applyTextSizes() {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        screenWidth = Math.max(metrics.widthPixels, metrics.heightPixels);
        screenHeight = Math.min(metrics.widthPixels, metrics.heightPixels);
        shiftRange = Math.max(6, screenHeight / 30);

        // 等幅 8 文字 (00:00:00) がシフト幅を引いた画面に収まる大きさ
        float clockSize = Math.min((screenWidth - 2 * shiftRange) * 0.19f, screenHeight * 0.40f);
        setPixelSize(ampmView, screenHeight * 0.07f);
        setPixelSize(clockView, clockSize);
        root.setPadding(shiftRange, shiftRange, shiftRange, shiftRange);
    }

    /** 言語によって長さが違うので、幅に収まらない行は文字を縮める。 */
    private void setFitted(TextView view, String text, float heightRatio) {
        float size = screenHeight * heightRatio;
        setPixelSize(view, size);
        float width = view.getPaint().measureText(text);
        float available = (screenWidth - 2 * shiftRange) * 0.96f;
        if (width > available) {
            setPixelSize(view, size * available / width);
        }
        view.setText(text);
    }

    private static void setPixelSize(TextView view, float size) {
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
    }

    private void applyColor() {
        int color = amber ? AMBER : GREEN;
        ampmView.setTextColor(color);
        clockView.setTextColor(color);
        dateView.setTextColor(color);
        weatherView.setTextColor(color);
        statusView.setTextColor(color);
    }

    /** AMOLED の焼き付き防止: 表示全体の位置を数ピクセルずらす。 */
    private void shiftPixels() {
        int x;
        int y;
        do {
            x = random.nextInt(2 * shiftRange + 1) - shiftRange;
            y = random.nextInt(2 * shiftRange + 1) - shiftRange;
        } while (x == shiftX && y == shiftY);
        shiftX = x;
        shiftY = y;
        root.setPadding(shiftRange + x, shiftRange + y, shiftRange - x, shiftRange - y);
    }

    private void updateClock() {
        Date now = new Date();
        clockView.setText(format(hour24 ? "HH:mm:ss" : "hh:mm:ss", Locale.US, now));
        dateFormat.setTimeZone(TimeZone.getDefault());
        setFitted(dateView, dateFormat.format(now) + "  " + format("EEE", Locale.getDefault(), now), 0.08f);
        ampmView.setText(format("a", Locale.getDefault(), now));
        ampmView.setVisibility(hour24 ? View.INVISIBLE : View.VISIBLE);
    }

    private static String format(String pattern, Locale locale, Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, locale);
        // 実行中に端末のタイムゾーンが変わっても追従する
        formatter.setTimeZone(TimeZone.getDefault());
        return formatter.format(date);
    }

    private String shortTime(long time) {
        return format(hour24 ? "HH:mm" : "h:mm a", Locale.getDefault(), new Date(time));
    }

    private void showStatus(String message) {
        setFitted(statusView, cityName() + "  " + message, 0.05f);
    }

    private void showTemperature() {
        String unit = fahrenheit ? "\u00B0F" : "\u00B0C";
        if (current == null) {
            setFitted(weatherView, "--- --.-" + unit, 0.11f);
            return;
        }
        double value = fahrenheit ? current.temperature * 9 / 5 + 32 : current.temperature;
        int textId = Weather.textId(current.code);
        String label = textId != 0 ? getString(textId) : "WMO " + current.code;
        setFitted(weatherView, Weather.icon(current.code) + " " + label + "  "
                + String.format("%.1f", Double.valueOf(value)) + unit, 0.11f);
    }

    private void clearWeather() {
        fetchedAt = 0;
        current = null;
        showTemperature();
        showStatus(getString(R.string.loading));
    }

    private void refreshWeather() {
        handler.removeCallbacks(refreshTask);
        final int id = ++requestId;
        final double lat = Double.parseDouble(latitude);
        final double lon = Double.parseDouble(longitude);
        new Thread() {
            @Override
            public void run() {
                Weather result = null;
                String error = null;
                try {
                    result = Weather.fetch(lat, lon);
                } catch (Exception e) {
                    String message = e.getMessage();
                    error = message != null && message.startsWith("HTTP ")
                            ? message : getString(R.string.net_error);
                }
                final Weather weather = result;
                final String failure = error;
                handler.post(new Runnable() {
                    public void run() {
                        onWeather(id, weather, failure);
                    }
                });
            }
        }.start();
    }

    private void onWeather(int id, Weather weather, String error) {
        if (id != requestId) {
            return;
        }
        if (weather != null) {
            fetchedAt = System.currentTimeMillis();
            current = weather;
            showTemperature();
            showStatus(getString(R.string.updated, shortTime(fetchedAt)));
        } else if (fetchedAt > 0) {
            showStatus(error + " (" + getString(R.string.last, shortTime(fetchedAt)) + ")");
        } else {
            showStatus(error + " - " + getString(R.string.retrying));
        }
        if (resumed) {
            handler.postDelayed(refreshTask, weather != null ? REFRESH_INTERVAL : RETRY_INTERVAL);
        }
    }

    private int cityIndex(String lat, String lon) {
        for (int i = 0; i < CITY_COORDS.length; i++) {
            if (CITY_COORDS[i][0].equals(lat) && CITY_COORDS[i][1].equals(lon)) {
                return i;
            }
        }
        return CUSTOM;
    }

    private String cityName() {
        int index = cityIndex(latitude, longitude);
        if (index != CUSTOM) {
            return getResources().getStringArray(R.array.cities)[index];
        }
        return placeName.length() > 0 ? placeName : latitude + "," + longitude;
    }

    private void showSettings() {
        if (dialog != null && dialog.isShowing()) {
            return;
        }
        View view = getLayoutInflater().inflate(R.layout.settings, null);
        final Spinner city = (Spinner) view.findViewById(R.id.city);
        final EditText latitudeInput = (EditText) view.findViewById(R.id.latitude);
        final EditText longitudeInput = (EditText) view.findViewById(R.id.longitude);
        final RadioGroup theme = (RadioGroup) view.findViewById(R.id.theme);
        final CheckBox hour24Input = (CheckBox) view.findViewById(R.id.hour24);

        final CheckBox fahrenheitInput = (CheckBox) view.findViewById(R.id.fahrenheit);
        final EditText queryInput = (EditText) view.findViewById(R.id.query);
        final Button searchButton = (Button) view.findViewById(R.id.search);
        /* 検索で選んだ地点: {名前, 緯度, 経度} */
        final String[] picked = {placeName, latitude, longitude};

        String[] presets = getResources().getStringArray(R.array.cities);
        String[] names = new String[presets.length + 1];
        System.arraycopy(presets, 0, names, 0, presets.length);
        names[presets.length] = getString(R.string.custom);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        city.setAdapter(adapter);
        final int initial = cityIndex(latitude, longitude);
        city.setSelection(initial);
        latitudeInput.setText(latitude);
        longitudeInput.setText(longitude);
        theme.check(amber ? R.id.theme_amber : R.id.theme_green);
        hour24Input.setChecked(hour24);
        fahrenheitInput.setChecked(fahrenheit);
        final Spinner languageInput = (Spinner) view.findViewById(R.id.language);
        String[] languageNames = (String[]) LANGUAGE_NAMES.clone();
        languageNames[0] = getString(R.string.system_default);
        ArrayAdapter<String> languageAdapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, languageNames);
        languageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageInput.setAdapter(languageAdapter);
        for (int i = 0; i < LANGUAGES.length; i++) {
            if (LANGUAGES[i].equals(language)) {
                languageInput.setSelection(i);
            }
        }
        final int[] selected = {initial};
        searchButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String query = queryInput.getText().toString().trim();
                if (query.length() > 0) {
                    search(query, searchButton, new PlaceListener() {
                        public void onPlace(Geocoder.Place place) {
                            picked[0] = place.name;
                            picked[1] = place.latitude;
                            picked[2] = place.longitude;
                            selected[0] = cityIndex(place.latitude, place.longitude);
                            city.setSelection(selected[0]);
                            latitudeInput.setText(place.latitude);
                            longitudeInput.setText(place.longitude);
                        }
                    });
                }
            }
        });

        city.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View item, int position, long id) {
                // 表示直後の通知では手入力値を上書きしない
                if (position != selected[0] && position < CITY_COORDS.length) {
                    latitudeInput.setText(CITY_COORDS[position][0]);
                    longitudeInput.setText(CITY_COORDS[position][1]);
                }
                selected[0] = position;
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.settings)
                .setView(view)
                .setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        String lat = latitudeInput.getText().toString().trim().replace(',', '.');
                        String lon = longitudeInput.getText().toString().trim().replace(',', '.');
                        boolean searched = lat.equals(picked[1]) && lon.equals(picked[2]);
                        saveSettings(lat, lon, searched ? picked[0] : "",
                                theme.getCheckedRadioButtonId() == R.id.theme_amber,
                                hour24Input.isChecked(), fahrenheitInput.isChecked());
                        changeLanguage(LANGUAGES[languageInput.getSelectedItemPosition()]);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();
    }

    private interface PlaceListener {
        void onPlace(Geocoder.Place place);
    }

    private void search(final String query, final Button button, final PlaceListener listener) {
        final AlertDialog owner = dialog;
        button.setEnabled(false);
        button.setText(R.string.searching);
        new Thread() {
            @Override
            public void run() {
                Geocoder.Place[] found = null;
                try {
                    found = Geocoder.search(query, Locale.getDefault().getLanguage());
                } catch (Exception e) {
                    // found は null のまま。下で失敗を表示する
                }
                final Geocoder.Place[] places = found;
                handler.post(new Runnable() {
                    public void run() {
                        button.setEnabled(true);
                        button.setText(R.string.search);
                        // 設定画面が閉じられていたら結果は捨てる
                        if (!isFinishing() && owner == dialog && owner.isShowing()) {
                            showPlaces(places, listener);
                        }
                    }
                });
            }
        }.start();
    }

    private void showPlaces(final Geocoder.Place[] places, final PlaceListener listener) {
        if (places == null || places.length == 0) {
            int message = places == null ? R.string.search_failed : R.string.no_results;
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            return;
        }
        String[] labels = new String[places.length];
        for (int i = 0; i < places.length; i++) {
            labels[i] = places[i].label;
        }
        results = new AlertDialog.Builder(this)
                .setTitle(R.string.choose)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        listener.onPlace(places[which]);
                    }
                })
                .create();
        results.show();
    }

    private void saveSettings(String lat, String lon, String place, boolean newAmber,
            boolean newHour24, boolean newFahrenheit) {
        boolean validLocation = inRange(lat, 90) && inRange(lon, 180);
        if (!validLocation) {
            Toast.makeText(this, R.string.invalid, Toast.LENGTH_LONG).show();
            place = placeName;
            lat = latitude;
            lon = longitude;
        }
        boolean moved = !lat.equals(latitude) || !lon.equals(longitude);
        latitude = lat;
        longitude = lon;
        amber = newAmber;
        hour24 = newHour24;
        fahrenheit = newFahrenheit;
        placeName = place;

        // apply() は API 9 からなので commit() を使う
        prefs.edit()
                .putString("latitude", latitude)
                .putString("longitude", longitude)
                .putBoolean("amber", amber)
                .putBoolean("hour24", hour24)
                .putBoolean("fahrenheit", fahrenheit)
                .putString("place", placeName)
                .commit();

        applyColor();
        updateClock();
        if (moved) {
            clearWeather();
        } else {
            showTemperature();
        }
        refreshWeather();
    }

    /** 言語が変わったら画面を作り直す。 */
    private void changeLanguage(String newLanguage) {
        if (newLanguage.equals(language)) {
            return;
        }
        language = newLanguage;
        prefs.edit().putString("language", language).commit();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private static boolean inRange(String text, double limit) {
        try {
            double value = Double.parseDouble(text);
            // NaN はこの比較で false になる
            return Math.abs(value) <= limit;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
