package com.habittracker.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.activities.AddEditHabitActivity;
import com.habittracker.app.activities.HabitDetailsActivity;
import com.habittracker.app.activities.MainActivity;
import com.habittracker.app.adapters.HabitAdapter;
import com.habittracker.app.managers.ReminderManager;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.Habit;
import com.habittracker.app.repositories.HabitRepository;
import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.HabitConstants;

import java.util.ArrayList;
import java.util.List;

public class HabitListFragment extends Fragment implements HabitAdapter.OnHabitInteractionListener {

    private static final String ARG_TAB_TYPE = "arg_tab_type";
    public static final int TAB_DAILY = 0;
    public static final int TAB_WEEKLY = 1;
    public static final int TAB_COMPLETED = 2;

    private int tabType = TAB_DAILY;
    private RecyclerView rvHabits;
    private TextView tvEmpty;
    private HabitAdapter adapter;
    private HabitRepository habitRepository;
    private SessionManager sessionManager;

    public static HabitListFragment newInstance(int tabType) {
        HabitListFragment fragment = new HabitListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TAB_TYPE, tabType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tabType = getArguments().getInt(ARG_TAB_TYPE, TAB_DAILY);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_habit_list, container, false);
        rvHabits = view.findViewById(R.id.rvHabits);
        tvEmpty = view.findViewById(R.id.tvEmptyHabits);

        habitRepository = new HabitRepository(requireContext());
        sessionManager = new SessionManager(requireContext());

        adapter = new HabitAdapter(requireContext(), this, false, true);
        rvHabits.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHabits.setAdapter(adapter);
        registerForContextMenu(rvHabits);

        loadHabits();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHabits();
    }

    public void loadHabits() {
        if (!isAdded() || habitRepository == null) return;
        List<Habit> all = habitRepository.getActiveHabitsForUserOnDate(
                sessionManager.getUserId(),
                DateUtils.getTodayIso()
        );
        List<Habit> filtered = new ArrayList<>();
        for (Habit h : all) {
            if (tabType == TAB_DAILY) {
                filtered.add(h);
            } else if (tabType == TAB_WEEKLY) {
                String goal = h.getDailyGoal() != null ? h.getDailyGoal().toLowerCase() : "";
                if (goal.contains("week") || goal.contains("times")) {
                    filtered.add(h);
                }
            } else if (tabType == TAB_COMPLETED) {
                if (h.isCompletedToday()) {
                    filtered.add(h);
                }
            }
        }
        adapter.setHabits(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onHabitClick(Habit habit) {
        Intent intent = new Intent(requireContext(), HabitDetailsActivity.class);
        intent.putExtra(HabitConstants.EXTRA_HABIT_ID, habit.getHabitId());
        startActivity(intent);
    }

    @Override
    public void onToggleComplete(Habit habit) {
        boolean nowDone = habitRepository.toggleHabitCompletion(habit.getHabitId(), DateUtils.getTodayIso());
        Toast.makeText(requireContext(),
                nowDone ? habit.getHabitName() + " completed!" : habit.getHabitName() + " unmarked",
                Toast.LENGTH_SHORT).show();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refreshDashboardAndTabs();
        } else {
            loadHabits();
        }
    }

    @Override
    public void onEditHabit(Habit habit) {
        Intent intent = new Intent(requireContext(), AddEditHabitActivity.class);
        intent.putExtra(HabitConstants.EXTRA_HABIT_ID, habit.getHabitId());
        startActivity(intent);
    }

    @Override
    public void onDeleteHabit(Habit habit) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Habit")
                .setMessage("Delete \"" + habit.getHabitName() + "\" and its history?")
                .setPositiveButton("Delete", (d, w) -> {
                    new ReminderManager(requireContext()).cancelHabitReminder(habit.getHabitId());
                    habitRepository.deleteHabit(habit.getHabitId());
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).refreshDashboardAndTabs();
                    } else {
                        loadHabits();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!isResumed() || adapter == null) return super.onContextItemSelected(item);
        Habit selected = adapter.getContextSelectedHabit();
        if (selected == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.ctx_edit_habit) {
            onEditHabit(selected);
            return true;
        } else if (id == R.id.ctx_delete_habit) {
            onDeleteHabit(selected);
            return true;
        } else if (id == R.id.ctx_view_details) {
            onHabitClick(selected);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
