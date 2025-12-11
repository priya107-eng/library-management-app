package com.example.library.admin.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.library.R;
import com.example.library.admin.adapters.ReservationAdapter;
import com.example.library.admin.models.Reservation;
import com.google.firebase.firestore.*;
import java.util.*;

public class BookReservationManagementActivity extends AppCompatActivity {

    private static final String TAG = "BookReservationMgmt";
    private RecyclerView recyclerView;
    private ReservationAdapter adapter;
    private final List<Reservation> reservationList = new ArrayList<>();
    private FirebaseFirestore db;
    private String selectedDepartment = null;
    private TextView textBookingCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_reservation_management);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerViewReservations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        textBookingCount = findViewById(R.id.textBookingCount);

        adapter = new ReservationAdapter(reservationList, new ReservationAdapter.OnReservationActionListener() {
            @Override
            public void onApprove(Reservation reservation) {
                updateReservationStatus(reservation, "Approved");
            }

            @Override
            public void onReject(Reservation reservation) {
                updateReservationStatus(reservation, "Rejected");
            }

            @Override
            public void onDelete(Reservation reservation) {
                deleteReservation(reservation);
            }
        });
        recyclerView.setAdapter(adapter);

        // Get department from intent
        selectedDepartment = getIntent().getStringExtra("DEPARTMENT_NAME");
        Log.d(TAG, "Selected department: " + selectedDepartment);

        if (selectedDepartment == null || selectedDepartment.isEmpty()) {
            Toast.makeText(this, "Loading all reservations...", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Loading reservations for: " + selectedDepartment, Toast.LENGTH_SHORT).show();
        }

        loadReservationsFromFirestore();
    }

    /** Loads reservations from Firestore using correct field names */
    private void loadReservationsFromFirestore() {
        CollectionReference ref = db.collection("reservations");
        Query query;

        // ✅ CRITICAL FIX: Use "studentDepartment" instead of "department"
        if (selectedDepartment != null && !selectedDepartment.isEmpty()) {
            Log.d(TAG, "Querying reservations for studentDepartment: " + selectedDepartment);
            query = ref.whereEqualTo("studentDepartment", selectedDepartment)
                    .whereEqualTo("status", "Pending"); // Only show pending reservations
        } else {
            Log.d(TAG, "Querying all pending reservations");
            query = ref.whereEqualTo("status", "Pending"); // Only show pending reservations
        }

        query.orderBy("timestamp", Query.Direction.DESCENDING) // Show newest first
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        reservationList.clear();
                        Log.d(TAG, "Found " + task.getResult().size() + " documents");

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                // Parse reservation with enhanced field mapping
                                Reservation reservation = parseReservationFromDoc(document);
                                if (reservation != null) {
                                    reservationList.add(reservation);
                                    Log.d(TAG, "Added reservation: " + reservation.getBookTitle() +
                                            " - " + reservation.getStudentDepartment());
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing reservation: " + document.getId(), e);
                            }
                        }

                        adapter.notifyDataSetChanged();
                        updateBookingCount();

                        if (reservationList.isEmpty()) {
                            String msg = (selectedDepartment != null)
                                    ? "No pending reservations found for " + selectedDepartment
                                    : "No pending reservations found";
                            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Loaded " + reservationList.size() + " reservations", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Failed to load reservations", task.getException());
                        Toast.makeText(this, "Failed to load reservations: " +
                                        (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    /** Enhanced reservation parsing with field compatibility */
    private Reservation parseReservationFromDoc(QueryDocumentSnapshot document) {
        try {
            Reservation reservation = new Reservation();
            reservation.setReservationId(document.getId());

            // Handle both field name variations
            reservation.setBookId(document.getString("bookId"));

            // Book title (bookTitle or title)
            String bookTitle = document.getString("bookTitle");
            if (bookTitle == null || bookTitle.trim().isEmpty()) {
                bookTitle = document.getString("title");
            }
            reservation.setBookTitle(bookTitle);

            reservation.setAuthor(document.getString("author"));

            // Student department (studentDepartment or department)
            String studentDepartment = document.getString("studentDepartment");
            if (studentDepartment == null || studentDepartment.trim().isEmpty()) {
                studentDepartment = document.getString("department");
            }
            reservation.setStudentDepartment(studentDepartment);

            reservation.setStudentUid(document.getString("studentUid"));

            // Student name (studentName or borrowerName)
            String studentName = document.getString("studentName");
            if (studentName == null || studentName.trim().isEmpty()) {
                studentName = document.getString("borrowerName");
            }
            reservation.setStudentName(studentName);

            reservation.setStatus(document.getString("status"));
            reservation.setRequestedDate(document.getString("requestedDate"));

            // Handle timestamp
            Long timestamp = document.getLong("timestamp");
            if (timestamp != null) {
                reservation.setTimestamp(timestamp);
            }

            return reservation;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing reservation document", e);
            return null;
        }
    }

    /** Update booking count display */
    private void updateBookingCount() {
        if (textBookingCount != null) {
            String countText = "Total Bookings: " + reservationList.size();
            if (selectedDepartment != null && !selectedDepartment.isEmpty()) {
                countText += " (" + selectedDepartment + ")";
            }
            textBookingCount.setText(countText);
        }
    }

    /** Update reservation status in Firestore */
    private void updateReservationStatus(Reservation reservation, String newStatus) {
        String reservationId = reservation.getReservationId();
        if (reservationId == null || reservationId.trim().isEmpty()) {
            Toast.makeText(this, "Invalid reservation ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Updating reservation " + reservationId + " to status: " + newStatus);

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);
        updates.put("lastUpdated", System.currentTimeMillis());

        db.collection("reservations")
                .document(reservationId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Status updated to: " + newStatus, Toast.LENGTH_SHORT).show();

                    // If approving/rejecting, also increment/restore book count
                    if ("Approved".equals(newStatus) || "Rejected".equals(newStatus)) {
                        handleBookCountUpdate(reservation, newStatus);
                    }

                    loadReservationsFromFirestore(); // Refresh list
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update reservation status", e);
                    Toast.makeText(this, "Failed to update status: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    /** Handle book count updates when approving/rejecting reservations */
    private void handleBookCountUpdate(Reservation reservation, String status) {
        String bookId = reservation.getBookId();
        if (bookId == null || bookId.trim().isEmpty()) {
            Log.w(TAG, "No book ID found for reservation");
            return;
        }

        if ("Rejected".equals(status)) {
            // If rejected, restore the book count (increment by 1)
            db.collection("books").document(bookId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Long currentCount = documentSnapshot.getLong("count");
                            if (currentCount != null) {
                                db.collection("books").document(bookId)
                                        .update("count", currentCount + 1);
                            }
                        }
                    });
        }
        // Note: For "Approved", the count was already decremented during booking
    }

    /** Delete reservation from Firestore */
    private void deleteReservation(Reservation reservation) {
        String reservationId = reservation.getReservationId();
        if (reservationId == null || reservationId.trim().isEmpty()) {
            Toast.makeText(this, "Invalid reservation ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Deleting reservation: " + reservationId);

        db.collection("reservations")
                .document(reservationId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Reservation deleted!", Toast.LENGTH_SHORT).show();

                    // Restore book count when deleting
                    handleBookCountUpdate(reservation, "Rejected");

                    loadReservationsFromFirestore(); // Refresh list
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to delete reservation", e);
                    Toast.makeText(this, "Failed to delete reservation: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when activity becomes visible
        loadReservationsFromFirestore();
    }
}