package com.example.library.student.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.library.student.fragments.ShelvesFragment;
import com.example.library.student.fragments.BooksFragment;
import com.example.library.student.fragments.LendBorrowFragment;
import com.example.library.student.fragments.WishlistFragment;

/**
 * PagerAdapter supplying student main navigation tabs:
 * 0 - Shelves
 * 1 - Books
 * 2 - Lend/Borrow
 * 3 - Wishlist
 */
public class StudentHomePagerAdapter extends FragmentStateAdapter {

    public static final int TAB_SHELVES = 0;
    public static final int TAB_BOOKS = 1;
    public static final int TAB_LEND_BORROW = 2;
    public static final int TAB_WISHLIST = 3;
    public static final int TAB_COUNT = 4;

    /**
     * Standard constructor for FragmentStateAdapter.
     * @param fragmentActivity Activity hosting the tabs
     */
    public StudentHomePagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_SHELVES:
                return new ShelvesFragment();
            case TAB_BOOKS:
                return new BooksFragment();
            case TAB_LEND_BORROW:
                return new LendBorrowFragment();
            case TAB_WISHLIST:
                return new WishlistFragment();
            default:
                // Defensive: fallback to Shelves tab on unknown position
                return new ShelvesFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}