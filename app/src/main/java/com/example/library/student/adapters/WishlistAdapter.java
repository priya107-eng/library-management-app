package com.example.library.student.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.student.models.Book;
import java.util.ArrayList;
import java.util.List;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.ViewHolder> {

    private final List<Book> wishlistBooks;

    public WishlistAdapter(List<Book> wishlistBooks) {
        this.wishlistBooks = (wishlistBooks != null) ? wishlistBooks : new ArrayList<>();
    }

    @NonNull
    @Override
    public WishlistAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wishlist_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WishlistAdapter.ViewHolder holder, int position) {
        Book book = wishlistBooks.get(position);

        holder.tvBookTitle.setText(
                book.getTitle() != null ? book.getTitle() : holder.itemView.getContext().getString(R.string.book_title));

        holder.tvBookAuthor.setText(
                (book.getAuthor() != null && !book.getAuthor().isEmpty())
                        ? holder.itemView.getContext().getString(R.string.by_author, book.getAuthor())
                        : "");

        holder.tvBookDept.setText(
                (book.getDepartment() != null && !book.getDepartment().isEmpty())
                        ? holder.itemView.getContext().getString(R.string.department, book.getDepartment())
                        : "");

        holder.tvBookingCount.setText(
                holder.itemView.getContext().getString(R.string.bookings_count, book.getBookingCount()));

        holder.tvWishlistCount.setText(
                holder.itemView.getContext().getString(R.string.wishlist_count, book.getWishlistCount()));

        // Green for available, red for not available
        if (book.isAvailable()) {
            holder.tvAvailable.setText(holder.itemView.getContext().getString(R.string.available));
            holder.tvAvailable.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_dark));
        } else {
            holder.tvAvailable.setText(holder.itemView.getContext().getString(R.string.not_available));
            holder.tvAvailable.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_red_dark));
        }

        holder.tvBookCount.setText(
                holder.itemView.getContext().getString(R.string.in_stock_count, book.getCount()));

        if (book.getImageUrl() != null && !book.getImageUrl().isEmpty()) {
            Glide.with(holder.imgBookCover.getContext())
                    .load(book.getImageUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(holder.imgBookCover);
        } else {
            holder.imgBookCover.setImageResource(R.drawable.ic_book_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return wishlistBooks != null ? wishlistBooks.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBookCover;
        TextView tvBookTitle, tvBookAuthor, tvBookDept, tvBookingCount, tvWishlistCount, tvAvailable, tvBookCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBookCover = itemView.findViewById(R.id.imgBookCover);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvBookDept = itemView.findViewById(R.id.tvBookDept);
            tvBookingCount = itemView.findViewById(R.id.tvBookingCount);
            tvWishlistCount = itemView.findViewById(R.id.tvWishlistCount);
            tvAvailable = itemView.findViewById(R.id.tvAvailable);
            tvBookCount = itemView.findViewById(R.id.tvBookCount);
        }
    }
}