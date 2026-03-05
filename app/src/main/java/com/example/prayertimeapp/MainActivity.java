package com.example.prayertimeapp;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.switchmaterial.SwitchMaterial;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 2;
    private static final String PREFS_NAME = "PrayerTimePrefs";
    private static final String TIME_FORMAT_KEY = "is12Hour";

    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvCity, tvHijriDate, tvFajr, tvDhuhr, tvAsr, tvMaghrib, tvIsha;
    private Button btnQibla;
    private SwitchMaterial timeFormatSwitch;
    private SharedPreferences sharedPreferences;
    private Location lastKnownLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        setupQiblaButton();
        setupTimeFormatSwitch();

        requestPermissionsAndLoadData();
    }

    private void initializeViews() {
        tvCity = findViewById(R.id.tvCity);
        tvHijriDate = findViewById(R.id.tvHijriDate);
        tvFajr = findViewById(R.id.tvFajr);
        tvDhuhr = findViewById(R.id.tvDhuhr);
        tvAsr = findViewById(R.id.tvAsr);
        tvMaghrib = findViewById(R.id.tvMaghrib);
        tvIsha = findViewById(R.id.tvIsha);
        btnQibla = findViewById(R.id.btnQibla);
        timeFormatSwitch = findViewById(R.id.timeFormatSwitch);
    }

    private void setupQiblaButton() {
        btnQibla.setOnClickListener(v -> {
            if (lastKnownLocation != null) {
                Intent intent = new Intent(MainActivity.this, QiblaActivity.class);
                intent.putExtra("latitude", lastKnownLocation.getLatitude());
                intent.putExtra("longitude", lastKnownLocation.getLongitude());
                startActivity(intent);
            } else {
                Toast.makeText(MainActivity.this, "Location not available yet. Please wait.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupTimeFormatSwitch() {
        boolean is12Hour = sharedPreferences.getBoolean(TIME_FORMAT_KEY, false);
        timeFormatSwitch.setChecked(is12Hour);
        timeFormatSwitch.setText(is12Hour ? "12-Hour Format" : "24-Hour Format");

        timeFormatSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean(TIME_FORMAT_KEY, isChecked).apply();
            timeFormatSwitch.setText(isChecked ? "12-Hour Format" : "24-Hour Format");
            loadOfflineData(); // Re-load data to apply the new format
        });
    }

    private void requestPermissionsAndLoadData() {
        if (checkLocationPermission()) {
            getLastLocation();
        } else {
            requestLocationPermission();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST_CODE);
            }
        }
    }

    private boolean checkLocationPermission() {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
    }

    private void getLastLocation() {
        if (checkLocationPermission()) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    lastKnownLocation = location;
                    getCityAndFetchPrayerTimes(location.getLatitude(), location.getLongitude());
                } else {
                    Toast.makeText(MainActivity.this, "Could not get location. Loading offline data.", Toast.LENGTH_SHORT).show();
                    loadOfflineData();
                }
            });
        }
    }

    private void getCityAndFetchPrayerTimes(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                String city = addresses.get(0).getLocality();
                if (city != null) {
                    tvCity.setText(city);
                    fetchPrayerTimes(city);
                    saveData("city", city);
                } else {
                    loadOfflineData();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            loadOfflineData();
        }
    }

    private void fetchPrayerTimes(String city) {
        String url = "https://api.aladhan.com/v1/timingsByCity?city=" + city + "&country=PK&method=1";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            try {
                JSONObject data = response.getJSONObject("data");
                JSONObject timings = data.getJSONObject("timings");
                JSONObject hijri = data.getJSONObject("date").getJSONObject("hijri");

                String fajr = timings.getString("Fajr");
                String dhuhr = timings.getString("Dhuhr");
                String asr = timings.getString("Asr");
                String maghrib = timings.getString("Maghrib");
                String isha = timings.getString("Isha");
                String hijriDate = String.format(Locale.getDefault(), "%s %s %s AH", hijri.getString("day"), hijri.getJSONObject("month").getString("en"), hijri.getString("year"));

                savePrayerTimes(fajr, dhuhr, asr, maghrib, isha, hijriDate);
                updatePrayerTimesUI(fajr, dhuhr, asr, maghrib, isha, hijriDate);
                scheduleAllAzanNotifications(fajr, dhuhr, asr, maghrib, isha);

            } catch (JSONException e) {
                e.printStackTrace();
                loadOfflineData();
            }
        }, error -> {
            error.printStackTrace();
            loadOfflineData();
        });

        queue.add(jsonObjectRequest);
    }

    private void scheduleAllAzanNotifications(String fajr, String dhuhr, String asr, String maghrib, String isha) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(this, "Please grant permission to schedule alarms for notifications.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
                return;
            }
        }
        scheduleAzanNotification("Fajr", fajr);
        scheduleAzanNotification("Dhuhr", dhuhr);
        scheduleAzanNotification("Asr", asr);
        scheduleAzanNotification("Maghrib", maghrib);
        scheduleAzanNotification("Isha", isha);
    }

    private void scheduleAzanNotification(String prayerName, String prayerTime) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(this, AzanReceiver.class);
            intent.putExtra("PRAYER_NAME", prayerName);
            int requestCode = prayerName.hashCode();
            PendingIntent pendingIntent = PendingIntent.getBroadcast(this, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date prayerDate = sdf.parse(prayerTime);

            Calendar prayerCalendar = Calendar.getInstance();
            if (prayerDate != null) {
                prayerCalendar.setTime(prayerDate);
            }

            Calendar now = Calendar.getInstance();
            Calendar calendar = (Calendar) now.clone();
            calendar.set(Calendar.HOUR_OF_DAY, prayerCalendar.get(Calendar.HOUR_OF_DAY));
            calendar.set(Calendar.MINUTE, prayerCalendar.get(Calendar.MINUTE));
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            if (calendar.before(now)) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void updatePrayerTimesUI(String fajr, String dhuhr, String asr, String maghrib, String isha, String hijriDate) {
        boolean is12Hour = sharedPreferences.getBoolean(TIME_FORMAT_KEY, false);

        tvFajr.setText(formatTime(fajr, is12Hour));
        tvDhuhr.setText(formatTime(dhuhr, is12Hour));
        tvAsr.setText(formatTime(asr, is12Hour));
        tvMaghrib.setText(formatTime(maghrib, is12Hour));
        tvIsha.setText(formatTime(isha, is12Hour));
        tvHijriDate.setText(hijriDate);
    }

    private String formatTime(String time, boolean is12Hour) {
        if (time == null || time.equals("00:00")) return "--:--";
        try {
            SimpleDateFormat sdf24 = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date date = sdf24.parse(time);
            if (is12Hour) {
                SimpleDateFormat sdf12 = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                return sdf12.format(date);
            } else {
                return sdf24.format(date);
            }
        } catch (ParseException e) {
            e.printStackTrace();
            return time;
        }
    }

    private void savePrayerTimes(String fajr, String dhuhr, String asr, String maghrib, String isha, String hijriDate) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("fajr", fajr);
        editor.putString("dhuhr", dhuhr);
        editor.putString("asr", asr);
        editor.putString("maghrib", maghrib);
        editor.putString("isha", isha);
        editor.putString("hijriDate", hijriDate);
        editor.apply();
    }

    private void saveData(String key, String value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.apply();
    }

    private void loadOfflineData() {
        tvCity.setText(sharedPreferences.getString("city", "City"));
        String fajr = sharedPreferences.getString("fajr", "00:00");
        String dhuhr = sharedPreferences.getString("dhuhr", "00:00");
        String asr = sharedPreferences.getString("asr", "00:00");
        String maghrib = sharedPreferences.getString("maghrib", "00:00");
        String isha = sharedPreferences.getString("isha", "00:00");
        String hijriDate = sharedPreferences.getString("hijriDate", "Hijri Date");

        updatePrayerTimesUI(fajr, dhuhr, asr, maghrib, isha, hijriDate);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(this, "Location permission denied. Loading offline data.", Toast.LENGTH_SHORT).show();
                loadOfflineData();
            }
        }
    }
}
