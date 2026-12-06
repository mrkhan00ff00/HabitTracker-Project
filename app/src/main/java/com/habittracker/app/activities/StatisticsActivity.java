package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.adapters.HabitStatAdapter;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.HabitStatItem;
import com.habittracker.app.repositories.HabitRepository;
import com.habittracker.app.utilities.BottomNavHelper;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.HabitConstants;
import com.habittracker.app.views.CircularProgressRingView;

import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    private int currentDaysWindow = 30;
    private TextView tabWeek, tabMonth, tabYear;
    private CircularProgressRingView progressRing;
    private TextView tvOverallPercent, tvDone, tvMissed, tvTotal, tvTrend;
    private HabitStatAdapter statAdapter;

    private HabitRepository habitRepository;
    private SessionManager sessionManager;
    private List<HabitStatItem> currentItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        habitRepository = new HabitRepository(this);
        sessionManager = new SessionManager(this);

        tabWeek = findViewById(R.id.tabWeek);
        tabMonth = findViewById(R.id.tabMonth);
        tabYear = findViewById(R.id.tabYear);
        progressRing = findViewById(R.id.circularProgressChart);
        tvOverallPercent = findViewById(R.id.tvOverallProgressPercent);
        tvDone = findViewById(R.id.tvStatsDoneCount);
        tvMissed = findViewById(R.id.tvStatsMissedCount);
        tvTotal = findViewById(R.id.tvStatsTotalCount);
        tvTrend = findViewById(R.id.tvStatsTrend);

        RecyclerView rvBreakdown = findViewById(R.id.rvHabitBreakdown);
        rvBreakdown.setLayoutManager(new LinearLayoutManager(this));
        statAdapter = new HabitStatAdapter(this, item -> openHabitDetails(item.getHabitId()));
        rvBreakdown.setAdapter(statAdapter);

        tabWeek.setOnClickListener(v -> selectWindow(7));
        tabMonth.setOnClickListener(v -> selectWindow(30));
        tabYear.setOnClickListener(v -> selectWindow(365));

        findViewById(R.id.btnViewDetailsStats).setOnClickListener(v -> {
            if (currentItems != null && !currentItems.isEmpty()) {
                openHabitDetails(currentItems.get(0).getHabitId());
            }
        });

        BottomNavHelper.setup(this, BottomNavHelper.TAB_STATS);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.headerStats), findViewById(R.id.includeBottomNav));
        selectWindow(30);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void selectWindow(int daysWindow) {
        currentDaysWindow = daysWindow;

        tabWeek.setBackground(daysWindow == 7 ? ContextCompat.getDrawable(this, R.drawable.bg_tab_pill_selected) : null);
        tabMonth.setBackground(daysWindow == 30 ? ContextCompat.getDrawable(this, R.drawable.bg_tab_pill_selected) : null);
        tabYear.setBackground(daysWindow == 365 ? ContextCompat.getDrawable(this, R.drawable.bg_tab_pill_selected) : null);

        int white = ContextCompat.getColor(this, R.color.text_white);
        int muted = ContextCompat.getColor(this, R.color.text_secondary);
        tabWeek.setTextColor(daysWindow == 7 ? white : muted);
        tabMonth.setTextColor(daysWindow == 30 ? white : muted);
        tabYear.setTextColor(daysWindow == 365 ? white : muted);

        loadStats();
    }

    private void loadStats() {
        long userId = sessionManager.getUserId();
        int[] stats = habitRepository.getPeriodStats(userId, currentDaysWindow);
        int done = stats[0];
        int missed = stats[1];
        int total = stats[2];
        int percent = stats[3];

        tvOverallPercent.setText(percent + "%");
        tvDone.setText(String.valueOf(done));
        tvMissed.setText(String.valueOf(missed));
        tvTotal.setText(String.valueOf(total));
        progressRing.setProgressAnimated(percent);

        String windowLabel = currentDaysWindow == 7 ? "this week" : (currentDaysWindow == 30 ? "last 30 days" : "this year");
        tvTrend.setText("↑ " + percent + "% completion rate over " + windowLabel);

        currentItems = habitRepository.getHabitBreakdownStats(userId, currentDaysWindow);
        statAdapter.setItems(currentItems);
    }

    private void openHabitDetails(long habitId) {
        Intent intent = new Intent(StatisticsActivity.this, HabitDetailsActivity.class);
        intent.putExtra(HabitConstants.EXTRA_HABIT_ID, habitId);
        startActivity(intent);
    }
}
