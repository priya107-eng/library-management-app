package com.example.library.admin.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.EditText;
import android.view.View;
import android.app.AlertDialog;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.library.R;
import com.example.library.admin.adapters.BookAdapter;
import com.example.library.admin.models.Book;
import com.google.firebase.firestore.*;
import java.util.*;

public class BooksManagementActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 89;
    private Uri selectedImageUri;
    private ImageView dialogImageView;
    private RecyclerView recyclerView;
    private BookAdapter bookAdapter;
    private final List<Book> bookList = new ArrayList<>();
    private FirebaseFirestore db;
    private String selectedDepartment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_books_management);

        db = FirebaseFirestore.getInstance();

        // Get department name from intent
        selectedDepartment = getIntent().getStringExtra("DEPARTMENT_NAME");
        if (selectedDepartment == null || selectedDepartment.isEmpty()) {
            Toast.makeText(this, "Department not selected!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recyclerView = findViewById(R.id.rvBooks); // Updated to match new layout id
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnAddBook = findViewById(R.id.btnAddBook);
        btnAddBook.setOnClickListener(v -> showAddBookDialog());

        loadBooksFromFirestore();
    }

    private void showAddBookDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Book");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_book, null);
        builder.setView(dialogView);

        EditText etBookTitle = dialogView.findViewById(R.id.etBookTitle);
        EditText etBookDept = dialogView.findViewById(R.id.etBookDept);
        EditText etBookAuthor = dialogView.findViewById(R.id.etBookAuthor);
        EditText etBookCount = dialogView.findViewById(R.id.etBookCount);
        dialogImageView = dialogView.findViewById(R.id.ivBookImage);
        Button btnPickImage = dialogView.findViewById(R.id.btnPickImage);
        Button btnAddBook = dialogView.findViewById(R.id.btnAddBook);

        // Pre-fill and lock department field
        etBookDept.setText(selectedDepartment);
        etBookDept.setEnabled(false);

        btnPickImage.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        btnAddBook.setOnClickListener(view -> {
            String title = etBookTitle.getText().toString().trim();
            String dept = selectedDepartment;
            String author = etBookAuthor.getText().toString().trim();
            String countStr = etBookCount.getText().toString().trim();

            if (title.isEmpty() || dept.isEmpty() || author.isEmpty() || countStr.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            int count = 0;
            try {
                count = Integer.parseInt(countStr);
                if (count < 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter a valid (non-negative) number for stock!", Toast.LENGTH_SHORT).show();
                return;
            }

            String imageUrl = (selectedImageUri != null) ? selectedImageUri.toString() : null;

            Map<String, Object> book = new HashMap<>();
            book.put("title", title);
            book.put("department", dept);
            book.put("author", author);
            book.put("count", count);
            // Default values for new books:
            book.put("bookingCount", 0);
            book.put("wishlistCount", 0);
            book.put("available", count > 0);
            if (imageUrl != null) book.put("imageUrl", imageUrl);

            db.collection("departments")
                    .document(dept)
                    .collection("books")
                    .add(book)
                    .addOnSuccessListener(d -> {
                        Toast.makeText(this, "Book added!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        selectedImageUri = null;
                        loadBooksFromFirestore();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to add book: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (dialogImageView != null) {
                dialogImageView.setImageURI(selectedImageUri);
            }
        }
    }

    private void loadBooksFromFirestore() {
        db.collection("departments")
                .document(selectedDepartment)
                .collection("books")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        bookList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = document.toObject(Book.class);
                            book.setDocumentId(document.getId());
                            bookList.add(book);
                        }
                        if (bookAdapter == null) {
                            bookAdapter = new BookAdapter(bookList, new BookAdapter.OnBookActionListener() {
                                @Override
                                public void onEdit(Book book) {
                                    // Launch EditBookActivity, passing department & bookId
                                    Intent intent = new Intent(BooksManagementActivity.this, EditBookActivity.class);
                                    intent.putExtra("DEPARTMENT", selectedDepartment);
                                    intent.putExtra("BOOK_ID", book.getDocumentId());
                                    startActivity(intent);
                                }
                                @Override
                                public void onDelete(Book book) {
                                    db.collection("departments")
                                            .document(selectedDepartment)
                                            .collection("books")
                                            .document(book.getDocumentId())
                                            .delete()
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(BooksManagementActivity.this, "Book deleted!", Toast.LENGTH_SHORT).show();
                                                loadBooksFromFirestore();
                                            })
                                            .addOnFailureListener(e -> Toast.makeText(BooksManagementActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                                }
                            });
                            recyclerView.setAdapter(bookAdapter);
                        } else {
                            bookAdapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(this, "Failed to load books", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Always refresh books on returning (e.g., after editing)
        loadBooksFromFirestore();
    }
}