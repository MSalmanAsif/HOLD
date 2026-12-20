package com.example.hold;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class HoldReleaseReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "hold_digest_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences(
                FocusListenerService.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putBoolean(FocusListenerService.KEY_HOLD_ACTIVE, false)
                .putLong(FocusListenerService.KEY_HOLD_END_TIME, 0L)
                .apply();

        CapsuleDbHelper db = new CapsuleDbHelper(context);
        int count = db.getCount();

        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "HOLD Digest", NotificationManager.IMPORTANCE_DEFAULT);
            nm.createNotificationChannel(ch);
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                context, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String message = count == 0
                ? "All quiet. No notifications were caught."
                : count + " held alert" + (count == 1 ? "" : "s") + " waiting in your digest.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("HOLD released.")
                .setContentText(message)
                .setContentIntent(pi)
                .setAutoCancel(true);

        nm.notify(101, builder.build());
    }
}