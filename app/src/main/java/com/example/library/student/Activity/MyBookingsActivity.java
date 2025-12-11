package com.example.library.student.Activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.BookingsAdapter;
import com.example.library.student.models.Booking;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    private TextView tvNoBookings;
    private RecyclerView rvBookings;
    private final List<Booking> bookings = new ArrayList<>();
    private BookingsAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        Toolbar toolbar = findViewById(R.id.toolbarMyBookings);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("My Bookings");
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        rvBookings = findViewById(R.id.rvBookings);
        tvNoBookings = findViewById(R.id.tvNoBookings);

        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingsAdapter(bookings, new BookingsAdapter.OnBookingActionListener() {
            @Override
            public void onCancelBooking(Booking booking, int position) {
                showCancelDialog(booking, position);
            }
            @Override
            public void onViewBooking(Booking booking, int position) {
                // Optionally show more booking details here
            }
        });
        rvBookings.setAdapter(adapter);

        loadMyBookings();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // Standard and error-free
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadMyBookings() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        String studentUid = (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;
        if (studentUid == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            bookings.clear();
            adapter.notifyDataSetChanged();
            tvNoBookings.setVisibility(View.VISIBLE);
            return;
        }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("reservations")
                .whereEqualTo("studentUid", studentUid)
                .get()
                .addOnSuccessListener(query -> {
                    bookings.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Booking booking = doc.toObject(Booking.class);
                        booking.setDocumentId(doc.getId());
                        // Compatibility for both possible department field names
                        if (booking.getDepartment() == null || booking.getDepartment().isEmpty()) {
                            String dep = doc.getString("studentDepartment");
                            booking.setDepartment(dep);
                        }
                        bookings.add(booking);
                    }
                    adapter.notifyDataSetChanged();
                    tvNoBookings.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load bookings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    bookings.clear();
                    adapter.notifyDataSetChanged();
                    tvNoBookings.setVisibility(View.VISIBLE);
                });
    }

    private void showCancelDialog(Booking booking, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Yes", (dialog, which) -> cancelBooking(booking, position))
                .setNegativeButton("No", null)
                .show();
    }

    private void cancelBooking(Booking booking, int position) {
        String docId = booking.getDocumentId();
        String bookId = booking.getBookId();
        String department = booking.getDepartment();

        if (docId == null || docId.isEmpty()) {
            Toast.makeText(this, "Cancel failed: missing booking ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("reservations")
                .document(docId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Booking cancelled.", Toast.LENGTH_SHORT).show();
                    bookings.remove(position);
                    adapter.notifyItemRemoved(position);
                    tvNoBookings.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
                    updateBookStock(db, bookId, department);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to cancel: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateBookStock(FirebaseFirestore db, String bookId, String department) {
        if (bookId == null || bookId.isEmpty()) return;
        DocumentReference bookRef;
        if (department != null && !department.isEmpty()) {
            bookRef = db.collection("departments").document(department)
                    .collection("books").document(bookId);
        } else {
            bookRef = db.collection("books").document(bookId);
        }
        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(bookRef);
            Long currentCount = snapshot.getLong("count");
            int newCount = (currentCount != null) ? currentCount.intValue() + 1 : 1;
            transaction.update(bookRef, "count", newCount);
            return null;
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Could not update stock: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}