package com.example.hold;

import android.app.Notification;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class FocusListenerService extends NotificationListenerService {

    public static final String PREFS_NAME = "hold_prefs";
    public static final String KEY_HOLD_ACTIVE = "hold_active";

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
        boolean isHolding = prefs.getBoolean(KEY_HOLD_ACTIVE, false);
        if (!isHolding) return;

        // Ignore our own app notifications
        String pkg = sbn.getPackageName();
        if (pkg.equals(getPackageName())) return;

        Notification notification = sbn.getNotification();
        if (notification == null || notification.extras == null) return;

        Bundle extras = notification.extras;
        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);

        String title = titleCs != null ? titleCs.toString() : "Notification";
        String body = textCs != null ? textCs.toString() : "";
        if (body.isEmpty() && title.equals("Notification")) return;

        String appName = resolveAppName(pkg);

        db.insertItem(appName, title, body, sbn.getPostTime());

        // Suppress from status bar shade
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