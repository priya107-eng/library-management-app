package com.example.library.admin.adapters;

import android.content.Context;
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
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class IssuedBooksAdapter extends RecyclerView.Adapter<IssuedBooksAdapter.IssuedBookViewHolder> {

    public interface OnBookActionListener {
        void onReturn(Book book);
    }

    private final List<Book> issuedBooks;
    private final OnBookActionListener listener;
    private final Context context;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public IssuedBooksAdapter(Context context, List<Book> issuedBooks, OnBookActionListener listener) {
        this.context = context;
        this.issuedBooks = issuedBooks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public IssuedBookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_issued_book, parent, false);
        return new IssuedBookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IssuedBookViewHolder holder, int position) {
        Book book = issuedBooks.get(position);

        holder.tvBookTitle.setText(book.getTitle());
        holder.tvBookAuthor.setText(
                !TextUtils.isEmpty(book.getAuthor())
                        ? "by " + book.getAuthor() : "");

        // Show issue date from Firestore Timestamp
        if (book.getIssueDate() != null) {
            String dateStr = sdf.format(book.getIssueDate().toDate());
            holder.tvIssueDate.setText("Issued: " + dateStr);
        } else {
            holder.tvIssueDate.setText("Issued: -");
        }

        // Show due date from Firestore Timestamp (if available)
        if (holder.tvDueDate != null) {
            if (book.getDueDate() != null) {
                String dateStr = sdf.format(book.getDueDate().toDate());
                holder.tvDueDate.setText("Due: " + dateStr);
            } else {
                holder.tvDueDate.setText("Due: -");
            }
        }

        // Book image if available
        if (!TextUtils.isEmpty(book.getImageUrl())) {
            Glide.with(holder.ivBookIcon.getContext())
                    .load(book.getImageUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(holder.ivBookIcon);
        } else {
            holder.ivBookIcon.setImageResource(R.drawable.ic_book_placeholder);
        }

        // Return book
        holder.btnReturnBook.setOnClickListener(v -> {
            if (listener != null) listener.onReturn(book);
        });
    }

    @Override
    public int getItemCount() {
        return issuedBooks.size();
    }

    static class IssuedBookViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBookIcon;
        TextView tvBookTitle, tvBookAuthor, tvIssueDate, tvDueDate;
        Button btnReturnBook;

        public IssuedBookViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBookIcon = itemView.findViewById(R.id.ivBookIcon);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvIssueDate = itemView.findViewById(R.id.tvIssueDate);
            btnReturnBook = itemView.findViewById(R.id.btnReturnBook);
            tvDueDate = itemView.findViewById(R.id.tvDueDate); // Handles presence automatically
        }
    }
}