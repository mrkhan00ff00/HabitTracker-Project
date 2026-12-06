package com.habittracker.app.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.habittracker.app.fragments.HabitListFragment;

public class HabitTabsPagerAdapter extends FragmentStateAdapter {

    public HabitTabsPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return HabitListFragment.newInstance(position);
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
