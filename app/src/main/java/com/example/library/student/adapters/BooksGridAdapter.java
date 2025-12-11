package com.example.library.student.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.student.models.Book;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BooksGridAdapter extends RecyclerView.Adapter<BooksGridAdapter.BookViewHolder> {

    public interface OnBookActionListener {
        void onWishlistToggled(Book book, boolean toWishlist);
    }

    private List<Book> bookList;
    private Set<String> wishlistBookIds;
    private final OnBookActionListener listener;

    public BooksGridAdapter(List<Book> bookList, Set<String> wishlistBookIds, OnBookActionListener listener) {
        this.bookList = (bookList != null) ? new ArrayList<>(bookList) : new ArrayList<>();
        this.wishlistBookIds = (wishlistBookIds != null) ? new HashSet<>(wishlistBookIds) : new HashSet<>();
        this.listener = listener;
    }

    public void setBookList(List<Book> books) {
        this.bookList.clear();
        if (books != null) this.bookList.addAll(books);
        notifyDataSetChanged();
    }

    public void setWishlistBookIds(Set<String> wishlistIds) {
        this.wishlistBookIds.clear();
        if (wishlistIds != null) this.wishlistBookIds.addAll(wishlistIds);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book_grid, parent, false);
        return new BookViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        // Display text
        holder.tvBookTitle.setText(notEmpty(book.getTitle()) ? book.getTitle() : "Untitled");
        holder.tvBookAuthor.setText(notEmpty(book.getAuthor()) ? "by " + book.getAuthor() : "");
        holder.tvBookDept.setText(notEmpty(book.getDepartment()) ? "Department: " + book.getDepartment() : "");
        holder.tvBookCount.setText("In stock: " + book.getCount());

        // Book cover with safe image loading
        if (notEmpty(book.getImageUrl())) {
            Glide.with(holder.imgBookCover.getContext())
                    .load(book.getImageUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(holder.imgBookCover);
        } else {
            holder.imgBookCover.setImageResource(R.drawable.ic_book_placeholder);
        }

        // Wishlist button state
        final String bookId = book.getDocumentId();
        final boolean isWishlisted = wishlistBookIds.contains(bookId);
        holder.btnWishlist.setImageResource(
                isWishlisted ? R.drawable.ic_wishlist_filled : R.drawable.ic_wishlist_border
        );
        holder.btnWishlist.setEnabled(true);

        // Click listener for toggling wishlist
        holder.btnWishlist.setOnClickListener(v -> {
            holder.btnWishlist.setEnabled(false); // Prevent double-tap issues

            boolean shouldAdd = !wishlistBookIds.contains(bookId);

            // Update local UI state immediately
            if (shouldAdd) {
                wishlistBookIds.add(bookId);
            } else {
                wishlistBookIds.remove(bookId);
            }
            notifyItemChanged(holder.getBindingAdapterPosition());

            // Notify parent (e.g. Fragment) to update Firestore
            if (listener != null) {
                listener.onWishlistToggled(book, shouldAdd);
            }

            // Re-enable after short delay (for quick local feedback)
            holder.btnWishlist.postDelayed(() -> holder.btnWishlist.setEnabled(true), 400);
        });
    }

    @Override
    public int getItemCount() {
        return (bookList != null) ? bookList.size() : 0;
    }

    private static boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBookCover;
        ImageButton btnWishlist;
        TextView tvBookTitle, tvBookAuthor, tvBookDept, tvBookCount;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBookCover = itemView.findViewById(R.id.imgBookCover);
            btnWishlist  = itemView.findViewById(R.id.btnWishlist);
            tvBookTitle  = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvBookDept   = itemView.findViewById(R.id.tvBookDept);
            tvBookCount  = itemView.findViewById(R.id.tvBookCount);
        }
    }
}