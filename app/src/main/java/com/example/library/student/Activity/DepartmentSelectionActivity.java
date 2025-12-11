package com.example.library.student.Activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.library.R;
import com.example.library.student.adapters.DepartmentAdapter;
import com.example.library.student.models.Department;
import java.util.ArrayList;
import java.util.List;

public class DepartmentSelectionActivity extends AppCompatActivity {

    private RecyclerView rvDepartments;
    private DepartmentAdapter adapter;
    private List<Department> departmentList = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_department_selection2);

        rvDepartments = findViewById(R.id.rvDepartments);
        rvDepartments.setLayoutManager(new LinearLayoutManager(this));

        adapter = new DepartmentAdapter(departmentList, dept -> {
            // Pass department name to BooksListActivity
            Intent i = new Intent(this, BooksListActivity.class);
            i.putExtra("DEPARTMENT_NAME", dept.getName());
            startActivity(i);
        });
        rvDepartments.setAdapter(adapter);

        loadDepartments();
    }

    private void loadDepartments() {
        departmentList.clear();
        departmentList.add(new Department("CSE"));
        departmentList.add(new Department("IT"));
        departmentList.add(new Department("ECE"));
        departmentList.add(new Department("EEE"));
        departmentList.add(new Department("MECH"));
        departmentList.add(new Department("CIVIL"));
        departmentList.add(new Department("AIDS"));
        adapter.notifyDataSetChanged();
    }
}