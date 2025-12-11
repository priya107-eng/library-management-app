package com.example.library.student.Activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.library.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.*;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    private static final int PICK_IMAGE = 101;
    private static final int REQUEST_PERMISSION = 102;

    private EditText etName, etEmail, etPassword, etDepartment, etRollNumber;
    private Button btnRegister, btnSelectPhoto;
    private TextView tvLogin;
    private ImageView imgProfile;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private Uri selectedImageUri = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etDepartment = findViewById(R.id.etDepartment);
        etRollNumber = findViewById(R.id.etRollNumber);
        btnRegister = findViewById(R.id.btnRegister);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        tvLogin = findViewById(R.id.tvLogin);
        imgProfile = findViewById(R.id.imgProfile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        btnRegister.setOnClickListener(v -> registerStudent());
        btnSelectPhoto.setOnClickListener(v -> handleSelectPhotoClicked());

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void handleSelectPhotoClicked() {
        // Android 13+ requires READ_MEDIA_IMAGES, older requires READ_EXTERNAL_STORAGE.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_PERMISSION);
            } else {
                openImagePicker();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSION);
            } else {
                openImagePicker();
            }
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission denied! Can't select photo.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            imgProfile.setImageURI(selectedImageUri);
        }
    }

    private void registerStudent() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();
        String roll = etRollNumber.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || department.isEmpty() || roll.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegister.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    if (selectedImageUri != null) {
                        uploadProfileImage(uid, name, email, department, roll);
                    } else {
                        saveUserProfile(uid, name, email, department, roll, null);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnRegister.setEnabled(true);
                });
    }

    private void uploadProfileImage(String uid, String name, String email, String department, String roll) {
        StorageReference storageRef = storage.getReference().child("profile_images/" + uid + ".jpg");
        storageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String imageUrl = uri.toString();
                    saveUserProfile(uid, name, email, department, roll, imageUrl);
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnRegister.setEnabled(true);
                });
    }

    /**
     * Save student profile both under /users/{uid} and /departments/{dept}/students/{uid}
     */
    private void saveUserProfile(String uid, String name, String email, String department, String roll, @Nullable String imageUrl) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", name);
        profile.put("email", email);
        profile.put("department", department);
        profile.put("rollNumber", roll);
        profile.put("role", "student");
        profile.put("uid", uid);
        if (imageUrl != null) {
            profile.put("profileImageUrl", imageUrl);
        }

        // Write to /users/{uid} (for auth and profile)
        db.collection("users").document(uid)
                .set(profile)
                .addOnSuccessListener(aVoid -> {
                    // ALSO write to /departments/{department}/students/{uid}
                    db.collection("departments")
                            .document(department)
                            .collection("students")
                            .document(uid)
                            .set(profile)
                            .addOnSuccessListener(bVoid -> {
                                Toast.makeText(this, "Registration successful! Please log in.", Toast.LENGTH_SHORT).show();
                                btnRegister.setEnabled(true);
                                startActivity(new Intent(this, LoginActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Dept save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                btnRegister.setEnabled(true);
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Profile save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnRegister.setEnabled(true);
                    if (auth.getCurrentUser() != null) {
                        auth.getCurrentUser().delete();
                    }
                });
    }
}