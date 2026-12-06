package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.adapters.CalendarAdapter;
import com.habittracker.app.adapters.HabitAdapter;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.CalendarDay;
import com.habittracker.app.models.Habit;
import com.habittracker.app.repositories.HabitRepository;
import com.habittracker.app.utilities.BottomNavHelper;
import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.HabitConstants;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CalendarActivity extends AppCompatActivity implements HabitAdapter.OnHabitInteractionListener {

    private final Calendar currentMonth = Calendar.getInstance();
    private String selectedIsoDate;

    private TextView tvMonthYear, tvSelectedDateTitle, tvSelectedDateStatus;
    private CalendarAdapter calendarAdapter;
    private HabitAdapter habitAdapter;

    private HabitRepository habitRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        habitRepository = new HabitRepository(this);
        sessionManager = new SessionManager(this);
        selectedIsoDate = DateUtils.getTodayIso();

        tvMonthYear = findViewById(R.id.tvMonthYear);
        tvSelectedDateTitle = findViewById(R.id.tvSelectedDateTitle);
        tvSelectedDateStatus = findViewById(R.id.tvSelectedDateStatus);

        RecyclerView rvCalendar = findViewById(R.id.rvCalendarDays);
        rvCalendar.setLayoutManager(new GridLayoutManager(this, 7));
        calendarAdapter = new CalendarAdapter(this, day -> {
            selectedIsoDate = day.getFullDate();
            loadHabitsForSelectedDate();
        });
        rvCalendar.setAdapter(calendarAdapter);

        RecyclerView rvCalendarHabits = findViewById(R.id.rvCalendarHabits);
        rvCalendarHabits.setLayoutManager(new LinearLayoutManager(this));
        habitAdapter = new HabitAdapter(this, this, true, false);
        rvCalendarHabits.setAdapter(habitAdapter);

        ImageButton btnPrev = findViewById(R.id.btnPrevMonth);
        ImageButton btnNext = findViewById(R.id.btnNextMonth);

        btnPrev.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            renderMonthGrid();
        });

        btnNext.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            renderMonthGrid();
        });

        findViewById(R.id.btnCalendarViewAll).setOnClickListener(v ->
                startActivity(new Intent(CalendarActivity.this, StatisticsActivity.class)));

        BottomNavHelper.setup(this, BottomNavHelper.TAB_CALENDAR);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.headerCalendar), findViewById(R.id.includeBottomNav));
        renderMonthGrid();
        loadHabitsForSelectedDate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderMonthGrid();
        loadHabitsForSelectedDate();
    }

    private void renderMonthGrid() {
        tvMonthYear.setText(DateUtils.formatMonthYear(currentMonth));

        Calendar cal = (Calendar) currentMonth.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sun
        int maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        String yearMonthPrefix = String.format(Locale.US, "%04d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);
        Set<String> completedDates = habitRepository.getCompletedDatesInMonth(
                sessionManager.getUserId(), yearMonthPrefix);

        List<CalendarDay> days = new ArrayList<>();
        for (int i = 0; i < firstDayOfWeek; i++) {
            days.add(new CalendarDay(0, null, false, false));
        }

        for (int d = 1; d <= maxDays; d++) {
            String fullDate = String.format(Locale.US, "%s-%02d", yearMonthPrefix, d);
            boolean hasCompletion = completedDates.contains(fullDate);
            boolean isSelected = fullDate.equals(selectedIsoDate);
            days.add(new CalendarDay(d, fullDate, hasCompletion, isSelected));
        }
        calendarAdapter.setDays(days);
    }

    private void loadHabitsForSelectedDate() {
        tvSelectedDateTitle.setText(DateUtils.formatDisplay(selectedIsoDate));
        List<Habit> habits = habitRepository.getActiveHabitsForUserOnDate(
                sessionManager.getUserId(), selectedIsoDate);
        int done = 0;
        for (Habit h : habits) {
            if (h.isCompletedToday()) done++;
        }
        int pct = habits.isEmpty() ? 0 : Math.round((done * 100f) / habits.size());
        tvSelectedDateStatus.setText(done + " / " + habits.size() + " Completed (" + pct + "%)");
        habitAdapter.setHabits(habits);
    }

    @Override
    public void onHabitClick(Habit habit) {
        Intent intent = new Intent(this, HabitDetailsActivity.class);
        intent.putExtra(HabitConstants.EXTRA_HABIT_ID, habit.getHabitId());
        startActivity(intent);
    }

    @Override
    public void onToggleComplete(Habit habit) {
        boolean done = habitRepository.toggleHabitCompletion(habit.getHabitId(), selectedIsoDate);
        Toast.makeText(this,
                done ? "Marked completed for " + DateUtils.formatDisplay(selectedIsoDate) : "Completion removed",
                Toast.LENGTH_SHORT).show();
        renderMonthGrid();
        loadHabitsForSelectedDate();
    }

    @Override
    public void onEditHabit(Habit habit) {
    }

    @Override
    public void onDeleteHabit(Habit habit) {
    }
}
