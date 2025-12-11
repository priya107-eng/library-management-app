package com.example.library.admin.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.library.R;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class EditBookActivity extends AppCompatActivity {

    private EditText etTitle, etAuthor, etCount, etBookingCount, etWishlistCount;
    private Switch switchAvailable;
    private Button btnSave;

    private String department;
    private String bookId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_book);

        // Get extras from Intent
        department = getIntent().getStringExtra("DEPARTMENT");
        bookId = getIntent().getStringExtra("BOOK_ID");

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etCount = findViewById(R.id.etCount);
        etBookingCount = findViewById(R.id.etBookingCount);
        etWishlistCount = findViewById(R.id.etWishlistCount);
        switchAvailable = findViewById(R.id.switchAvailable);
        btnSave = findViewById(R.id.btnSaveBook);

        loadBookDetails();

        btnSave.setOnClickListener(v -> saveBookDetails());
    }

    private void loadBookDetails() {
        if (department == null || bookId == null) {
            Toast.makeText(this, "Missing book reference", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        FirebaseFirestore.getInstance()
                .collection("departments")
                .document(department)
                .collection("books")
                .document(bookId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        Toast.makeText(this, "Book not found", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    etTitle.setText(doc.getString("title") != null ? doc.getString("title") : "");
                    etAuthor.setText(doc.getString("author") != null ? doc.getString("author") : "");
                    // Protect against nulls for numbers (important for Firestore!)
                    Long countLong = doc.getLong("count");
                    Long bookingLong = doc.getLong("bookingCount");
                    Long wishLong = doc.getLong("wishlistCount");
                    etCount.setText(countLong != null ? String.valueOf(countLong) : "0");
                    etBookingCount.setText(bookingLong != null ? String.valueOf(bookingLong) : "0");
                    etWishlistCount.setText(wishLong != null ? String.valueOf(wishLong) : "0");
                    Boolean available = doc.getBoolean("available");
                    switchAvailable.setChecked(available != null && available);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveBookDetails() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String countStr = etCount.getText().toString().trim();
        String bookingStr = etBookingCount.getText().toString().trim();
        String wishlistStr = etWishlistCount.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(author) ||
                TextUtils.isEmpty(countStr) || TextUtils.isEmpty(bookingStr) || TextUtils.isEmpty(wishlistStr)) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        int count, bookingCount, wishlistCount;
        try {
            count = Integer.parseInt(countStr);
            bookingCount = Integer.parseInt(bookingStr);
            wishlistCount = Integer.parseInt(wishlistStr);
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Enter valid numbers!", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean available = switchAvailable.isChecked();

        DocumentReference bookRef = FirebaseFirestore.getInstance()
                .collection("departments")
                .document(department)
                .collection("books")
                .document(bookId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("title", title);
        updates.put("author", author);
        updates.put("count", count);
        updates.put("bookingCount", bookingCount);
        updates.put("wishlistCount", wishlistCount);
        updates.put("available", available);

        bookRef.update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Book updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}