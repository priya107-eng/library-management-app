package com.example.library.student.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.SearchBooksAdapter;
import com.example.library.student.models.Book;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity providing real-time searchable list of all books.
 * Clicking a book opens BookDetailsActivity.
 */
public class SearchBooksActivity extends AppCompatActivity {

    private static final String TAG = "SearchBooksActivity";

    private EditText etSearch;
    private ImageView btnBack;
    private RecyclerView rvSearchResults;
    private ProgressBar progressBar;
    private SearchBooksAdapter adapter;
    private final List<Book> allBooks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_books);

        etSearch = findViewById(R.id.etSearch);
        btnBack = findViewById(R.id.btnBack);
        rvSearchResults = findViewById(R.id.rvSearchResults);
        progressBar = findViewById(R.id.progressBar);

        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchBooksAdapter(book -> {
            Intent intent = new Intent(SearchBooksActivity.this, BookDetailsActivity.class);
            intent.putExtra("BOOK", book); // Book must be Serializable/Parcelable
            intent.putExtra("DEPARTMENT_NAME", book.getDepartment());
            startActivity(intent);
        });
        rvSearchResults.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        setLoading(true);
        loadAllBooks();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBooks(s.toString());
            }
        });
    }

    /** Loads all books for global search */
    private void loadAllBooks() {
        allBooks.clear();
        FirebaseFirestore.getInstance()
                .collectionGroup("books")
                .get()
                .addOnSuccessListener(query -> {
                    if (query != null) {
                        for (QueryDocumentSnapshot doc : query) {
                            Book b = parseBookFromDoc(doc);
                            if (b != null && b.getDocumentId() != null) {
                                allBooks.add(b);
                                Log.d(TAG, "Book loaded: " + b.getTitle() + " (count=" + b.getCount() + ")");
                            }
                        }
                    }
                    runOnUiThread(() -> {
                        setLoading(false);
                        adapter.setSearchResults(new ArrayList<>(allBooks));
                        Log.d(TAG, "Loaded " + allBooks.size() + " books into search adapter.");
                        if (allBooks.isEmpty()) {
                            Toast.makeText(this, "No books found.", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .addOnFailureListener(e -> runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(this, "Failed to load books: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }));
    }

    /** Parse book, ensure count and wishlisted are set */
    private Book parseBookFromDoc(QueryDocumentSnapshot doc) {
        Book b;
        try {
            b = doc.toObject(Book.class);
        } catch (Exception e) {
            Log.e(TAG, "Parse error: " + e.getMessage());
            Toast.makeText(this, "Parse error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
        if (b == null) b = new Book();
        b.setDocumentId(doc.getId());
        Long countRaw = doc.getLong("count");
        b.setCount((countRaw != null) ? countRaw.intValue() : 0);
        Boolean wishlisted = doc.getBoolean("wishlisted");
        b.setWishlisted(wishlisted != null && wishlisted);
        return b;
    }

    /** Filters books by query for search bar */
    private void filterBooks(String query) {
        if (query.isEmpty()) {
            adapter.setSearchResults(new ArrayList<>(allBooks));
            return;
        }
        List<Book> filtered = new ArrayList<>();
        String q = query.toLowerCase();
        for (Book b : allBooks) {
            if ((b.getTitle() != null && b.getTitle().toLowerCase().contains(q)) ||
                    (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(q)) ||
                    (b.getDepartment() != null && b.getDepartment().toLowerCase().contains(q))) {
                filtered.add(b);
            }
        }
        adapter.setSearchResults(filtered);
    }

    /** Controls progress bar visibility */
    private void setLoading(boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        rvSearchResults.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
    }
}