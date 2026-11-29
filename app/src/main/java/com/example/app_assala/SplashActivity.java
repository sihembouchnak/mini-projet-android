package com.example.app_assala;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_assala.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable runnable = this::navigateToAuth;
    private boolean isNavigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnEnterApp.setOnClickListener(v -> navigateToAuth());

        binding.flSplashMark.setAlpha(0f);
        binding.flSplashMark.setScaleX(0.82f);
        binding.flSplashMark.setScaleY(0.82f);
        binding.flSplashMark.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(900)
                .setStartDelay(120)
                .start();

        binding.tvAppName.setAlpha(0f);
        binding.tvAppName.setTranslationY(24f);
        binding.tvAppName.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(700)
                .setStartDelay(420)
                .start();

        binding.tvTagline.setAlpha(0f);
        binding.tvTagline.animate()
                .alpha(1f)
                .setDuration(700)
                .setStartDelay(700)
                .start();

        handler.postDelayed(runnable, 3000);
    }

    private synchronized void navigateToAuth() {
        if (!isNavigated && !isFinishing()) {
            isNavigated = true;
            handler.removeCallbacks(runnable);
            Intent intent = new Intent(SplashActivity.this, AuthActivity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable);
    }
}
