package com.example.app_assala;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;

public class AsalaApplication extends Application {

    private static final String TAG = "AsalaApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
            }
            AppCheckConfigurer.install();
        } catch (Exception e) {
            Log.e(TAG, "Firebase / AppCheck safe initialization: " + e.getMessage());
        }
    }
}
