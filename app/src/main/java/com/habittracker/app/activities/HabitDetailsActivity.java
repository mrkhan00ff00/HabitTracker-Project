package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.adapters.ActivityHistoryAdapter;
import com.habittracker.app.managers.ReminderManager;
import com.habittracker.app.models.Habit;
import com.habittracker.app.repositories.HabitRepository;
import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.HabitConstants;

public class HabitDetailsActivity extends AppCompatActivity {

    private long habitId;
    private Habit currentHabit;
    private HabitRepository habitRepository;

    private ImageView imgIcon;
    private TextView tvTitle, tvGoal, tvDesc, tvStreak, tvTotalDone, tvSuccessRate, tvBestStreak;
    private AppCompatButton btnMarkDone;
    private ActivityHistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_details);

        habitRepository = new HabitRepository(this);
        habitId = getIntent().getLongExtra(HabitConstants.EXTRA_HABIT_ID, -1L);
        if (habitId <= 0) {
            finish();
            return;
        }

        imgIcon = findViewById(R.id.imgDetailsIcon);
        tvTitle = findViewById(R.id.tvDetailsTitle);
        tvGoal = findViewById(R.id.tvDetailsGoal);
        tvDesc = findViewById(R.id.tvDetailsDescription);
        tvStreak = findViewById(R.id.tvDetailsStreak);
        tvTotalDone = findViewById(R.id.tvDetailsTotalDone);
        tvSuccessRate = findViewById(R.id.tvDetailsSuccessRate);
        tvBestStreak = findViewById(R.id.tvBestStreakBadge);
        btnMarkDone = findViewById(R.id.btnMarkAsDone);

        RecyclerView rvHistory = findViewById(R.id.rvActivityHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new ActivityHistoryAdapter(this);
        rvHistory.setAdapter(historyAdapter);

        findViewById(R.id.btnBackDetails).setOnClickListener(v -> finish());
        findViewById(R.id.btnShareHabit).setOnClickListener(v -> shareHabitProgress());

        findViewById(R.id.btnEditFromDetails).setOnClickListener(v -> {
            Intent intent = new Intent(HabitDetailsActivity.this, AddEditHabitActivity.class);
            intent.putExtra(HabitConstants.EXTRA_HABIT_ID, habitId);
            startActivity(intent);
        });

        findViewById(R.id.btnDeleteFromDetails).setOnClickListener(v -> confirmDelete());

        btnMarkDone.setOnClickListener(v -> {
            boolean nowDone = habitRepository.toggleHabitCompletion(habitId, DateUtils.getTodayIso());
            Toast.makeText(this, nowDone ? "Marked as Done today!" : "Unmarked for today", Toast.LENGTH_SHORT).show();
            loadDetails();
        });

        EdgeToEdgeHelper.applyWithBottomMargin(this, findViewById(R.id.headerDetails), btnMarkDone);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDetails();
    }

    private void loadDetails() {
        currentHabit = habitRepository.getHabitById(habitId);
        if (currentHabit == null) {
            finish();
            return;
        }

        imgIcon.setImageResource(HabitConstants.resolveIconRes(currentHabit.getIcon()));
        tvTitle.setText(currentHabit.getHabitName());
        tvGoal.setText("Goal: " + currentHabit.getDailyGoal());
        tvDesc.setText("Category: " + currentHabit.getCategory()
                + (currentHabit.getDescription() != null && !currentHabit.getDescription().isEmpty()
                ? " • " + currentHabit.getDescription() : ""));

        int streak = habitRepository.getCurrentStreakForHabit(habitId);
        int bestStreak = habitRepository.getBestStreakForHabit(habitId);
        int totalDone = habitRepository.getCompletedCountForHabit(habitId);
        int rate = Math.min(100, Math.round((totalDone * 100f) / 30f));

        tvStreak.setText(String.valueOf(streak));
        tvTotalDone.setText(String.valueOf(totalDone));
        tvSuccessRate.setText(rate + "%");
        tvBestStreak.setText("Best Streak: " + bestStreak + "d");

        btnMarkDone.setText(currentHabit.isCompletedToday() ? "✓  Completed Today" : "✓  Mark as Done");
        historyAdapter.setItems(habitRepository.getHabitHistory(habitId, 14));
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Habit")
                .setMessage("Are you sure you want to delete this habit and all its completion history?")
                .setPositiveButton("Delete", (d, w) -> {
                    new ReminderManager(this).cancelHabitReminder(habitId);
                    habitRepository.deleteHabit(habitId);
                    Toast.makeText(this, "Habit deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void shareHabitProgress() {
        if (currentHabit == null) return;
        String summary = "My Habit Tracker Progress — " + currentHabit.getHabitName()
                + " | Current Streak: " + tvStreak.getText()
                + " days | Total Done: " + tvTotalDone.getText();
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, summary);
        startActivity(Intent.createChooser(share, "Share Habit Progress"));
    }
}
