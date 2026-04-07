package com.example.medianotesapp;

import androidx.multidex.MultiDexApplication;

public class MyApp extends MultiDexApplication {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createNotificationChannel(this);
    }
}