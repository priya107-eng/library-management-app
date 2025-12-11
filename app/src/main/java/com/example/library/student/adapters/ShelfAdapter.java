package com.example.library.student.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.models.Shelf;
import com.example.library.student.Activity.BooksListActivity;

import java.util.List;

public class ShelfAdapter extends RecyclerView.Adapter<ShelfAdapter.ShelfViewHolder> {

    private final List<Shelf> shelfList;
    private final Context context;

    public ShelfAdapter(Context context, List<Shelf> shelfList) {
        this.context = context;
        this.shelfList = shelfList != null ? shelfList : new java.util.ArrayList<>();
    }

    @NonNull
    @Override
    public ShelfViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shelf, parent, false);
        return new ShelfViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShelfViewHolder holder, int position) {
        Shelf shelf = shelfList.get(position);
        if (shelf == null) return;

        String departmentName = shelf.getDepartmentName() != null
                ? shelf.getDepartmentName()
                : holder.itemView.getContext().getString(R.string.unknown_department);
        holder.tvShelfName.setText(departmentName);
        holder.tvShelfName.setTextColor(Color.parseColor("#2d3436"));
        holder.tvShelfName.setTextSize(18f);

        holder.tvShelfCount.setText(
                holder.itemView.getContext().getString(R.string.books_count, shelf.getBookCount())
        );

        DepartmentStyle style = getDepartmentStyle(departmentName);
        holder.tvShelfEmoji.setText(style.emoji);
        holder.cardView.setCardBackgroundColor(style.color);

        holder.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BooksListActivity.class);
            intent.putExtra("DEPARTMENT_NAME", shelf.getDepartmentName());
            if (!(context instanceof android.app.Activity)) {
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return shelfList != null ? shelfList.size() : 0;
    }

    private DepartmentStyle getDepartmentStyle(String departmentName) {
        String emoji = "📚";
        int color = Color.parseColor("#ffe066");
        if (departmentName != null) {
            switch (departmentName.trim().toUpperCase()) {
                case "IT":    emoji = "💻"; color = Color.parseColor("#d0f2ff"); break;
                case "CSE":   emoji = "🖥"; color = Color.parseColor("#ede7f6"); break;
                case "ECE":   emoji = "📡"; color = Color.parseColor("#fff3e0"); break;
                case "EEE":   emoji = "⚡";  color = Color.parseColor("#ffebee"); break;
                case "MECH":  emoji = "🔧"; color = Color.parseColor("#e0f7fa"); break;
                case "CIVIL": emoji = "🏗"; color = Color.parseColor("#f1f8e9"); break;
                case "AIDS":  emoji = "🤖"; color = Color.parseColor("#e3f2fd"); break;
            }
        }
        return new DepartmentStyle(emoji, color);
    }

    private static class DepartmentStyle {
        final String emoji;
        final int color;
        DepartmentStyle(String emoji, int color) {
            this.emoji = emoji;
            this.color = color;
        }
    }

    static class ShelfViewHolder extends RecyclerView.ViewHolder {
        final TextView tvShelfEmoji, tvShelfName, tvShelfCount;
        final CardView cardView;
        ShelfViewHolder(@NonNull View itemView) {
            super(itemView);
            tvShelfEmoji = itemView.findViewById(R.id.tvShelfEmoji);
            tvShelfName = itemView.findViewById(R.id.tvShelfName);
            tvShelfCount = itemView.findViewById(R.id.tvShelfCount);
            cardView = (CardView) itemView;
        }
    }
}