package com.example.library.admin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.library.R;
import com.example.library.admin.models.Reservation;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private final List<Reservation> reservationList;
    private final OnReservationActionListener listener;

    public interface OnReservationActionListener {
        void onApprove(Reservation reservation);
        void onReject(Reservation reservation);
        void onDelete(Reservation reservation);
    }

    public ReservationAdapter(List<Reservation> reservationList, OnReservationActionListener listener) {
        this.reservationList = reservationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reservation_card, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation reservation = reservationList.get(position);

        // --- Book Title Display (FIX ENSURED) ---
        String bookTitle = safeStr(reservation.getBookTitle());
        try {
            holder.tvBookTitle.setText(
                    holder.itemView.getContext().getString(R.string.reservation_book_title_format, bookTitle)
            );
        } catch (Exception e) {
            // fallback if string resource is not defined
            holder.tvBookTitle.setText("Book: " + bookTitle);
        }

        holder.tvRequestedDate.setText(holder.itemView.getContext().getString(
                R.string.reservation_requested_format, safeStr(reservation.getRequestedDate())
        ));

        String status = safeStr(reservation.getStatus());
        holder.tvStatus.setText(status);

        // Status color logic
        if ("Approved".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_dark));
        } else if ("Rejected".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_red_dark));
        } else {
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.darker_gray));
        }

        // Student info loading
        holder.tvStudentName.setText(R.string.student_info_loading);

        String studentUid = reservation.getStudentUid();
        if (studentUid != null && !studentUid.isEmpty()) {
            FirebaseFirestore.getInstance().collection("users")
                    .document(studentUid)
                    .get()
                    .addOnSuccessListener(document -> setStudentDetails(holder, document))
                    .addOnFailureListener(e -> holder.tvStudentName.setText(R.string.student_info_not_found));
        } else {
            holder.tvStudentName.setText(R.string.student_info_not_supplied);
        }

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(reservation));
        holder.btnReject.setOnClickListener(v -> listener.onReject(reservation));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(reservation));
    }

    private void setStudentDetails(ReservationViewHolder holder, DocumentSnapshot document) {
        if (document.exists()) {
            String name = document.getString("name");
            String email = document.getString("email");
            String department = document.getString("department");
            String rollNumber = document.getString("rollNumber");
            String studentInfo = holder.itemView.getContext().getString(
                    R.string.student_info_format,
                    safeStr(name),
                    safeStr(email),
                    safeStr(department),
                    safeStr(rollNumber)
            );
            holder.tvStudentName.setText(studentInfo);
        } else {
            holder.tvStudentName.setText(R.string.student_info_profile_missing);
        }
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    private String safeStr(String str) {
        return str != null ? str : "";
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookTitle, tvStudentName, tvRequestedDate, tvStatus;
        Button btnApprove, btnReject, btnDelete;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvRequestedDate = itemView.findViewById(R.id.tvRequestedDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}