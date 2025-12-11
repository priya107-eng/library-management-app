package com.example.library.student.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.library.R;
import com.example.library.student.models.Department;
import java.util.ArrayList;
import java.util.List;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.DepartmentViewHolder> {

    private final List<Department> departmentList;
    private final OnDepartmentClickListener listener;

    public interface OnDepartmentClickListener {
        void onDepartmentClick(Department department);
    }

    public DepartmentAdapter(List<Department> departmentList, OnDepartmentClickListener listener) {
        this.departmentList = (departmentList != null) ? departmentList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public DepartmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_department_card2, parent, false); // Use your custom layout here
        return new DepartmentViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DepartmentViewHolder holder, int position) {
        Department dept = departmentList.get(position);
        holder.tvDepartmentName.setText(dept != null && dept.getName() != null ? dept.getName() : "Department");
        holder.btnSelectDept.setOnClickListener(v -> {
            if (listener != null && dept != null)
                listener.onDepartmentClick(dept);
        });
    }

    @Override
    public int getItemCount() {
        return (departmentList != null) ? departmentList.size() : 0;
    }

    public static class DepartmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvDepartmentName;
        Button btnSelectDept;

        public DepartmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDepartmentName = itemView.findViewById(R.id.tvDepartmentName);
            btnSelectDept = itemView.findViewById(R.id.btnSelectDept);
        }
    }
}