package com.example.hold;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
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
    private TextView tvStatusLabel, tvCount, tvEmpty, btnAccess, btnRefresh;
    private Button btnToggleFocus, btnClearAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new CapsuleDbHelper(this);
        prefs = getSharedPreferences(FocusListenerService.PREFS_NAME, MODE_PRIVATE);

        statusDot = findViewById(R.id.statusDot);
        tvStatusLabel = findViewById(R.id.tvStatusLabel);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnAccess = findViewById(R.id.btnAccess);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnToggleFocus = findViewById(R.id.btnToggleFocus);
        btnClearAll = findViewById(R.id.btnClearAll);

        RecyclerView rv = findViewById(R.id.rvDigest);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CapsuleAdapter(items);
        rv.setAdapter(adapter);

        btnAccess.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));

        btnToggleFocus.setOnClickListener(v -> {
            if (!isNotificationServiceEnabled()) {
                Toast.makeText(this, "Enable notification access first", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                return;
            }
            boolean current = prefs.getBoolean(FocusListenerService.KEY_HOLD_ACTIVE, false);
            prefs.edit().putBoolean(FocusListenerService.KEY_HOLD_ACTIVE, !current).apply();
            updateStatusUi();
        });

        btnClearAll.setOnClickListener(v -> {
            db.clearAll();
            loadDigest();
        });

        btnRefresh.setOnClickListener(v -> loadDigest());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatusUi();
        loadDigest();
    }

    private void updateStatusUi() {
        boolean isHolding = prefs.getBoolean(FocusListenerService.KEY_HOLD_ACTIVE, false);
        boolean hasAccess = isNotificationServiceEnabled();

        btnAccess.setText(hasAccess ? "ACCESS ON" : "GRANT ACCESS");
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
    }

    private void loadDigest() {
        items.clear();
        items.addAll(db.getAllItems());
        adapter.notifyDataSetChanged();

        tvCount.setText(String.format(Locale.getDefault(), "%02d", items.size()));
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean isNotificationServiceEnabled() {
        String flat = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return flat != null && flat.contains(getPackageName());
    }
}