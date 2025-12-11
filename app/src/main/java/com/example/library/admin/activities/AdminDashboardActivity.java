package com.example.library.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.library.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tvWelcome, tvBookCount, tvStudentCount, tvReservationCount;
    private Button btnSelectDepartment, btnManageBooks, btnManageStudents, btnManageReservations;
    private String selectedDepartment = null;
    private LinearLayout llDeptBookingCounts;
    private final String[] departments = {"CSE", "IT", "AIDS", "EEE", "ECE", "MECH", "CIVIL"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        btnSelectDepartment = findViewById(R.id.btnSelectDepartment);
        btnManageBooks = findViewById(R.id.btnManageBooks);
        btnManageStudents = findViewById(R.id.btnManageStudents);
        btnManageReservations = findViewById(R.id.btnManageReservations);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvBookCount = findViewById(R.id.tvBookCount);
        tvStudentCount = findViewById(R.id.tvStudentCount);
        tvReservationCount = findViewById(R.id.tvReservationCount);
        llDeptBookingCounts = findViewById(R.id.llDeptBookingCounts);

        btnSelectDepartment.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Select Department")
                    .setItems(departments, (dialog, which) -> {
                        selectedDepartment = departments[which];
                        btnSelectDepartment.setText("Department: " + selectedDepartment);
                        updateCounts();
                    }).show();
        });

        btnManageBooks.setOnClickListener(v -> openIfDeptSelected(BooksManagementActivity.class));
        btnManageStudents.setOnClickListener(v -> openIfDeptSelected(StudentsManagementActivity.class));
        btnManageReservations.setOnClickListener(v -> openIfDeptSelected(BookReservationManagementActivity.class));

        // Default counts
        tvBookCount.setText("-");
        tvStudentCount.setText("-");
        tvReservationCount.setText("-");

        // Show all department booking counts at bottom
        loadDepartmentBookingCounts();
    }

    private void openIfDeptSelected(Class<?> cls) {
        if (selectedDepartment == null) {
            Toast.makeText(this, "Department not selected!", Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(this, cls);
            intent.putExtra("DEPARTMENT_NAME", selectedDepartment);
            startActivity(intent);
        }
    }

    // Update selected-department-specific counts
    private void updateCounts() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Book count for department
        db.collection("departments")
                .document(selectedDepartment)
                .collection("books")
                .get()
                .addOnSuccessListener(qds -> tvBookCount.setText(String.valueOf(qds.size())))
                .addOnFailureListener(e -> tvBookCount.setText("0"));

        // Student count for department
        db.collection("departments")
                .document(selectedDepartment)
                .collection("students")
                .get()
                .addOnSuccessListener(qds -> tvStudentCount.setText(String.valueOf(qds.size())))
                .addOnFailureListener(e -> tvStudentCount.setText("0"));

        // Reservation count for department (always filter by studentDepartment)
        db.collection("reservations")
                .whereEqualTo("studentDepartment", selectedDepartment)
                .get()
                .addOnSuccessListener(qds -> tvReservationCount.setText(String.valueOf(qds.size())))
                .addOnFailureListener(e -> tvReservationCount.setText("0"));
    }

    // List all departments with their bookings count, always count by studentDepartment!
    private void loadDepartmentBookingCounts() {
        llDeptBookingCounts.removeAllViews();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        for (String dept : departments) {
            db.collection("reservations")
                    .whereEqualTo("studentDepartment", dept)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        int count = querySnapshot.size();
                        TextView tv = new TextView(this);
                        tv.setText(dept + ": " + count + " bookings");
                        tv.setTextSize(16);
                        tv.setPadding(10, 12, 10, 8);
                        llDeptBookingCounts.addView(tv);
                    })
                    .addOnFailureListener(e -> {
                        TextView tv = new TextView(this);
                        tv.setText(dept + ": 0 bookings");
                        tv.setTextSize(16);
                        tv.setPadding(10, 12, 10, 8);
                        llDeptBookingCounts.addView(tv);
                    });
        }
    }
}