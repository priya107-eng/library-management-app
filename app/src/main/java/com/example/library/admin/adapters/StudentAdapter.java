package com.example.library.admin.adapters;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.admin.models.Student;
import com.example.library.admin.activities.StudentActivityDetailsActivity;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private final List<Student> studentList;
    private final OnStudentActionListener listener;
    private final String selectedDepartment;

    public interface OnStudentActionListener {
        void onView(Student student);
        void onRemove(Student student);
    }

    public StudentAdapter(List<Student> studentList, OnStudentActionListener listener, String selectedDepartment) {
        this.studentList = studentList;
        this.listener = listener;
        this.selectedDepartment = selectedDepartment;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_card, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);

        holder.tvStudentName.setText(!TextUtils.isEmpty(student.getName()) ? student.getName() : "Unnamed");
        holder.tvStudentRoll.setText(!TextUtils.isEmpty(student.getRollNumber()) ? "Roll No: " + student.getRollNumber() : "Roll No:");
        holder.tvStudentEmail.setText(!TextUtils.isEmpty(student.getEmail()) ? student.getEmail() : "");

        // Bind books issued and booked counts
        holder.tvBooksIssuedCount.setText("Books Issued: " + student.getBooksIssuedCount());
        holder.tvBooksBookedCount.setText("Books Booked: " + student.getBooksBookedCount());

        // Load profile image (or show fallback)
        if (!TextUtils.isEmpty(student.getImageUrl())) {
            Glide.with(holder.ivStudentImage.getContext())
                    .load(student.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(holder.ivStudentImage);
        } else {
            holder.ivStudentImage.setImageResource(R.drawable.ic_launcher_foreground);
        }

        holder.btnViewDetails.setOnClickListener(v -> {
            Context context = holder.itemView.getContext();
            Intent intent = new Intent(context, StudentActivityDetailsActivity.class);
            intent.putExtra("STUDENT_NAME", student.getName());
            intent.putExtra("ROLL_NUMBER", student.getRollNumber());
            intent.putExtra("DEPARTMENT", student.getDepartment());
            intent.putExtra("EMAIL", student.getEmail());
            intent.putExtra("IMAGE_URL", student.getImageUrl());
            intent.putExtra("DOCUMENT_ID", student.getDocumentId());
            intent.putExtra("SELECTED_DEPARTMENT", selectedDepartment);
            // Pass the real issued/booked counts
            intent.putExtra("BOOKS_ISSUED_COUNT", student.getBooksIssuedCount());
            intent.putExtra("BOOKS_BOOKED_COUNT", student.getBooksBookedCount());
            context.startActivity(intent);
        });

        holder.btnRemove.setOnClickListener(v -> listener.onRemove(student));
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvStudentRoll, tvStudentEmail;
        TextView tvBooksIssuedCount, tvBooksBookedCount;
        ImageView ivStudentImage;
        Button btnViewDetails, btnRemove;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentRoll = itemView.findViewById(R.id.tvStudentRoll);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            ivStudentImage = itemView.findViewById(R.id.ivStudentImage);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
            btnRemove = itemView.findViewById(R.id.btnRemove);
            tvBooksIssuedCount = itemView.findViewById(R.id.tvBooksIssuedCount);
            tvBooksBookedCount = itemView.findViewById(R.id.tvBooksBookedCount);
        }
    }
}