package com.example.library.student.adapters;

import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.student.models.Book;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BooksAdapter extends RecyclerView.Adapter<BooksAdapter.BookViewHolder> {

    private static final String TAG = "BooksAdapter";

    public interface OnBookActionListener {
        void onBookNow(Book book);
        void onWishlistClick(Book book, int position);
    }

    private final List<Book> bookList;
    private final OnBookActionListener listener;

    public BooksAdapter(List<Book> bookList, OnBookActionListener listener) {
        this.bookList = bookList != null ? bookList : new ArrayList<>();
        this.listener = listener;
    }

    public BooksAdapter(List<Book> bookList) {
        this(bookList, null);
    }

    public void setBookList(List<Book> newBooks) {
        this.bookList.clear();
        if (newBooks != null) this.bookList.addAll(newBooks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book_card2, parent, false);
        return new BookViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        // Book information display
        holder.tvBookTitle.setText(notEmpty(book.getTitle()) ? book.getTitle() : "Untitled");
        holder.tvBookAuthor.setText(notEmpty(book.getAuthor()) ? "by " + book.getAuthor() : "Unknown Author");
        holder.tvBookDept.setText(notEmpty(book.getDepartment()) ? "Department: " + book.getDepartment() : "");
        holder.tvBookingCount.setText("Bookings: " + book.getBookingCount());
        holder.tvWishlistCount.setText("Wishlist: " + book.getWishlistCount());

        // Availability display with better logic
        boolean isAvailable = book.getCount() > 0;
        holder.tvAvailable.setText(isAvailable ? "Available" : "Not Available");
        holder.tvAvailable.setTextColor(isAvailable ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));

        // Book cover with error handling
        if (notEmpty(book.getImageUrl()) && holder.imgBookCover.getContext() != null) {
            Glide.with(holder.imgBookCover.getContext())
                    .load(book.getImageUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(holder.imgBookCover);
        } else {
            holder.imgBookCover.setImageResource(R.drawable.ic_book_placeholder);
        }

        holder.tvBookCount.setText("In stock: " + book.getCount());

        // Wishlist UI state
        holder.imgWishlist.setImageResource(
                book.isWishlisted() ? R.drawable.ic_wishlist_filled : R.drawable.ic_wishlist_border
        );

        // Book Now button logic
        holder.btnBookNow.setVisibility(View.VISIBLE);

        if (isAvailable && listener != null) {
            holder.btnBookNow.setEnabled(true);
            holder.btnBookNow.setAlpha(1.0f);
            holder.btnBookNow.setText("Book Now");
        } else {
            holder.btnBookNow.setEnabled(false);
            holder.btnBookNow.setAlpha(0.5f);
            holder.btnBookNow.setText(isAvailable ? "Unavailable" : "Out of Stock");
        }

        // Clear previous listeners to prevent memory leaks
        holder.btnBookNow.setOnClickListener(null);
        holder.imgWishlist.setOnClickListener(null);

        if (listener != null) {
            // Book Now click listener
            holder.btnBookNow.setOnClickListener(v -> {
                int adapterPos = holder.getBindingAdapterPosition();
                if (adapterPos != RecyclerView.NO_POSITION && adapterPos < bookList.size()) {
                    Book currentBook = bookList.get(adapterPos);
                    if (currentBook.getCount() > 0) {
                        listener.onBookNow(currentBook);
                    } else {
                        Toast.makeText(v.getContext(), "No copies available!", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // Wishlist click listener with correct field names
            holder.imgWishlist.setOnClickListener(v -> {
                String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                        ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
                if (uid == null) {
                    Toast.makeText(v.getContext(), "Please login to manage wishlist", Toast.LENGTH_SHORT).show();
                    return;
                }

                FirebaseFirestore db = FirebaseFirestore.getInstance();
                DocumentReference wishlistRef = db.collection("users")
                        .document(uid)
                        .collection("wishlist")
                        .document(book.getDocumentId());

                boolean toWishlist = !book.isWishlisted();

                if (toWishlist) {
                    // Add to wishlist with correct field names
                    Map<String, Object> wishData = new HashMap<>();
                    wishData.put("bookId", book.getDocumentId());
                    wishData.put("bookTitle", book.getTitle());                    // ✅ CORRECT
                    wishData.put("author", book.getAuthor());
                    wishData.put("studentDepartment", book.getDepartment());       // ✅ CORRECT
                    wishData.put("timestamp", System.currentTimeMillis());

                    wishlistRef.set(wishData)
                            .addOnSuccessListener(aVoid -> {
                                book.setWishlisted(true);
                                int currentPos = holder.getBindingAdapterPosition();
                                if (currentPos != RecyclerView.NO_POSITION) {
                                    notifyItemChanged(currentPos);
                                }
                                Toast.makeText(v.getContext(), "Added to wishlist!", Toast.LENGTH_SHORT).show();
                                listener.onWishlistClick(book, currentPos);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Failed to add to wishlist", e);
                                Toast.makeText(v.getContext(), "Failed to add to wishlist", Toast.LENGTH_SHORT).show();
                            });
                } else {
                    // Remove from wishlist
                    wishlistRef.delete()
                            .addOnSuccessListener(aVoid -> {
                                book.setWishlisted(false);
                                int currentPos = holder.getBindingAdapterPosition();
                                if (currentPos != RecyclerView.NO_POSITION) {
                                    notifyItemChanged(currentPos);
                                }
                                Toast.makeText(v.getContext(), "Removed from wishlist", Toast.LENGTH_SHORT).show();
                                listener.onWishlistClick(book, currentPos);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Failed to remove from wishlist", e);
                                Toast.makeText(v.getContext(), "Failed to remove from wishlist", Toast.LENGTH_SHORT).show();
                            });
                }
            });
        } else {
            // No listener: disable interactions
            holder.btnBookNow.setEnabled(false);
            holder.btnBookNow.setAlpha(0.5f);
            holder.imgWishlist.setEnabled(false);
            holder.imgWishlist.setAlpha(0.5f);
        }
    }

    @Override
    public int getItemCount() {
        return bookList != null ? bookList.size() : 0;
    }

    private boolean notEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBookCover, imgWishlist;
        TextView tvBookTitle, tvBookAuthor, tvBookDept,
                tvBookingCount, tvWishlistCount, tvAvailable, tvBookCount;
        Button btnBookNow;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBookCover    = itemView.findViewById(R.id.imgBookCover);
            imgWishlist     = itemView.findViewById(R.id.imgWishlist);
            tvBookTitle     = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor    = itemView.findViewById(R.id.tvBookAuthor);
            tvBookDept      = itemView.findViewById(R.id.tvBookDept);
            tvBookingCount  = itemView.findViewById(R.id.tvBookingCount);
            tvWishlistCount = itemView.findViewById(R.id.tvWishlistCount);
            tvAvailable     = itemView.findViewById(R.id.tvAvailable);
            tvBookCount     = itemView.findViewById(R.id.tvBookCount);
            btnBookNow      = itemView.findViewById(R.id.btnBookNow);
        }
    }
}