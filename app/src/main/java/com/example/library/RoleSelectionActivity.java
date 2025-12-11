package com.example.library;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.airbnb.lottie.LottieAnimationView;

public class RoleSelectionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        Button btnAdminLogin = findViewById(R.id.btnAdminLogin);
        Button btnStudentLogin = findViewById(R.id.btnStudentLogin);

        // Reference to the Lottie background if you want to trigger or change animations
        LottieAnimationView lottieBackground = findViewById(R.id.lottieBackground);

        btnAdminLogin.setOnClickListener(v -> {
            // Optional: Play an effect or pulse on background
            if (lottieBackground != null) lottieBackground.playAnimation();
            Toast.makeText(this, "Admin Login Clicked", Toast.LENGTH_SHORT).show();
            Intent adminIntent = new Intent(this, com.example.library.admin.activities.LoginActivity.class);
            startActivity(adminIntent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnStudentLogin.setOnClickListener(v -> {
            if (lottieBackground != null) lottieBackground.playAnimation();
            Toast.makeText(this, "Student Login Clicked", Toast.LENGTH_SHORT).show();
            Intent studentIntent = new Intent(this, com.example.library.student.Activity.LoginActivity.class);
            startActivity(studentIntent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}