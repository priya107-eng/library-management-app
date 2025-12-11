package com.example.library.student.Activity;

import android.os.Bundle;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.library.R;
import com.example.library.student.models.Student;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private EditText etProfileName, etProfileDepartment, etProfileRoll;
    private TextView etProfileEmail; // Email is non-editable
    private Button btnUpdateProfile;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private Student student;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etProfileName = findViewById(R.id.etProfileName);
        etProfileDepartment = findViewById(R.id.etProfileDepartment);
        etProfileRoll = findViewById(R.id.etProfileRoll);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Load student data from Intent if available, otherwise fetch from Firestore
        Object studentExtra = getIntent().getSerializableExtra("STUDENT");
        if (studentExtra instanceof Student) {
            student = (Student) studentExtra;
            setFieldsFromStudent(student);
        } else {
            loadProfile();
        }

        btnUpdateProfile.setOnClickListener(v -> updateProfile());
    }

    private void setFieldsFromStudent(Student student) {
        etProfileName.setText(student.getName() != null ? student.getName() : "");
        etProfileDepartment.setText(student.getDepartment() != null ? student.getDepartment() : "");
        etProfileRoll.setText(student.getRollNumber() != null ? student.getRollNumber() : "");
        etProfileEmail.setText(student.getEmail() != null ? student.getEmail() : "");
        etProfileEmail.setEnabled(false); // Email is always non-editable
    }

    private void loadProfile() {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (uid == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db.collection("users").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        student = document.toObject(Student.class);
                        if (student != null) {
                            setFieldsFromStudent(student);
                        }
                    } else {
                        Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateProfile() {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (uid == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etProfileName.getText().toString().trim();
        String department = etProfileDepartment.getText().toString().trim();
        String roll = etProfileRoll.getText().toString().trim();

        if (name.isEmpty() || department.isEmpty() || roll.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUpdateProfile.setEnabled(false);
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("department", department);
        updates.put("rollNumber", roll);

        db.collection("users").document(uid)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                    btnUpdateProfile.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnUpdateProfile.setEnabled(true);
                });
    }
}