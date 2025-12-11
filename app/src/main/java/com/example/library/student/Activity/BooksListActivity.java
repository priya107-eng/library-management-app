package com.example.library.student.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.BooksAdapter;
import com.example.library.student.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BooksListActivity extends AppCompatActivity {

    private TextView tvDepartmentTitle, tvEmpty;
    private RecyclerView rvBooks;
    private BooksAdapter adapter;
    private final List<Book> bookList = new ArrayList<>();
    private String selectedDept;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_books_list);

        tvDepartmentTitle = findViewById(R.id.tvDepartmentTitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvBooks = findViewById(R.id.rvBooks);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));

        Intent intent = getIntent();
        selectedDept = intent != null ? intent.getStringExtra("DEPARTMENT_NAME") : null;
        if (selectedDept == null) {
            Toast.makeText(this, "No department selected!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDepartmentTitle.setText("Books - " + selectedDept);

        adapter = new BooksAdapter(bookList, new BooksAdapter.OnBookActionListener() {
            @Override
            public void onBookNow(Book book) {
                if (book.getCount() > 0) {
                    bookNow(book);
                } else {
                    Toast.makeText(BooksListActivity.this, "No copies available!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onWishlistClick(Book book, int position) {
                Toast.makeText(
                        BooksListActivity.this,
                        "Wishlist toggled for: " + (book.getTitle() != null ? book.getTitle() : "Book"),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        rvBooks.setAdapter(adapter);

        loadBooks();
    }

    private void loadBooks() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        bookList.clear();
        db.collection("departments")
                .document(selectedDept)
                .collection("books")
                .get()
                .addOnSuccessListener(query -> {
                    for (QueryDocumentSnapshot doc : query) {
                        String title = doc.getString("title");
                        String author = doc.getString("author");
                        String department = doc.getString("department");
                        String documentId = doc.getId();
                        String imageUrl = doc.getString("imageUrl");
                        int bookingCount = safeInt(doc.getLong("bookingCount"));
                        int wishlistCount = safeInt(doc.getLong("wishlistCount"));
                        boolean available = safeBoolean(doc.getBoolean("available"), true);
                        int count = safeInt(doc.getLong("count"));

                        Log.d("BooksListActivity", "Book loaded: " + title + ", count=" + count);

                        Book b = new Book();
                        b.setTitle(title);
                        b.setAuthor(author);
                        b.setDepartment(department);
                        b.setDocumentId(documentId);
                        b.setImageUrl(imageUrl);
                        b.setBookingCount(bookingCount);
                        b.setWishlistCount(wishlistCount);
                        b.setAvailable(available);
                        b.setCount(count);

                        bookList.add(b);
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(bookList.isEmpty() ? TextView.VISIBLE : TextView.GONE);
                    rvBooks.setVisibility(bookList.isEmpty() ? RecyclerView.GONE : RecyclerView.VISIBLE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load books: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    tvEmpty.setVisibility(TextView.VISIBLE);
                    rvBooks.setVisibility(RecyclerView.GONE);
                });
    }

    // Transaction for decrement & reservation
    private void bookNow(Book book) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in.", Toast.LENGTH_SHORT).show();
            return;
        }
        String studentUid = auth.getCurrentUser().getUid();
        String reservationId = studentUid + "_" + book.getDocumentId();

        DocumentReference bookRef = db.collection("departments")
                .document(selectedDept)
                .collection("books")
                .document(book.getDocumentId());

        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(bookRef);
            Long currentCount = snapshot.getLong("count");
            if (currentCount != null && currentCount > 0) {
                transaction.update(bookRef, "count", currentCount - 1);

                // Always add a timestamp field
                long currentTimestamp = System.currentTimeMillis();

                // Reservation info as Map
                Map<String, Object> reservationMap = new HashMap<>();
                reservationMap.put("studentUid", studentUid);
                reservationMap.put("bookId", book.getDocumentId());
                reservationMap.put("studentDepartment", selectedDept);
                reservationMap.put("title", book.getTitle());
                reservationMap.put("author", book.getAuthor());
                reservationMap.put("status", "Pending");
                reservationMap.put("timestamp", currentTimestamp);

                DocumentReference resRef = db.collection("reservations").document(reservationId);
                transaction.set(resRef, reservationMap);
                return true;
            } else {
                return false;
            }
        }).addOnSuccessListener(success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, "Book reserved! Wait for admin approval.", Toast.LENGTH_SHORT).show();
                loadBooks();
            } else {
                Toast.makeText(this, "No copies available!", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Booking failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private int safeInt(Long l) {
        return l != null ? l.intValue() : 0;
    }

    private boolean safeBoolean(Boolean b, boolean fallback) {
        return b != null ? b : fallback;
    }

    // Reservation class
    public static class Reservation {
        private String studentUid;
        private String bookId;
        private String studentDepartment;
        private String title;
        private String author;
        private String status;
        private long timestamp;

        public Reservation() {}

        public Reservation(String studentUid, String bookId, String studentDepartment,
                           String title, String author, String status, long timestamp) {
            this.studentUid = studentUid;
            this.title = title;
            this.bookId = bookId;
            this.studentDepartment = studentDepartment;
            this.title = title;
            this.author = author;
            this.status = status;
            this.timestamp = timestamp;
        }

        public String getStudentUid() { return studentUid; }
        public void setStudentUid(String studentUid) { this.studentUid = studentUid; }
        public String getBookId() { return bookId; }
        public void setBookId(String bookId) { this.bookId = bookId; }
        public String getStudentDepartment() { return studentDepartment; }
        public void setStudentDepartment(String studentDepartment) { this.studentDepartment = studentDepartment; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }
}   