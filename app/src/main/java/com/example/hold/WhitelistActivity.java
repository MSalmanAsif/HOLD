package com.example.hold;

import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WhitelistActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private Set<String> whitelist;

    static class AppEntry {
        final String label;
        final String pkg;

        AppEntry(String label, String pkg) {
            this.label = label;
            this.pkg = pkg;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_whitelist);

        prefs = getSharedPreferences(FocusListenerService.PREFS_NAME, MODE_PRIVATE);
        whitelist = new HashSet<>(prefs.getStringSet(FocusListenerService.KEY_WHITELIST, new HashSet<>()));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        List<AppEntry> apps = loadInstalledApps();
        RecyclerView rv = findViewById(R.id.rvApps);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new AppAdapter(apps));
    }

    private List<AppEntry> loadInstalledApps() {
        List<AppEntry> list = new ArrayList<>();
        PackageManager pm = getPackageManager();
        for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
            if (pm.getLaunchIntentForPackage(ai.packageName) != null
                    && !ai.packageName.equals(getPackageName())) {
                String label = pm.getApplicationLabel(ai).toString();
                list.add(new AppEntry(label, ai.packageName));
            }
        }
        Collections.sort(list, (a, b) -> a.label.compareToIgnoreCase(b.label));
        return list;
    }

    private class AppAdapter extends RecyclerView.Adapter<AppAdapter.VH> {
        private final List<AppEntry> data;

        AppAdapter(List<AppEntry> data) {
            this.data = data;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_app_toggle, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            AppEntry app = data.get(position);
            h.tvLabel.setText(app.label);
            h.tvPkg.setText(app.pkg);
            h.cb.setOnCheckedChangeListener(null);
            h.cb.setChecked(whitelist.contains(app.pkg));
            h.cb.setOnCheckedChangeListener((btn, isChecked) -> {
                if (isChecked) whitelist.add(app.pkg);
                else whitelist.remove(app.pkg);
                prefs.edit().putStringSet(FocusListenerService.KEY_WHITELIST, new HashSet<>(whitelist)).apply();
            });
            h.itemView.setOnClickListener(v -> h.cb.setChecked(!h.cb.isChecked()));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvLabel, tvPkg;
            CheckBox cb;

            VH(@NonNull View v) {
                super(v);
                tvLabel = v.findViewById(R.id.tvAppLabel);
                tvPkg = v.findViewById(R.id.tvAppPkg);
                cb = v.findViewById(R.id.cbAllowed);
            }
        }
    }
}