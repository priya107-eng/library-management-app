package com.example.library.admin.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.TextView;
import android.view.View;
import android.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.library.R;
import com.example.library.admin.models.Student;
import com.example.library.admin.adapters.StudentAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.*;

public class StudentsManagementActivity extends AppCompatActivity {

    private Uri selectedImageUri;
    private ImageView dialogImageView;
    private RecyclerView recyclerView;
    private StudentAdapter studentAdapter;
    private final List<Student> studentList = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private String selectedDepartment;

    private ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students_management);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        // Getting department name from intent
        selectedDepartment = getIntent().getStringExtra("DEPARTMENT_NAME");
        if (selectedDepartment == null || selectedDepartment.isEmpty()) {
            Toast.makeText(this, "Department not selected!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display selected department on UI
        TextView tvDepartmentSelected = findViewById(R.id.tvDepartmentSelected);
        tvDepartmentSelected.setText("Department: " + selectedDepartment);

        recyclerView = findViewById(R.id.recyclerViewStudents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnAddStudent = findViewById(R.id.btnAddStudent);
        btnAddStudent.setOnClickListener(v -> showAddStudentDialog());

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (dialogImageView != null) {
                            dialogImageView.setImageURI(selectedImageUri);
                        }
                    }
                }
        );

        loadStudentsFromFirestore();
    }

    private void showAddStudentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Student");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_student, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etStudentName);
        EditText etRoll = dialogView.findViewById(R.id.etStudentRoll);
        EditText etEmail = dialogView.findViewById(R.id.etStudentEmail);
        EditText etPassword = dialogView.findViewById(R.id.etStudentPassword); // Add password field to XML
        EditText etDept = dialogView.findViewById(R.id.etStudentDept);
        dialogImageView = dialogView.findViewById(R.id.ivStudentImage);
        Button btnPickImage = dialogView.findViewById(R.id.btnPickStudentImage);
        Button btnAdd = dialogView.findViewById(R.id.btnAddStudent);

        // Set department (uneditable, fixed)
        etDept.setText(selectedDepartment);
        etDept.setEnabled(false);

        btnPickImage.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        btnAdd.setOnClickListener(view -> {
            String name = etName.getText().toString().trim();
            String roll = etRoll.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || roll.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // First create user in FirebaseAuth for login
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        String uid = authResult.getUser().getUid();
                        if (selectedImageUri != null) {
                            uploadStudentImageAndAdd(name, roll, email, selectedDepartment, uid, dialog);
                        } else {
                            addStudentToFirestore(name, roll, email, selectedDepartment, null, uid, dialog);
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Auth failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    // Upload student image, then add Firestore entry under departments AND /users for login!
    private void uploadStudentImageAndAdd(String name, String roll, String email, String dept, String uid, AlertDialog dialog) {
        String imageName = email.replace("@", "").replace(".", "") + "_" + System.currentTimeMillis();
        StorageReference imageRef = storage.getReference()
                .child("student_images/" + dept + "/" + imageName + ".jpg");
        imageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot ->
                        imageRef.getDownloadUrl()
                                .addOnSuccessListener(uri -> {
                                    String imageUrl = uri.toString();
                                    addStudentToFirestore(name, roll, email, dept, imageUrl, uid, dialog);
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Image URL fetch failed", Toast.LENGTH_SHORT).show())
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show());
    }

    // Store new student in Firestore: under departments and also in /users for auth
    private void addStudentToFirestore(String name, String roll, String email, String dept, String imageUrl, String uid, AlertDialog dialog) {
        Map<String, Object> student = new HashMap<>();
        student.put("name", name);
        student.put("rollNumber", roll);
        student.put("email", email);
        student.put("department", dept);
        student.put("uid", uid);
        if (imageUrl != null) student.put("imageUrl", imageUrl);

        // Save under /departments/{dept}/students/{uid}
        db.collection("departments")
                .document(dept)
                .collection("students")
                .document(uid)
                .set(student)
                .addOnSuccessListener(d -> {
                    // Also save under /users/{uid} for profile lookup if needed elsewhere
                    db.collection("users")
                            .document(uid)
                            .set(student)
                            .addOnSuccessListener(x -> {
                                Toast.makeText(this, "Student added!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                selectedImageUri = null;
                                loadStudentsFromFirestore();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show());
    }

    // Load students from correct subcollection
    private void loadStudentsFromFirestore() {
        db.collection("departments")
                .document(selectedDepartment)
                .collection("students")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        studentList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Student student = document.toObject(Student.class);
                            student.setDocumentId(document.getId());
                            studentList.add(student);
                        }
                        if (studentAdapter == null) {
                            studentAdapter = new StudentAdapter(studentList, new StudentAdapter.OnStudentActionListener() {
                                @Override
                                public void onView(Student student) {
                                    Toast.makeText(StudentsManagementActivity.this, "View: " + student.getName(), Toast.LENGTH_SHORT).show();
                                    // You could show a dialog here with student details or image
                                }
                                @Override
                                public void onRemove(Student student) {
                                    db.collection("departments")
                                            .document(selectedDepartment)
                                            .collection("students")
                                            .document(student.getDocumentId())
                                            .delete()
                                            .addOnSuccessListener(aVoid -> {
                                                db.collection("users").document(student.getDocumentId()).delete();
                                                Toast.makeText(StudentsManagementActivity.this, "Student removed!", Toast.LENGTH_SHORT).show();
                                                loadStudentsFromFirestore();
                                            })
                                            .addOnFailureListener(e ->
                                                    Toast.makeText(StudentsManagementActivity.this, "Remove failed", Toast.LENGTH_SHORT).show());
                                }
                            }, selectedDepartment);
                            recyclerView.setAdapter(studentAdapter);
                        } else {
                            studentAdapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(this, "Failed to load students", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}