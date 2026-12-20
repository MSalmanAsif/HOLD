package com.example.hold;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private CapsuleDbHelper db;
    private SharedPreferences prefs;
    private final List<CapsuleItem> items = new ArrayList<>();
    private CapsuleAdapter adapter;

    private View statusDot;
    private TextView tvStatusLabel, tvCount, tvTimer, tvEmpty, btnAccess, btnRefresh, btnWhitelist;
    private Button btnToggleFocus, btnClearAll;
    private EditText etSearch;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {

        @Override
        public void run() {
            updateTimerText();
            timerHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new CapsuleDbHelper(this);
        prefs = getSharedPreferences(FocusListenerService.PREFS_NAME, MODE_PRIVATE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 200);
        }

        statusDot = findViewById(R.id.statusDot);
        tvStatusLabel = findViewById(R.id.tvStatusLabel);
        tvCount = findViewById(R.id.tvCount);
        tvTimer = findViewById(R.id.tvTimer);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnAccess = findViewById(R.id.btnAccess);
        btnWhitelist = findViewById(R.id.btnWhitelist);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnToggleFocus = findViewById(R.id.btnToggleFocus);
        btnClearAll = findViewById(R.id.btnClearAll);
        etSearch = findViewById(R.id.etSearch);

        RecyclerView rv = findViewById(R.id.rvDigest);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CapsuleAdapter(items);
        rv.setAdapter(adapter);

        btnAccess.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));

        btnWhitelist.setOnClickListener(v ->
                startActivity(new Intent(this, WhitelistActivity.class)));

        findViewById(R.id.btn25m).setOnClickListener(v -> startTimedHold(25));
        findViewById(R.id.btn45m).setOnClickListener(v -> startTimedHold(45));
        findViewById(R.id.btn60m).setOnClickListener(v -> startTimedHold(60));

        btnToggleFocus.setOnClickListener(v -> {
            if (!isNotificationServiceEnabled()) {
                Toast.makeText(this, "Enable notification access first", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                return;
            }
            boolean current = prefs.getBoolean(FocusListenerService.KEY_HOLD_ACTIVE, false);
            if (current) {
                cancelHoldAlarm();
                prefs.edit()
                        .putBoolean(FocusListenerService.KEY_HOLD_ACTIVE, false)
                        .putLong(FocusListenerService.KEY_HOLD_END_TIME, 0L)
                        .apply();
            } else {
                prefs.edit()
                        .putBoolean(FocusListenerService.KEY_HOLD_ACTIVE, true)
                        .putLong(FocusListenerService.KEY_HOLD_END_TIME, 0L)
                        .apply();
            }
            updateStatusUi();
        });

        btnClearAll.setOnClickListener(v -> {
            db.clearAll();
            loadDigest();
        });

        btnRefresh.setOnClickListener(v -> loadDigest());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadDigest();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatusUi();
        loadDigest();
        timerHandler.post(timerRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        timerHandler.removeCallbacks(timerRunnable);
    }

    private void startTimedHold(int minutes) {
        if (!isNotificationServiceEnabled()) {
            Toast.makeText(this, "Enable notification access first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            return;
        }
        long endTime = System.currentTimeMillis() + (minutes * 60_000L);
        prefs.edit()
                .putBoolean(FocusListenerService.KEY_HOLD_ACTIVE, true)
                .putLong(FocusListenerService.KEY_HOLD_END_TIME, endTime)
                .apply();

        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = getAlarmPendingIntent();
        if (am != null) {
            am.set(AlarmManager.RTC_WAKEUP, endTime, pi);
        }
        Toast.makeText(this, "HOLD active for " + minutes + " min", Toast.LENGTH_SHORT).show();
        updateStatusUi();
    }

    private void cancelHoldAlarm() {
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(getAlarmPendingIntent());
    }

    private PendingIntent getAlarmPendingIntent() {
        Intent intent = new Intent(this, HoldReleaseReceiver.class);
        return PendingIntent.getBroadcast(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void updateStatusUi() {
        boolean isHolding = prefs.getBoolean(FocusListenerService.KEY_HOLD_ACTIVE, false);
        boolean hasAccess = isNotificationServiceEnabled();

        btnAccess.setText(hasAccess ? "ON" : "ACCESS");
        btnAccess.setTextColor(ContextCompat.getColor(this,
                hasAccess ? R.color.signal_green : R.color.ink_primary));

        if (isHolding) {
            statusDot.setBackgroundResource(R.drawable.bg_status_dot_active);
            tvStatusLabel.setText("HOLDING — SILENCING INCOMING ALERTS");
            tvStatusLabel.setTextColor(ContextCompat.getColor(this, R.color.signal_red));
            btnToggleFocus.setText("RELEASE HOLD");
            btnToggleFocus.setBackgroundTintList(
                    ContextCompat.getColorStateList(this, R.color.signal_red));
        } else {
            statusDot.setBackgroundResource(R.drawable.bg_status_dot_idle);
            tvStatusLabel.setText("CAPSULE OPEN — PASSING ALERTS");
            tvStatusLabel.setTextColor(ContextCompat.getColor(this, R.color.ink_muted));
            btnToggleFocus.setText("START HOLD");
            btnToggleFocus.setBackgroundTintList(
                    ContextCompat.getColorStateList(this, R.color.ink_primary));
        }
        updateTimerText();
    }

    private void updateTimerText() {
        boolean isHolding = prefs.getBoolean(FocusListenerService.KEY_HOLD_ACTIVE, false);
        long endTime = prefs.getLong(FocusListenerService.KEY_HOLD_END_TIME, 0L);
        if (!isHolding || endTime <= 0L) {
            tvTimer.setText("");
            return;
        }
        long remaining = endTime - System.currentTimeMillis();
        if (remaining <= 0) {
            tvTimer.setText("00:00");
            return;
        }
        long mins = (remaining / 1000) / 60;
        long secs = (remaining / 1000) % 60;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
    }

    private void loadDigest() {
        String q = etSearch.getText() != null ? etSearch.getText().toString() : "";
        items.clear();
        items.addAll(db.searchItems(q));
        adapter.notifyDataSetChanged();

        tvCount.setText(String.format(Locale.getDefault(), "%02d", db.getCount()));
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean isNotificationServiceEnabled() {
        String flat = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return flat != null && flat.contains(getPackageName());
    }
}