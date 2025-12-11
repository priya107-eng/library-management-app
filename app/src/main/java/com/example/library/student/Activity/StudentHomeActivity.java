package com.example.library.student.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;


import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;
import com.airbnb.lottie.LottieAnimationView;


import com.example.library.R;
import com.example.library.student.adapters.StudentHomePagerAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class StudentHomeActivity extends AppCompatActivity {

    private static final String TAG = "StudentHomeActivity";
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private boolean redirected = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        // Connect toolbar and set as action bar
        Toolbar toolbar = findViewById(R.id.toolbarStudentHome);
        setSupportActionBar(toolbar);

        // Find and set up TabLayout and ViewPager2
        viewPager = findViewById(R.id.viewPagerStudentHome);
        tabLayout = findViewById(R.id.tabLayoutStudentHome);
        StudentHomePagerAdapter adapter = new StudentHomePagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Attach tabs to view pager with custom names
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText(getString(R.string.shelves)); break;
                case 1: tab.setText(getString(R.string.books)); break;
                case 2: tab.setText(getString(R.string.lend_borrow)); break;
                case 3: tab.setText(getString(R.string.wishlist)); break;
                default: tab.setText("");
            }
        }).attach();

        // ... inside onCreate():
        LottieAnimationView lottieAiChat = findViewById(R.id.lottie_ai_chat);
        lottieAiChat.setOnClickListener(v -> {
            Intent intent = new Intent(StudentHomeActivity.this, AiChatActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        redirected = false;
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        Log.d(TAG, "onStart - Current user: " + (currentUser != null ? currentUser.getEmail() : "NULL"));
        if (currentUser == null && !redirected) {
            Toast.makeText(this, "Please log in to continue", Toast.LENGTH_SHORT).show();
            redirectToLogin();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume - redirected: " + redirected + ", user: " +
                (FirebaseAuth.getInstance().getCurrentUser() != null
                        ? FirebaseAuth.getInstance().getCurrentUser().getEmail() : "NULL"));
        if (!redirected && FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            redirectToLogin();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_student_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search) {
            Intent intent = new Intent(this, SearchBooksActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_my_bookings) {
            Intent intent = new Intent(this, MyBookingsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
            redirectToLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void redirectToLogin() {
        if (redirected) return;
        redirected = true;
        Log.d(TAG, "redirectToLogin called");
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}