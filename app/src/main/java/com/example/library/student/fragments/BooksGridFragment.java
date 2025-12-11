package com.example.library.student.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.BooksGridAdapter;
import com.example.library.student.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BooksGridFragment extends Fragment {

    private RecyclerView rvBooksGrid;
    private BooksGridAdapter gridAdapter;
    private EditText etSearch;
    private Button btnSearch;
    private final List<Book> bookList = new ArrayList<>();
    private final List<Book> allBooks = new ArrayList<>();
    private final Set<String> wishlistBookIds = new HashSet<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_books_grid, container, false);

        rvBooksGrid = view.findViewById(R.id.rvBooksGrid);
        etSearch = view.findViewById(R.id.etSearch);
        btnSearch = view.findViewById(R.id.btnSearch);

        rvBooksGrid.setLayoutManager(new GridLayoutManager(getContext(), 2));
        gridAdapter = new BooksGridAdapter(bookList, wishlistBookIds, this::handleWishlistChanged);
        rvBooksGrid.setAdapter(gridAdapter);

        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            filterBooks(query);
        });

        loadWishlist();
        loadBooks();

        return view;
    }

    private void loadWishlist() {
        String uid = getCurrentUserId();
        if (uid == null) {
            showToast("User not logged in.");
            return;
        }
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("wishlist")
                .get()
                .addOnSuccessListener(query -> {
                    wishlistBookIds.clear();
                    for (DocumentSnapshot doc : query) {
                        wishlistBookIds.add(doc.getId());
                    }
                    gridAdapter.setWishlistBookIds(new HashSet<>(wishlistBookIds));
                })
                .addOnFailureListener(e ->
                        showToast("Failed to load wishlist: " + e.getMessage()));
    }

    private void loadBooks() {
        FirebaseFirestore.getInstance()
                .collectionGroup("books")
                .get()
                .addOnSuccessListener(query -> {
                    bookList.clear();
                    allBooks.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Book book = parseBookFromDoc(doc);
                        if (book != null) {
                            bookList.add(book);
                            allBooks.add(book);
                        }
                    }
                    gridAdapter.setBookList(new ArrayList<>(bookList));
                })
                .addOnFailureListener(e ->
                        showToast("Error loading books: " + e.getMessage()));
    }

    private Book parseBookFromDoc(DocumentSnapshot doc) {
        Book book;
        try {
            book = doc.toObject(Book.class);
        } catch (Exception e) {
            book = new Book();
        }
        if (book == null) book = new Book();
        book.setDocumentId(doc.getId());

        Long bookingCountLong = doc.getLong("bookingCount");
        int bookingCount = bookingCountLong != null ? bookingCountLong.intValue() : 0;

        Long wishlistCountLong = doc.getLong("wishlistCount");
        int wishlistCount = wishlistCountLong != null ? wishlistCountLong.intValue() : 0;

        Boolean availableBool = doc.getBoolean("available");
        boolean available = availableBool != null ? availableBool : true;

        Long countLong = doc.getLong("count");
        int count = countLong != null ? countLong.intValue() : 0;

        book.setBookingCount(bookingCount);
        book.setWishlistCount(wishlistCount);
        book.setAvailable(available);
        book.setCount(count);

        return book;
    }

    private void filterBooks(String query) {
        bookList.clear();
        if (query == null || query.trim().isEmpty()) {
            bookList.addAll(allBooks);
        } else {
            String q = query.toLowerCase();
            for (Book book : allBooks) {
                if ((book.getTitle() != null && book.getTitle().toLowerCase().contains(q))
                        || (book.getAuthor() != null && book.getAuthor().toLowerCase().contains(q))
                        || (book.getDepartment() != null && book.getDepartment().toLowerCase().contains(q))) {
                    bookList.add(book);
                }
            }
        }
        gridAdapter.setBookList(new ArrayList<>(bookList));
    }

    private void handleWishlistChanged(Book book, boolean toWishlist) {
        String uid = getCurrentUserId();
        if (uid == null) {
            showToast("You must be logged in to use wishlist.");
            return;
        }
        DocumentReference ref = FirebaseFirestore.getInstance()
                .collection("users").document(uid)
                .collection("wishlist").document(book.getDocumentId());

        if (toWishlist) {
            ref.set(book).addOnSuccessListener(aVoid ->
                    showToast("Added to wishlist!"));
            wishlistBookIds.add(book.getDocumentId());
        } else {
            ref.delete().addOnSuccessListener(aVoid ->
                    showToast("Removed from wishlist."));
            wishlistBookIds.remove(book.getDocumentId());
        }
        gridAdapter.setWishlistBookIds(new HashSet<>(wishlistBookIds));
    }

    private String getCurrentUserId() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        return (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;
    }

    private void showToast(String msg) {
        if (getContext() != null) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}