package com.example.library.student.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.student.models.Booking;

import java.util.ArrayList;
import java.util.List;

public class BookingsAdapter extends RecyclerView.Adapter<BookingsAdapter.BookingViewHolder> {

    private final List<Booking> bookings;
    private final OnBookingActionListener actionListener;

    public interface OnBookingActionListener {
        void onCancelBooking(Booking booking, int position);
        void onViewBooking(Booking booking, int position); // Optional for viewing details
    }

    public BookingsAdapter(List<Booking> bookings, OnBookingActionListener actionListener) {
        this.bookings = bookings != null ? bookings : new ArrayList<>();
        this.actionListener = actionListener;
    }
    public BookingsAdapter(List<Booking> bookings) {
        this(bookings, null);
    }

    public void setBookings(List<Booking> newBookings) {
        this.bookings.clear();
        if (newBookings != null) this.bookings.addAll(newBookings);
        notifyDataSetChanged();
    }

    public void addBooking(Booking booking) {
        if (booking != null) {
            this.bookings.add(booking);
            notifyItemInserted(this.bookings.size() - 1);
        }
    }
    public void removeBooking(int position) {
        if (position >= 0 && position < this.bookings.size()) {
            this.bookings.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lend_borrow, parent, false);
        return new BookingViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);

        // Smart getters, field null safety
        holder.tvBookTitle.setText(notEmpty(booking.getTitle()) ? booking.getTitle() : "Untitled Book");
        holder.tvBorrowerName.setText("Student: " + safeText(booking.getBorrowerName(), "Unknown"));
        holder.tvBorrowerRoll.setText("Roll: " + safeText(booking.getBorrowerRoll(), "N/A"));
        holder.tvBorrowerDepartment.setText("Dept: " + safeText(booking.getDepartment(), "N/A"));
        holder.tvBorrowerEmail.setText("Email: " + safeText(booking.getBorrowerEmail(), "N/A"));

        // Date field logic
        String statusText = safeText(booking.getStatus(), "Unknown");
        String startDate = safeText(booking.getStartDate(), "--");
        String dueDate = safeText(booking.getDueDate(), "--");
        String requestDate = safeText(booking.getRequestedDate(), "--");

        String dateInfo;
        if (!startDate.equals("--") && !dueDate.equals("--")) {
            dateInfo = "Start: " + startDate + " | Due: " + dueDate;
        } else if (!requestDate.equals("--")) {
            dateInfo = "Requested: " + requestDate;
        } else {
            dateInfo = "Date: Not specified";
        }
        holder.tvBorrowDates.setText(dateInfo + " | Status: " + statusText);
        setStatusColor(holder.tvBorrowDates, statusText);

        // Book cover
        if (notEmpty(booking.getBookCoverUrl()) && holder.imgBookCover.getContext() != null) {
            Glide.with(holder.imgBookCover.getContext())
                    .load(booking.getBookCoverUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(holder.imgBookCover);
        } else {
            holder.imgBookCover.setImageResource(R.drawable.ic_book_placeholder);
        }

        // Cancel booking button logic
        if (actionListener != null && holder.btnCancelBooking != null) {
            boolean canCancel = booking.isPending(); // Only allow cancel for pending bookings
            holder.btnCancelBooking.setVisibility(canCancel ? View.VISIBLE : View.GONE);

            if (canCancel) {
                holder.btnCancelBooking.setText("Cancel");
                holder.btnCancelBooking.setEnabled(true);
                holder.btnCancelBooking.setOnClickListener(v -> {
                    int currentPos = holder.getBindingAdapterPosition();
                    if (currentPos != RecyclerView.NO_POSITION) {
                        actionListener.onCancelBooking(booking, currentPos);
                    }
                });
            } else {
                holder.btnCancelBooking.setOnClickListener(null);
            }

            // Optional: Enable click to view booking details
            holder.itemView.setOnClickListener(v -> {
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    actionListener.onViewBooking(booking, currentPos);
                }
            });
        } else if (holder.btnCancelBooking != null) {
            holder.btnCancelBooking.setVisibility(View.GONE);
            holder.btnCancelBooking.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return (bookings != null) ? bookings.size() : 0;
    }

    /** Set text color based on booking status */
    private void setStatusColor(TextView textView, String status) {
        int color;
        switch (status.toLowerCase()) {
            case "pending":
                color = Color.parseColor("#FF9800"); // Orange
                break;
            case "approved":
                color = Color.parseColor("#4CAF50"); // Green
                break;
            case "rejected":
            case "cancelled":
                color = Color.parseColor("#F44336"); // Red
                break;
            case "completed":
                color = Color.parseColor("#2196F3"); // Blue
                break;
            default:
                color = Color.parseColor("#757575"); // Gray
                break;
        }
        textView.setTextColor(color);
    }

    private static String safeText(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value : fallback;
    }

    private static boolean notEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBookCover;
        TextView tvBookTitle, tvBorrowerName, tvBorrowerRoll, tvBorrowerDepartment, tvBorrowerEmail, tvBorrowDates;
        Button btnCancelBooking;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBookCover = itemView.findViewById(R.id.imgBookCover);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBorrowerName = itemView.findViewById(R.id.tvBorrowerName);
            tvBorrowerRoll = itemView.findViewById(R.id.tvBorrowerRoll);
            tvBorrowerDepartment = itemView.findViewById(R.id.tvBorrowerDepartment);
            tvBorrowerEmail = itemView.findViewById(R.id.tvBorrowerEmail);
            tvBorrowDates = itemView.findViewById(R.id.tvBorrowDates);
            btnCancelBooking = itemView.findViewById(R.id.btnCancelBooking);
        }
    }
}