package com.example.library.admin.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.library.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class EditStudentActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 101;

    private EditText etName, etRollNumber, etEmail, etDepartment;
    private Button btnSave, btnChooseImage;
    private ImageView ivStudent;

    private Uri selectedImageUri = null;
    private String oldImageUrl = null;

    private String documentId, departmentId;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student);

        db = FirebaseFirestore.getInstance();

        // Initialize views
        ivStudent = findViewById(R.id.ivStudent);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        etName = findViewById(R.id.etName);
        etRollNumber = findViewById(R.id.etRollNumber);
        etEmail = findViewById(R.id.etEmail);
        etDepartment = findViewById(R.id.etDepartment);
        btnSave = findViewById(R.id.btnSaveStudent);

        // Get student data from Intent
        documentId = getIntent().getStringExtra("DOCUMENT_ID");
        departmentId = getIntent().getStringExtra("DEPARTMENT");
        etName.setText(getIntent().getStringExtra("NAME"));
        etRollNumber.setText(getIntent().getStringExtra("ROLL_NUMBER"));
        etEmail.setText(getIntent().getStringExtra("EMAIL"));
        etDepartment.setText(departmentId);
        oldImageUrl = getIntent().getStringExtra("IMAGE_URL");

        // Show existing image if available
        if (!TextUtils.isEmpty(oldImageUrl)) {
            Glide.with(this).load(oldImageUrl)
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .into(ivStudent);
        }

        btnChooseImage.setOnClickListener(v -> openImageChooser());
        btnSave.setOnClickListener(v -> saveStudentEdits());
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                ivStudent.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void saveStudentEdits() {
        String name = etName.getText().toString().trim();
        String roll = etRollNumber.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String dept = etDepartment.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(roll) || TextUtils.isEmpty(email) || TextUtils.isEmpty(dept)) {
            Toast.makeText(this, "All fields except image are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (departmentId == null) departmentId = dept; // fallback

        if (selectedImageUri != null) {
            uploadImageThenSave(name, roll, email, dept);
        } else {
            saveStudentInfoToFirestore(name, roll, email, dept, oldImageUrl);
        }
    }

    private void uploadImageThenSave(String name, String roll, String email, String dept) {
        StorageReference storageRef = FirebaseStorage.getInstance()
                .getReference("student_images/" + documentId + ".jpg");
        storageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot ->
                        storageRef.getDownloadUrl().addOnSuccessListener(uri ->
                                saveStudentInfoToFirestore(name, roll, email, dept, uri.toString())
                        )
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void saveStudentInfoToFirestore(String name, String roll, String email, String dept, String imageUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("rollNumber", roll);
        updates.put("email", email);
        updates.put("department", dept);
        if (!TextUtils.isEmpty(imageUrl)) updates.put("imageUrl", imageUrl);

        db.collection("departments")
                .document(departmentId)
                .collection("students")
                .document(documentId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Student updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

        // If student is stored globally
        db.collection("users")
                .document(documentId)
                .update(updates);
    }
}