package com.example.library.student.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.BookingsAdapter;
import com.example.library.student.models.Booking;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class LendBorrowFragment extends Fragment {

    private static final String TAG = "LendBorrowFragment";
    private RecyclerView rvLendBorrow;
    private BookingsAdapter adapter;
    private TextView tvNoLendBorrow;
    private final List<Booking> bookingList = new ArrayList<>();
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "LendBorrowFragment created");
        View view = inflater.inflate(R.layout.fragment_lend_borrow, container, false);

        rvLendBorrow = view.findViewById(R.id.rvLendBorrow);
        tvNoLendBorrow = view.findViewById(R.id.tvNoLendBorrow);

        rvLendBorrow.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize adapter with action listener
        adapter = new BookingsAdapter(bookingList, new BookingsAdapter.OnBookingActionListener() {
            @Override
            public void onCancelBooking(Booking booking, int position) {
                cancelBooking(booking, position);
            }

            @Override
            public void onViewBooking(Booking booking, int position) {
                // Optional: Handle viewing booking details
                showBookingDetails(booking);
            }
        });
        rvLendBorrow.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadBookingsFromFirestore();

        return view;
    }

    private void loadBookingsFromFirestore() {
        String uid = getCurrentUserId();
        if (uid == null) {
            showToast("You must be logged in to view bookings.");
            bookingList.clear();
            adapter.notifyDataSetChanged();
            updateEmptyState();
            return;
        }

        Log.d(TAG, "Loading reservations for user: " + uid);

        // Query the correct collection name: "reservations"
        db.collection("reservations")
                .whereEqualTo("studentUid", uid)
                .orderBy("timestamp", Query.Direction.DESCENDING) // Show newest first
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking booking = parseBookingFromDoc(doc);
                        if (booking != null) {
                            bookingList.add(booking);
                            Log.d(TAG, "Added booking: " + booking.getTitle() + " - " + booking.getStatus());
                        }
                    }
                    Log.d(TAG, "Total bookings loaded: " + bookingList.size());
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load bookings", e);
                    showToast("Failed to load bookings: " + e.getMessage());
                    bookingList.clear();
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                });
    }

    /** Parse booking from Firestore document with better field handling */
    private Booking parseBookingFromDoc(QueryDocumentSnapshot doc) {
        try {
            // Create new booking object
            Booking booking = new Booking();
            booking.setDocumentId(doc.getId());

            // Map fields using both old and new field names for compatibility
            booking.setBookId(doc.getString("bookId"));

            // Handle title field (bookTitle or title)
            String title = doc.getString("bookTitle");
            if (title == null || title.trim().isEmpty()) {
                title = doc.getString("title");
            }
            booking.setBookTitle(title);

            booking.setAuthor(doc.getString("author"));

            // Handle department field (studentDepartment or department)
            String department = doc.getString("studentDepartment");
            if (department == null || department.trim().isEmpty()) {
                department = doc.getString("department");
            }
            booking.setStudentDepartment(department);

            booking.setStudentUid(doc.getString("studentUid"));

            // Handle student name
            String studentName = doc.getString("studentName");
            if (studentName == null || studentName.trim().isEmpty()) {
                studentName = doc.getString("borrowerName");
            }
            booking.setStudentName(studentName);

            booking.setStatus(doc.getString("status"));
            booking.setRequestedDate(doc.getString("requestedDate"));
            booking.setStartDate(doc.getString("startDate"));
            booking.setDueDate(doc.getString("dueDate"));
            booking.setBorrowerEmail(doc.getString("borrowerEmail"));
            booking.setBorrowerRoll(doc.getString("borrowerRoll"));

            // Handle timestamp
            Long timestamp = doc.getLong("timestamp");
            if (timestamp != null) {
                booking.setTimestamp(timestamp);
            }

            Log.d(TAG, "Parsed booking: " + title + " - " + department + " - " + booking.getStatus());
            return booking;

        } catch (Exception e) {
            Log.e(TAG, "Error parsing booking document: " + doc.getId(), e);
            return null;
        }
    }

    /** Cancel a booking/reservation */
    private void cancelBooking(Booking booking, int position) {
        if (!booking.isPending()) {
            showToast("Only pending bookings can be cancelled");
            return;
        }

        String bookingId = booking.getDocumentId();
        if (bookingId == null || bookingId.trim().isEmpty()) {
            showToast("Invalid booking ID");
            return;
        }

        // Update status to "Cancelled" in Firestore
        db.collection("reservations")
                .document(bookingId)
                .update("status", "Cancelled")
                .addOnSuccessListener(aVoid -> {
                    // Update local list
                    booking.setStatus("Cancelled");
                    adapter.notifyItemChanged(position);
                    showToast("Booking cancelled successfully");
                    Log.d(TAG, "Booking cancelled: " + bookingId);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to cancel booking: " + bookingId, e);
                    showToast("Failed to cancel booking");
                });
    }

    /** Show booking details (optional feature) */
    private void showBookingDetails(Booking booking) {
        String details = "Book: " + booking.getTitle() +
                "\nStatus: " + booking.getStatus() +
                "\nDepartment: " + booking.getDepartment() +
                "\nRequested: " + booking.getRequestedDate();

        showToast(details);
        // You can replace this with a proper dialog or details activity
    }

    /** Update empty state visibility */
    private void updateEmptyState() {
        if (tvNoLendBorrow != null) {
            tvNoLendBorrow.setVisibility(bookingList.isEmpty() ? View.VISIBLE : View.GONE);
            rvLendBorrow.setVisibility(bookingList.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    /** Get current user ID safely */
    private String getCurrentUserId() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        return (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;
    }

    /** Utility method for safe toast */
    private void showToast(String msg) {
        if (getContext() != null && isAdded()) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }

    /** Refresh bookings when fragment becomes visible */
    @Override
    public void onResume() {
        super.onResume();
        if (isAdded()) {
            loadBookingsFromFirestore();
        }
    }
}