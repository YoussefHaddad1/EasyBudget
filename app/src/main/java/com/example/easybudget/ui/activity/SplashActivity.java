package com.example.easybudget.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import com.example.easybudget.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {
    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Log.d("SplashActivity", "onCreate - starting");
            binding = ActivitySplashBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            Log.d("SplashActivity", "onCreate - layout set");

            // Delay of 2 seconds before showing auth
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    Log.d("SplashActivity", "Launching AuthActivity");
                    startActivity(new Intent(this, AuthActivity.class));
                    finish();
                } catch (Exception e) {
                    Log.e("SplashActivity", "Error launching AuthActivity", e);
                }
            }, 2000);
        } catch (Exception e) {
            Log.e("SplashActivity", "onCreate error", e);
        }
    }
}

