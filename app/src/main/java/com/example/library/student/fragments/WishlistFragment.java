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
import com.example.library.student.adapters.WishlistAdapter;
import com.example.library.student.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class WishlistFragment extends Fragment {

    private static final String TAG = "WishlistFragment";
    private RecyclerView rvWishlist;
    private WishlistAdapter adapter;
    private final List<Book> wishlistBooks = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "WishlistFragment created");
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        rvWishlist = view.findViewById(R.id.rvWishlist);
        rvWishlist.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new WishlistAdapter(wishlistBooks);
        rvWishlist.setAdapter(adapter);

        loadWishlist();

        return view;
    }

    private void loadWishlist() {
        String uid = getCurrentUserId();
        if (uid == null) {
            showToast("You must be logged in to see your wishlist.");
            wishlistBooks.clear();
            adapter.notifyDataSetChanged();
            return;
        }
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("wishlist")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    wishlistBooks.clear();
                    if (queryDocumentSnapshots.isEmpty()) {
                        adapter.notifyDataSetChanged();
                        return;
                    }
                    final int total = queryDocumentSnapshots.size();
                    final int[] loaded = {0};
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String bookId = doc.getId();
                        String department = doc.contains("department") ? doc.getString("department") : null;
                        if (department != null && !department.isEmpty()) {
                            FirebaseFirestore.getInstance()
                                    .collection("departments")
                                    .document(department)
                                    .collection("books")
                                    .document(bookId)
                                    .get()
                                    .addOnSuccessListener(bookDoc -> {
                                        if (bookDoc.exists()) {
                                            Book book = bookDoc.toObject(Book.class);
                                            if (book != null) book.setDocumentId(bookId);
                                            wishlistBooks.add(book);
                                        }
                                        loaded[0]++;
                                        if (loaded[0] == total) {
                                            adapter.notifyDataSetChanged();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        loaded[0]++;
                                        if (loaded[0] == total) {
                                            adapter.notifyDataSetChanged();
                                        }
                                    });
                        } else {
                            FirebaseFirestore.getInstance()
                                    .collection("books")
                                    .document(bookId)
                                    .get()
                                    .addOnSuccessListener(bookDoc -> {
                                        if (bookDoc.exists()) {
                                            Book book = bookDoc.toObject(Book.class);
                                            if (book != null) book.setDocumentId(bookId);
                                            wishlistBooks.add(book);
                                        }
                                        loaded[0]++;
                                        if (loaded[0] == total) {
                                            adapter.notifyDataSetChanged();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        loaded[0]++;
                                        if (loaded[0] == total) {
                                            adapter.notifyDataSetChanged();
                                        }
                                    });
                        }
                    }
                })
                .addOnFailureListener(e ->
                        showToast("Failed to load wishlist: " + e.getMessage())
                );
    }

    private String getCurrentUserId() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        return (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;
    }

    private void showToast(String msg) {
        if (getContext() != null && isAdded()) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}