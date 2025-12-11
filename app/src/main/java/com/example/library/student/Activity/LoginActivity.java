package com.example.library.student.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.library.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import com.google.firebase.messaging.FirebaseMessaging;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    // Hardcoded admin email
    private final String ADMIN_EMAIL = "admin@yourdomain.com";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: LoginActivity started");
        setContentView(R.layout.activity_login);

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Log FCM token at activity startup for easy copy
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                        return;
                    }
                    String token = task.getResult();
                    Log.d("FCM_TOKEN", token); // Easily copyable in Logcat
                    // Optionally: Toast.makeText(this, token, Toast.LENGTH_SHORT).show();
                });

        btnLogin.setOnClickListener(v -> loginUser());
        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email and password are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Attempting login for: " + email);
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        showError("Authentication failed.");
                        return;
                    }

                    String uid = user.getUid();
                    Log.d(TAG, "Login successful for UID: " + uid);

                    // Fetch and update FCM token in Firestore after login
                    FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String token = task.getResult();
                            db.collection("users")
                                    .document(uid)
                                    .update("fcmToken", token);
                        }
                    });

                    if (email.equalsIgnoreCase(ADMIN_EMAIL)) {
                        // Admin login
                        Log.d(TAG, "Admin login detected");
                        saveUserSession(false);
                        Intent intent = new Intent(this, com.example.library.admin.activities.AdminDashboardActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        // Student: check for existing profile in Firestore
                        Log.d(TAG, "Checking student profile in Firestore");
                        db.collection("users").document(uid)
                                .get()
                                .addOnSuccessListener(document -> {
                                    if (document.exists()) {
                                        Log.d(TAG, "Student profile found, navigating to StudentHomeActivity");
                                        saveUserSession(true);
                                        navigateToStudentHome();
                                    } else {
                                        Log.e(TAG, "Student profile not found in Firestore");
                                        showError("Profile not found. Please register first.");
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Profile check failed", e);
                                    showError("Profile check failed: " + e.getMessage());
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Login failed", e);
                    showError("Login failed: " + e.getMessage());
                });
    }

    private void saveUserSession(boolean isStudent) {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        prefs.edit()
                .putBoolean("isLoggedIn", true)
                .putBoolean("isStudent", isStudent)
                .apply();
        Log.d(TAG, "User session saved - isStudent: " + isStudent);
    }

    private void navigateToStudentHome() {
        try {
            Log.d(TAG, "Starting StudentHomeActivity");
            Intent intent = new Intent(LoginActivity.this, StudentHomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error starting StudentHomeActivity", e);
            showError("Error opening student home: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        Log.e(TAG, "Showing error: " + msg);
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        btnLogin.setEnabled(true);
        btnLogin.setText("Login");
    }
}