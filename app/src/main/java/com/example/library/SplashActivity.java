package com.example.library;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Show splash for 3 seconds, then open main/role selection activity
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, RoleSelectionActivity.class));
            finish();
        }, 3000); // 3000 ms = 3 seconds
    }
}