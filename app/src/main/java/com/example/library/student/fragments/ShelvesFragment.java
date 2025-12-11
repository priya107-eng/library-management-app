package com.example.library.student.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.library.R;
import com.example.library.student.adapters.ShelfAdapter;
import com.example.library.student.models.Shelf;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ShelvesFragment extends Fragment {

    private RecyclerView recyclerViewShelves;
    private ShelfAdapter shelfAdapter;
    private final List<Shelf> shelfList = new ArrayList<>();
    private FirebaseFirestore db;
    private final String[] departments = {"CIVIL", "IT", "CSE", "ECE", "MECH", "EEE", "AIDS"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_shelves, container, false);

        recyclerViewShelves = view.findViewById(R.id.recyclerViewShelves);
        recyclerViewShelves.setLayoutManager(new GridLayoutManager(getContext(), 2));
        shelfAdapter = new ShelfAdapter(requireContext(), shelfList);
        recyclerViewShelves.setAdapter(shelfAdapter);

        db = FirebaseFirestore.getInstance();
        loadShelvesAndBooks();

        return view;
    }

    /** Loads all shelves (departments) and their corresponding book counts */
    private void loadShelvesAndBooks() {
        shelfList.clear();
        shelfAdapter.notifyDataSetChanged();

        AtomicInteger loadedCount = new AtomicInteger(0);
        for (String dept : departments) {
            db.collection("departments")
                    .document(dept)
                    .collection("books")
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        int count = querySnapshot != null ? querySnapshot.size() : 0;
                        shelfList.add(new Shelf(dept, count));
                        notifyIfAllLoaded(loadedCount.incrementAndGet());
                    })
                    .addOnFailureListener(e -> {
                        showToast("Failed to load " + dept + " books: " + e.getMessage());
                        shelfList.add(new Shelf(dept, 0));
                        notifyIfAllLoaded(loadedCount.incrementAndGet());
                    });
        }
    }

    /** Notify adapter only when all async requests complete */
    private void notifyIfAllLoaded(int countLoaded) {
        if (countLoaded == departments.length) {
            // Sort alphabetically (by department name) using Java 8 lambda
            Collections.sort(shelfList, (s1, s2) -> s1.getDepartmentName().compareToIgnoreCase(s2.getDepartmentName()));
            shelfAdapter.notifyDataSetChanged();
        }
    }

    private void showToast(String msg) {
        if (getContext() != null && isAdded()) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}