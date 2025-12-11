package com.example.library.admin.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.admin.models.Book;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<Book> bookList;
    private final OnBookActionListener listener;

    public interface OnBookActionListener {
        void onEdit(Book book);
        void onDelete(Book book);
    }

    public BookAdapter(List<Book> bookList, OnBookActionListener listener) {
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book_card, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        // Book info
        holder.tvBookTitle.setText(!TextUtils.isEmpty(book.getTitle()) ? book.getTitle() : "Untitled");
        holder.tvBookAuthor.setText(!TextUtils.isEmpty(book.getAuthor()) ? "Author: " + book.getAuthor() : "Author:");
        holder.tvBookDept.setText(!TextUtils.isEmpty(book.getDepartment()) ? "Department: " + book.getDepartment() : "Department:");

        // Counts display with real data
        holder.tvBookCount.setText("In stock: " + book.getCount());
        holder.tvBookBookingCount.setText("Bookings: " + book.getBookingCount());
        holder.tvBookWishlistCount.setText("Wishlisted: " + book.getWishlistCount());

        // Image loading
        if (!TextUtils.isEmpty(book.getImageUrl())) {
            Glide.with(holder.ivBookImage.getContext())
                    .load(book.getImageUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(holder.ivBookImage);
        } else {
            holder.ivBookImage.setImageResource(R.drawable.ic_book_placeholder);
        }

        // Edit/Delete actions
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(book);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(book);
        });
    }

    @Override
    public int getItemCount() {
        return (bookList == null) ? 0 : bookList.size();
    }

    public void updateList(List<Book> newBooks) {
        this.bookList = newBooks;
        notifyDataSetChanged();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookTitle, tvBookAuthor, tvBookDept, tvBookCount;
        TextView tvBookBookingCount, tvBookWishlistCount;
        ImageView ivBookImage;
        Button btnEdit, btnDelete;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle         = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor        = itemView.findViewById(R.id.tvBookAuthor);
            tvBookDept          = itemView.findViewById(R.id.tvBookDept);
            tvBookCount         = itemView.findViewById(R.id.tvBookCount);
            tvBookBookingCount  = itemView.findViewById(R.id.tvBookBookingCount);
            tvBookWishlistCount = itemView.findViewById(R.id.tvBookWishlistCount);
            ivBookImage         = itemView.findViewById(R.id.ivBookImage);
            btnEdit             = itemView.findViewById(R.id.btnEdit);
            btnDelete           = itemView.findViewById(R.id.btnDelete);
        }
    }
}