package com.example.library.admin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.admin.models.Department;

import java.util.List;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.DepartmentViewHolder> {

    private final List<Department> departmentList;
    private final OnDepartmentClickListener listener;

    public interface OnDepartmentClickListener {
        void onClick(Department department);
    }

    public DepartmentAdapter(List<Department> departmentList, OnDepartmentClickListener listener) {
        this.departmentList = departmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DepartmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_department_card, parent, false);
        return new DepartmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DepartmentViewHolder holder, int position) {
        Department dept = departmentList.get(position);

        // Set emoji (icon), name, and full description or code
        holder.tvDepartmentIcon.setText(dept.getEmoji() != null ? dept.getEmoji() : "🏫");
        holder.tvDepartmentName.setText(dept.getName() != null ? dept.getName() : "");
        holder.tvDepartmentFullText.setText(dept.getCode() != null ? dept.getCode() : "");

        // Optional: You can set a more user-friendly full text if you want
        // holder.tvDepartmentFullText.setText(dept.getFullText());

        // Click on the whole card (better UX than just a button)
        holder.itemView.setOnClickListener(v -> listener.onClick(dept));

        // Optionally handle arrow click as well (if you want)
        holder.ivArrow.setOnClickListener(v -> listener.onClick(dept));
    }

    @Override
    public int getItemCount() {
        return departmentList.size();
    }

    public static class DepartmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvDepartmentIcon, tvDepartmentName, tvDepartmentFullText;
        ImageView ivArrow;

        public DepartmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDepartmentIcon = itemView.findViewById(R.id.tvDepartmentIcon);
            tvDepartmentName = itemView.findViewById(R.id.tvDepartmentName);
            tvDepartmentFullText = itemView.findViewById(R.id.tvDepartmentFullText);
            ivArrow = itemView.findViewById(R.id.ivArrow);
        }
    }
}