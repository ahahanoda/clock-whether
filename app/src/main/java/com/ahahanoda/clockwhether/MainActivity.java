package com.ahahanoda.clockwhether;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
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

    private static final String[] CITY_NAMES = {
            "Tokyo", "Sapporo", "Sendai", "Niigata", "Nagoya",
            "Osaka", "Hiroshima", "Fukuoka", "Naha", "Custom"};
    private static final String[][] CITY_COORDS = {
            {"35.6895", "139.6917"}, {"43.0618", "141.3545"}, {"38.2682", "140.8694"},
            {"37.9162", "139.0364"}, {"35.1815", "136.9066"}, {"34.6937", "135.5023"},
            {"34.3853", "132.4553"}, {"33.5904", "130.4017"}, {"26.2124", "127.6809"}};
    private static final int CUSTOM = CITY_COORDS.length;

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
        setContentView(R.layout.main);

        root = findViewById(R.id.root);
        ampmView = (TextView) findViewById(R.id.ampm);
        clockView = (TextView) findViewById(R.id.clock);
        dateView = (TextView) findViewById(R.id.date);
        weatherView = (TextView) findViewById(R.id.weather);
        statusView = (TextView) findViewById(R.id.status);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        latitude = prefs.getString("latitude", CITY_COORDS[0][0]);
        longitude = prefs.getString("longitude", CITY_COORDS[0][1]);
        amber = prefs.getBoolean("amber", false);
        hour24 = prefs.getBoolean("hour24", true);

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
    protected void onResume() {
        super.onResume();
        resumed = true;
        handler.post(clockTask);
        handler.postDelayed(shiftTask, SHIFT_INTERVAL);
        refreshWeather();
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
        int width = Math.max(metrics.widthPixels, metrics.heightPixels);
        int height = Math.min(metrics.widthPixels, metrics.heightPixels);
        shiftRange = Math.max(6, height / 30);

        // 等幅 8 文字 (00:00:00) がシフト幅を引いた画面に収まる大きさ
        float clockSize = Math.min((width - 2 * shiftRange) * 0.19f, height * 0.40f);
        setPixelSize(ampmView, height * 0.07f);
        setPixelSize(clockView, clockSize);
        setPixelSize(dateView, height * 0.08f);
        setPixelSize(weatherView, height * 0.11f);
        setPixelSize(statusView, height * 0.05f);
        root.setPadding(shiftRange, shiftRange, shiftRange, shiftRange);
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
        clockView.setText(format(hour24 ? "HH:mm:ss" : "hh:mm:ss", now));
        dateView.setText(format("yyyy-MM-dd EEE", now).toUpperCase(Locale.US));
        ampmView.setText(format("a", now));
        ampmView.setVisibility(hour24 ? View.INVISIBLE : View.VISIBLE);
    }

    private static String format(String pattern, Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, Locale.US);
        // 実行中に端末のタイムゾーンが変わっても追従する
        formatter.setTimeZone(TimeZone.getDefault());
        return formatter.format(date);
    }

    private void clearWeather() {
        fetchedAt = 0;
        weatherView.setText("--- --.-\u00B0C");
        statusView.setText(cityName() + "  LOADING...");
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
                    error = message != null && message.startsWith("HTTP ") ? message : "NET ERROR";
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
            weatherView.setText(String.format(Locale.US, "%s  %.1f\u00B0C",
                    Weather.label(weather.code), Double.valueOf(weather.temperature)));
            statusView.setText(cityName() + "  UPDATED " + format("HH:mm", new Date(fetchedAt)));
        } else if (fetchedAt > 0) {
            statusView.setText(cityName() + "  " + error + " (LAST "
                    + format("HH:mm", new Date(fetchedAt)) + ")");
        } else {
            statusView.setText(cityName() + "  " + error + " - RETRYING");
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
        if (index == CUSTOM) {
            return latitude + "," + longitude;
        }
        return CITY_NAMES[index].toUpperCase(Locale.US);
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

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, CITY_NAMES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        city.setAdapter(adapter);
        final int initial = cityIndex(latitude, longitude);
        city.setSelection(initial);
        latitudeInput.setText(latitude);
        longitudeInput.setText(longitude);
        theme.check(amber ? R.id.theme_amber : R.id.theme_green);
        hour24Input.setChecked(hour24);

        city.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            private int last = initial;

            public void onItemSelected(AdapterView<?> parent, View item, int position, long id) {
                // 表示直後の通知では手入力値を上書きしない
                if (position != last && position < CITY_COORDS.length) {
                    latitudeInput.setText(CITY_COORDS[position][0]);
                    longitudeInput.setText(CITY_COORDS[position][1]);
                }
                last = position;
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        dialog = new AlertDialog.Builder(this)
                .setTitle("Settings")
                .setView(view)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        saveSettings(latitudeInput.getText().toString().trim(),
                                longitudeInput.getText().toString().trim(),
                                theme.getCheckedRadioButtonId() == R.id.theme_amber,
                                hour24Input.isChecked());
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();
    }

    private void saveSettings(String lat, String lon, boolean newAmber, boolean newHour24) {
        boolean validLocation = inRange(lat, 90) && inRange(lon, 180);
        if (!validLocation) {
            Toast.makeText(this, "Invalid latitude / longitude", Toast.LENGTH_LONG).show();
            lat = latitude;
            lon = longitude;
        }
        boolean moved = !lat.equals(latitude) || !lon.equals(longitude);
        latitude = lat;
        longitude = lon;
        amber = newAmber;
        hour24 = newHour24;

        // apply() は API 9 からなので commit() を使う
        prefs.edit()
                .putString("latitude", latitude)
                .putString("longitude", longitude)
                .putBoolean("amber", amber)
                .putBoolean("hour24", hour24)
                .commit();

        applyColor();
        updateClock();
        if (moved) {
            clearWeather();
        }
        refreshWeather();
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
