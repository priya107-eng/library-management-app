package com.example.library.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.admin.models.Book;
import com.example.library.admin.models.Student;
import com.example.library.admin.adapters.IssuedBooksAdapter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class StudentActivityDetailsActivity extends AppCompatActivity {

    private TextView tvStudentName, tvRollNumber, tvDepartment, tvEmail;
    private TextView tvBooksIssuedCount, tvBooksBookedCount;
    private ImageView ivStudentImage;
    private Button btnEditDetails, btnRemoveStudent;
    private RecyclerView recyclerViewIssuedBooks;

    private IssuedBooksAdapter issuedBooksAdapter;
    private List<Book> issuedBooksList = new ArrayList<>();
    private FirebaseFirestore db;
    private Student currentStudent;
    private String selectedDepartment;

    // ActivityResult API for edit
    private final ActivityResultLauncher<Intent> editStudentLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Refresh student info from Firestore after an edit
                    fetchStudentDetailsFromServer();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_activity_details);

        db = FirebaseFirestore.getInstance();

        // Initialize views
        tvStudentName = findViewById(R.id.tvStudentName);
        tvRollNumber = findViewById(R.id.tvRollNumber);
        tvDepartment = findViewById(R.id.tvDepartment);
        tvEmail = findViewById(R.id.tvEmail);
        ivStudentImage = findViewById(R.id.ivStudentImage);
        btnEditDetails = findViewById(R.id.btnEditDetails);
        btnRemoveStudent = findViewById(R.id.btnRemoveStudent);
        tvBooksIssuedCount = findViewById(R.id.tvBooksIssuedCount);
        tvBooksBookedCount = findViewById(R.id.tvBooksBookedCount);

        recyclerViewIssuedBooks = findViewById(R.id.recyclerViewIssuedBooks);
        issuedBooksAdapter = new IssuedBooksAdapter(
                this, issuedBooksList,
                book -> showReturnBookDialog(book)
        );
        recyclerViewIssuedBooks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewIssuedBooks.setAdapter(issuedBooksAdapter);

        loadStudentFromIntent();

        btnEditDetails.setOnClickListener(v -> {
            if (currentStudent != null) {
                Intent intent = new Intent(this, EditStudentActivity.class);
                intent.putExtra("DOCUMENT_ID", currentStudent.getDocumentId());
                intent.putExtra("DEPARTMENT", currentStudent.getDepartment());
                intent.putExtra("NAME", currentStudent.getName());
                intent.putExtra("ROLL_NUMBER", currentStudent.getRollNumber());
                intent.putExtra("EMAIL", currentStudent.getEmail());
                intent.putExtra("IMAGE_URL", currentStudent.getImageUrl());
                editStudentLauncher.launch(intent);
            }
        });

        btnRemoveStudent.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Remove Student")
                    .setMessage("Are you sure you want to remove this student? This action cannot be undone.")
                    .setPositiveButton("Yes", (dialog, which) -> removeStudent())
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void loadStudentFromIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            String studentName = intent.getStringExtra("STUDENT_NAME");
            String rollNumber = intent.getStringExtra("ROLL_NUMBER");
            String department = intent.getStringExtra("DEPARTMENT");
            String email = intent.getStringExtra("EMAIL");
            String imageUrl = intent.getStringExtra("IMAGE_URL");
            String documentId = intent.getStringExtra("DOCUMENT_ID");
            selectedDepartment = intent.getStringExtra("SELECTED_DEPARTMENT");

            currentStudent = new Student();
            currentStudent.setName(studentName);
            currentStudent.setRollNumber(rollNumber);
            currentStudent.setDepartment(department);
            currentStudent.setEmail(email);
            currentStudent.setImageUrl(imageUrl);
            currentStudent.setDocumentId(documentId);

            fetchStudentDetailsFromServer();
        } else {
            Toast.makeText(this, "No student data found!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    // Always reload latest from Firestore
    private void fetchStudentDetailsFromServer() {
        if (selectedDepartment == null || currentStudent == null) return;
        db.collection("departments")
                .document(selectedDepartment)
                .collection("students")
                .document(currentStudent.getDocumentId())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc != null && doc.exists()) {
                        Student updatedStudent = doc.toObject(Student.class);
                        updatedStudent.setDocumentId(currentStudent.getDocumentId());
                        currentStudent = updatedStudent;
                        displayStudentDetails();
                        loadIssuedBooks();
                    }
                });
    }

    private void displayStudentDetails() {
        if (currentStudent != null) {
            tvStudentName.setText(currentStudent.getName() != null ? "Name: " + currentStudent.getName() : "Name:");
            tvRollNumber.setText(currentStudent.getRollNumber() != null ? "Roll No: " + currentStudent.getRollNumber() : "Roll No:");
            tvDepartment.setText(currentStudent.getDepartment() != null ? "Department: " + currentStudent.getDepartment() : "Department:");
            tvEmail.setText(currentStudent.getEmail() != null ? "Email: " + currentStudent.getEmail() : "Email:");
            tvBooksIssuedCount.setText("Books Issued: " + currentStudent.getBooksIssuedCount());
            tvBooksBookedCount.setText("Books Booked: " + currentStudent.getBooksBookedCount());

            if (currentStudent.getImageUrl() != null && !currentStudent.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(currentStudent.getImageUrl())
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .into(ivStudentImage);
            } else {
                ivStudentImage.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }
    }

    // LOAD ISSUED BOOKS FROM FIRESTORE
    private void loadIssuedBooks() {
        if (currentStudent == null || selectedDepartment == null) return;
        db.collection("departments")
                .document(selectedDepartment)
                .collection("students")
                .document(currentStudent.getDocumentId())
                .collection("issuedBooks")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    issuedBooksList.clear();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Book book = doc.toObject(Book.class);
                        book.setBookId(doc.getId());
                        issuedBooksList.add(book);
                    }
                    issuedBooksAdapter.notifyDataSetChanged();
                    // Keep counts refreshed
                    fetchStudentDetailsFromServer();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load issued books", Toast.LENGTH_SHORT).show();
                });
    }

    // HANDLE RETURN (REMOVE) ISSUED BOOK
    private void showReturnBookDialog(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Return Book")
                .setMessage("Mark this book as returned?")
                .setPositiveButton("Yes", (dialog, which) -> returnIssuedBook(book))
                .setNegativeButton("No", null)
                .show();
    }

    private void returnIssuedBook(Book book) {
        if (currentStudent == null || selectedDepartment == null || book.getBookId() == null) return;
        db.collection("departments")
                .document(selectedDepartment)
                .collection("students")
                .document(currentStudent.getDocumentId())
                .collection("issuedBooks")
                .document(book.getBookId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    db.collection("departments")
                            .document(selectedDepartment)
                            .collection("students")
                            .document(currentStudent.getDocumentId())
                            .update("booksIssuedCount", com.google.firebase.firestore.FieldValue.increment(-1))
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this, "Book marked as returned", Toast.LENGTH_SHORT).show();
                                loadIssuedBooks(); // Refresh list and counts
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Returned, but failed to update count.", Toast.LENGTH_SHORT).show();
                                loadIssuedBooks();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to return book", Toast.LENGTH_SHORT).show();
                });
    }

    private void removeStudent() {
        if (currentStudent != null && currentStudent.getDocumentId() != null && selectedDepartment != null) {
            db.collection("departments")
                    .document(selectedDepartment)
                    .collection("students")
                    .document(currentStudent.getDocumentId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        db.collection("users")
                                .document(currentStudent.getDocumentId())
                                .delete()
                                .addOnSuccessListener(bVoid -> {
                                    Toast.makeText(this, "Student removed successfully!", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Student removed from department but failed from users.", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to remove student", Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(this, "Cannot remove student - invalid data", Toast.LENGTH_SHORT).show();
        }
    }
}