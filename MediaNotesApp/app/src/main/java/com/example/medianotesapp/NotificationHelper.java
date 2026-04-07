package com.example.medianotesapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class NotificationHelper {

    private static final String CHANNEL_ID   = "notes_reminder_channel";
    private static final String CHANNEL_NAME = "Notes Reminder";
    private static final int    NOTIF_ID     = 1001;

    // Roll No 65 → 65 % 3 = 2 → "Check your notes and stay prepared"
    private static final String NOTIF_MESSAGE = "Check your notes and stay prepared";

    // ── Create Notification Channel (required for Android 8+) ────────────────

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Periodic reminders to review your notes");

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);
            if (manager != null)
                manager.createNotificationChannel(channel);
        }
    }

    // ── Send the Reminder Notification ───────────────────────────────────────

    public static void sendReminderNotification(Context context) {

        // Tapping the notification opens MainActivity
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("📓 Notes Reminder")
                        .setContentText(NOTIF_MESSAGE)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText("Reminder: " + NOTIF_MESSAGE))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (manager != null)
            manager.notify(NOTIF_ID, builder.build());
    }
}