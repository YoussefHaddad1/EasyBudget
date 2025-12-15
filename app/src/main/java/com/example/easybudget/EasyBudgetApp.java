package com.example.easybudget;

import android.app.Application;
import android.util.Log;

public class EasyBudgetApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Global exception handler
        Thread.setDefaultUncaughtExceptionHandler((thread, exception) -> {
            Log.e("CRASH", "Uncaught exception in thread " + thread.getName(), exception);
            exception.printStackTrace();
        });
        
        Log.d("EasyBudgetApp", "Application initialized");
    }
}

