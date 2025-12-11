package com.example.library.student.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.BooksAdapter;
import com.example.library.student.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BooksFragment extends Fragment {

    private static final String TAG = "BooksFragment";
    private RecyclerView rvBooks;
    private BooksAdapter adapter;

    private final List<Book> bookList = new ArrayList<>();
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "BooksFragment created");

        View view = inflater.inflate(R.layout.fragment_books, container, false);

        rvBooks = view.findViewById(R.id.rvBooks);

        rvBooks.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BooksAdapter(bookList, new BooksAdapter.OnBookActionListener() {
            @Override
            public void onBookNow(Book book) {
                onBookNowClicked(book);
            }

            @Override
            public void onWishlistClick(Book book, int position) {
                onWishlistClicked(book, position);
            }
        });
        rvBooks.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadBooksFromFirestore();

        return view;
    }

    private void loadBooksFromFirestore() {
        db.collectionGroup("books")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Book book = parseBookFromDoc(doc);

                        if (book != null && book.getDocumentId() != null) {
                            bookList.add(book);
                            Log.d(TAG, "Loaded: " + book.getTitle() + " (count=" + book.getCount() + ") wishlisted=" + book.isWishlisted());
                        }
                    }
                    adapter.notifyDataSetChanged();
                    Log.d(TAG, "TOTAL BOOKS: " + bookList.size());
                })
                .addOnFailureListener(e -> showToast("Failed to load books: " + e.getMessage()));
    }

    private Book parseBookFromDoc(DocumentSnapshot doc) {
        Book book;
        try {
            book = doc.toObject(Book.class);
        } catch (Exception e) {
            Log.e(TAG, "Book parse error: " + Log.getStackTraceString(e));
            return null;
        }
        if (book == null) book = new Book();
        book.setDocumentId(doc.getId());

        Long countRaw = doc.getLong("count");
        int count = (countRaw != null) ? countRaw.intValue() : 0;
        book.setCount(count);

        Boolean wishlisted = doc.getBoolean("wishlisted");
        book.setWishlisted(wishlisted != null && wishlisted);

        return book;
    }

    private void onBookNowClicked(Book book) {
        if (book.getCount() <= 0) {
            showToast("No copies available!");
            return;
        }

        FirebaseAuth auth = FirebaseAuth.getInstance();
        String uid = (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;
        if (uid == null) {
            showToast("User not logged in.");
            return;
        }

        DocumentReference bookRef = db.collection("books").document(book.getDocumentId());
        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(bookRef);
            Long currentCount = snapshot.getLong("count");
            if (currentCount != null && currentCount > 0) {
                transaction.update(bookRef, "count", currentCount - 1);
                return true;
            } else {
                return false;
            }
        }).addOnSuccessListener(success -> {
            if (Boolean.FALSE.equals(success)) {
                showToast("No copies available!");
                return;
            }
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(userDoc -> {
                        String studentName = userDoc.getString("name");
                        String studentDepartment = userDoc.getString("department");

                        if (studentName == null || studentDepartment == null) {
                            showToast("Profile info missing, update your profile.");
                            return;
                        }

                        Map<String, Object> reservation = new HashMap<>();
                        reservation.put("bookId", book.getDocumentId());
                        reservation.put("bookTitle", book.getTitle());
                        reservation.put("studentUid", uid);
                        reservation.put("studentName", studentName);
                        reservation.put("studentDepartment", studentDepartment);
                        reservation.put("requestedDate", DateFormat.getDateInstance().format(new java.util.Date()));
                        reservation.put("status", "Pending");
                        reservation.put("author", book.getAuthor());
                        reservation.put("timestamp", System.currentTimeMillis());

                        db.collection("reservations")
                                .add(reservation)
                                .addOnSuccessListener(aVoid ->
                                        showToast("Reservation requested! Wait for admin approval."))
                                .addOnFailureListener(e ->
                                        showToast("Could not reserve: " + e.getMessage()));
                    })
                    .addOnFailureListener(e ->
                            showToast("Could not get profile info.")
                    );
        }).addOnFailureListener(e -> {
            showToast("Could not complete booking: " + e.getMessage());
        });
    }

    private void onWishlistClicked(Book book, int position) {
        boolean newWishlistedState = !book.isWishlisted();
        book.setWishlisted(newWishlistedState);
        adapter.notifyItemChanged(position);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        String uid = (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;
        if (uid == null) {
            showToast("Sign in to manage your wishlist.");
            return;
        }

        DocumentReference wishlistRef = db.collection("users").document(uid)
                .collection("wishlist").document(book.getDocumentId());
        if (newWishlistedState) {
            Map<String, Object> wishData = new HashMap<>();
            wishData.put("bookId", book.getDocumentId());
            wishData.put("bookTitle", book.getTitle());
            wishData.put("timestamp", System.currentTimeMillis());
            wishlistRef.set(wishData)
                    .addOnSuccessListener(aVoid -> showToast("Added to wishlist!"))
                    .addOnFailureListener(e -> showToast("Failed: " + e.getMessage()));
        } else {
            wishlistRef.delete()
                    .addOnSuccessListener(aVoid -> showToast("Removed from wishlist."))
                    .addOnFailureListener(e -> showToast("Failed: " + e.getMessage()));
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}