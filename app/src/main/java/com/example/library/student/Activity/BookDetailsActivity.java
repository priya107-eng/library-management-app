package com.example.library.student.Activity;

import android.os.Bundle;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.library.R;
import com.example.library.student.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

public class BookDetailsActivity extends AppCompatActivity {

    private TextView tvBookTitle, tvBookAuthor, tvBookDept, tvBookId, tvBookCount;
    private Button btnBookNow;
    private Book book;
    private String department;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_details);

        tvBookTitle = findViewById(R.id.tvBookTitle);
        tvBookAuthor = findViewById(R.id.tvBookAuthor);
        tvBookDept = findViewById(R.id.tvBookDept);
        tvBookId = findViewById(R.id.tvBookId);
        tvBookCount = findViewById(R.id.tvBookCount);
        btnBookNow = findViewById(R.id.btnBookNow);

        // Retrieve Book object and department passed via Intent
        book = (Book) getIntent().getSerializableExtra("BOOK");
        department = getIntent().getStringExtra("DEPARTMENT_NAME");

        if (book == null) {
            Toast.makeText(this, "Book data missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvBookTitle.setText(book.getTitle());
        tvBookAuthor.setText("Author: " + book.getAuthor());
        tvBookDept.setText("Department: " + book.getDepartment());
        tvBookId.setText("Book ID: " + book.getDocumentId());
        tvBookCount.setText("In stock: " + book.getCount());

        // Disable "Book Now" if out of stock
        if (book.getCount() <= 0) {
            btnBookNow.setEnabled(false);
            btnBookNow.setText("Out of Stock");
        } else {
            btnBookNow.setEnabled(true);
            btnBookNow.setText("Book Now");
        }

        btnBookNow.setOnClickListener(v -> bookNow());
    }

    private void bookNow() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in!", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String studentUid = auth.getCurrentUser().getUid();
        String reservationId = studentUid + "_" + book.getDocumentId();

        // Get reference to the specific book document (adjust path if department-scoped!)
        DocumentReference bookRef = db.collection("books").document(book.getDocumentId());

        // Use a transaction to atomically check/decrement stock and create reservation
        db.runTransaction(transaction -> {
            DocumentSnapshot bookSnapshot = transaction.get(bookRef);
            Long currentCount = bookSnapshot.getLong("count");
            if (currentCount != null && currentCount > 0) {
                transaction.update(bookRef, "count", currentCount - 1);

                // Prepare reservation object
                Reservation reservation = new Reservation(
                        studentUid,
                        book.getDocumentId(),
                        department != null ? department : book.getDepartment(),
                        book.getTitle(),
                        book.getAuthor(),
                        "pending"
                );

                // Save reservation (use set with merge if using custom IDs)
                DocumentReference resRef = db.collection("reservations").document(reservationId);
                transaction.set(resRef, reservation);
                return true;
            } else {
                return false;
            }
        }).addOnSuccessListener(success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(BookDetailsActivity.this, "Book reserved! Wait for admin approval.", Toast.LENGTH_SHORT).show();
                btnBookNow.setEnabled(false);
                btnBookNow.setText("Reserved");
            } else {
                Toast.makeText(BookDetailsActivity.this, "No copies available!", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(BookDetailsActivity.this, "Booking failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    // Reservation model (include if not global)
    public static class Reservation {
        public String studentUid;
        public String bookId;
        public String department;
        public String title;
        public String author;
        public String status;

        public Reservation() {}

        public Reservation(String studentUid, String bookId, String department, String title, String author, String status) {
            this.studentUid = studentUid;
            this.bookId = bookId;
            this.department = department;
            this.title = title;
            this.author = author;
            this.status = status;
        }
    }
}