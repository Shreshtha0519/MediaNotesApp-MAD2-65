package com.example.medianotesapp;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class NotesWorker extends Worker {

    private static final String TAG = "NotesWorker";

    public NotesWorker(@NonNull Context context,
                       @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            Context context = getApplicationContext();

            // Check how many notes exist in DB
            DatabaseHelper dbHelper = new DatabaseHelper(context);
            int noteCount = dbHelper.getNoteCount();

            Log.d(TAG, "NotesWorker running — total notes: " + noteCount);

            // Ensure notification channel exists
            NotificationHelper.createNotificationChannel(context);

            // Send notification if there are saved notes
            if (noteCount > 0) {
                NotificationHelper.sendReminderNotification(context);
                Log.d(TAG, "Notification sent for " + noteCount + " notes.");
            } else {
                Log.d(TAG, "No notes found — skipping notification.");
            }

            return Result.success();

        } catch (Exception e) {
            Log.e(TAG, "NotesWorker failed: " + e.getMessage());
            return Result.retry();
        }
    }
}