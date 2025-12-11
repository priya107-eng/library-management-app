package com.example.library.student.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.library.R;
import com.example.library.student.models.Book;

import java.util.ArrayList;
import java.util.List;

public class SearchBooksAdapter extends RecyclerView.Adapter<SearchBooksAdapter.SearchBookViewHolder> {

    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    private final List<Book> searchResults = new ArrayList<>();
    private final OnBookClickListener listener;

    public SearchBooksAdapter(OnBookClickListener listener) {
        this.listener = listener;
    }

    /** Sets and updates the search result list */
    public void setSearchResults(List<Book> newResults) {
        searchResults.clear();
        if (newResults != null) searchResults.addAll(newResults);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SearchBookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book_card2, parent, false);
        return new SearchBookViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchBookViewHolder holder, int position) {
        Book book = searchResults.get(position);
        if (book == null) return;

        holder.tvBookTitle.setText(book.getTitle() != null ? book.getTitle() : "Untitled");
        holder.tvBookAuthor.setText(book.getAuthor() != null && !book.getAuthor().isEmpty()
                ? "by " + book.getAuthor() : "");
        holder.tvBookDept.setText(book.getDepartment() != null && !book.getDepartment().isEmpty()
                ? "Department: " + book.getDepartment() : "");

        if (book.getImageUrl() != null && !book.getImageUrl().isEmpty()) {
            Glide.with(holder.imgBookCover.getContext())
                    .load(book.getImageUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(holder.imgBookCover);
        } else {
            holder.imgBookCover.setImageResource(R.drawable.ic_book_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onBookClick(book);
        });
    }

    @Override
    public int getItemCount() {
        return searchResults.size();
    }

    static class SearchBookViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgBookCover;
        final TextView tvBookTitle, tvBookAuthor, tvBookDept;

        SearchBookViewHolder(@NonNull View view) {
            super(view);
            imgBookCover = view.findViewById(R.id.imgBookCover);
            tvBookTitle  = view.findViewById(R.id.tvBookTitle);
            tvBookAuthor = view.findViewById(R.id.tvBookAuthor);
            tvBookDept   = view.findViewById(R.id.tvBookDept);
        }
    }
}