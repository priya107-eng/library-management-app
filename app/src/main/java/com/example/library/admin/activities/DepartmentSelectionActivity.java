package com.example.library.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.library.R;
import com.example.library.admin.adapters.DepartmentAdapter;
import com.example.library.admin.models.Department;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class DepartmentSelectionActivity extends AppCompatActivity {
    private RecyclerView recyclerViewDepartments;
    private DepartmentAdapter departmentAdapter;
    private final List<Department> departmentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_department_selection);

        recyclerViewDepartments = findViewById(R.id.recyclerViewDepartments);
        recyclerViewDepartments.setLayoutManager(new LinearLayoutManager(this));

        // Uncomment one mode depending on your UI setup
        // For Firebase departments:
        // showDynamicDepartments();

        // For static department buttons:
        setupDepartmentButtons();
    }

    // DYNAMIC: Show department list from Firebase using RecyclerView
    private void showDynamicDepartments() {
        findViewById(R.id.containerDepartments).setVisibility(View.GONE);
        recyclerViewDepartments.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance().collection("departments")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    departmentList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Department department = doc.toObject(Department.class);
                        departmentList.add(department);
                    }
                    if (departmentAdapter == null) {
                        departmentAdapter = new DepartmentAdapter(departmentList, this::openDepartmentScreen);
                        recyclerViewDepartments.setAdapter(departmentAdapter);
                    } else {
                        departmentAdapter.notifyDataSetChanged();
                    }
                });
    }

    // STATIC: Set up department selection via buttons
    private void setupDepartmentButtons() {
        findViewById(R.id.containerDepartments).setVisibility(View.VISIBLE);
        recyclerViewDepartments.setVisibility(View.GONE);

        Button btnCSE = findViewById(R.id.btnCSE);
        Button btnIT = findViewById(R.id.btnIT);
        Button btnAIDS = findViewById(R.id.btnAIDS);
        Button btnEEE = findViewById(R.id.btnEEE);
        Button btnECE = findViewById(R.id.btnECE);
        Button btnMECH = findViewById(R.id.btnMECH);
        Button btnCIVIL = findViewById(R.id.btnCIVIL);

        btnCSE.setOnClickListener(v -> openDepartmentScreen("CSE"));
        btnIT.setOnClickListener(v -> openDepartmentScreen("IT"));
        btnAIDS.setOnClickListener(v -> openDepartmentScreen("AIDS"));
        btnEEE.setOnClickListener(v -> openDepartmentScreen("EEE"));
        btnECE.setOnClickListener(v -> openDepartmentScreen("ECE"));
        btnMECH.setOnClickListener(v -> openDepartmentScreen("MECH"));
        btnCIVIL.setOnClickListener(v -> openDepartmentScreen("CIVIL"));
    }

    // For dynamic (Firebase) departments
    private void openDepartmentScreen(Department department) {
        Intent intent = new Intent(this, StudentsManagementActivity.class);
        // If department.getCode() exists use code, otherwise use name
        intent.putExtra("DEPARTMENT_NAME", department.getCode() != null ? department.getCode() : department.getName());
        startActivity(intent);
    }

    // For static department buttons
    private void openDepartmentScreen(String departmentCode) {
        Intent intent = new Intent(this, StudentsManagementActivity.class);
        intent.putExtra("DEPARTMENT_NAME", departmentCode);
        startActivity(intent);
    }
}