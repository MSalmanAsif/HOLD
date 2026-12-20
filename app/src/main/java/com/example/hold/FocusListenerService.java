package com.example.hold;

import android.app.Notification;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.HashSet;
import java.util.Set;

public class FocusListenerService extends NotificationListenerService {

    public static final String PREFS_NAME = "hold_prefs";
    public static final String KEY_HOLD_ACTIVE = "hold_active";
    public static final String KEY_HOLD_END_TIME = "hold_end_time";
    public static final String KEY_WHITELIST = "vip_whitelist";

    private CapsuleDbHelper db;

    @Override
    public void onCreate() {
        super.onCreate();
        db = new CapsuleDbHelper(this);
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.isOngoing()) return;

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (!prefs.getBoolean(KEY_HOLD_ACTIVE, false)) return;

        String pkg = sbn.getPackageName();
        if (pkg.equals(getPackageName())) return;

        // Check VIP Whitelist
        Set<String> whitelist = prefs.getStringSet(KEY_WHITELIST, new HashSet<>());
        if (whitelist.contains(pkg)) return;

        Notification notification = sbn.getNotification();
        if (notification == null || notification.extras == null) return;

        Bundle extras = notification.extras;
        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);

        String title = titleCs != null ? titleCs.toString() : "Notification";
        String body = textCs != null ? textCs.toString() : "";
        if (body.isEmpty() && title.equals("Notification")) return;

        String appName = resolveAppName(pkg);

        db.insertItem(pkg, appName, title, body, sbn.getPostTime());
        cancelNotification(sbn.getKey());
    }

    private String resolveAppName(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (Exception e) {
            return pkg;
        }
    }
}