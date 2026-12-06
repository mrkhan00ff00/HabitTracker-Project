package com.habittracker.app.activities;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.habittracker.app.R;
import com.habittracker.app.managers.ReminderManager;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.Habit;
import com.habittracker.app.repositories.HabitRepository;
import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.HabitConstants;

import java.util.Locale;

public class AddEditHabitActivity extends AppCompatActivity {

    private TextInputEditText etName, etDescription;
    private LinearLayout catHealth, catStudy, catMindset, catOther;
    private TextView tvSelectedGoal, tvReminderLabel, tvTitle;
    private SwitchCompat switchReminder;
    private AppCompatButton btnSave;

    private String selectedCategory = "Health";
    private String selectedGoal = "Daily (1 time per day)";
    private String reminderTime = "08:00";
    private long editingHabitId = -1L;

    private HabitRepository habitRepository;
    private SessionManager sessionManager;
    private ReminderManager reminderManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_habit);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.headerAddHabit), findViewById(R.id.scrollAddEditHabit));

        habitRepository = new HabitRepository(this);
        sessionManager = new SessionManager(this);
        reminderManager = new ReminderManager(this);

        tvTitle = findViewById(R.id.tvAddEditTitle);
        etName = findViewById(R.id.etHabitName);
        etDescription = findViewById(R.id.etHabitDescription);
        catHealth = findViewById(R.id.catHealth);
        catStudy = findViewById(R.id.catStudy);
        catMindset = findViewById(R.id.catMindset);
        catOther = findViewById(R.id.catOther);
        tvSelectedGoal = findViewById(R.id.tvSelectedGoal);
        tvReminderLabel = findViewById(R.id.tvReminderLabel);
        switchReminder = findViewById(R.id.switchReminder);
        btnSave = findViewById(R.id.btnSaveHabit);

        ImageButton btnBack = findViewById(R.id.btnBackAddHabit);
        btnBack.setOnClickListener(v -> finish());

        catHealth.setOnClickListener(v -> selectCategory("Health"));
        catStudy.setOnClickListener(v -> selectCategory("Study"));
        catMindset.setOnClickListener(v -> selectCategory("Mindset"));
        catOther.setOnClickListener(v -> selectCategory("Other"));

        findViewById(R.id.layoutGoalSelector).setOnClickListener(v -> showGoalPicker());

        switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (buttonView.isPressed()) {
                    showTimePicker();
                } else {
                    tvReminderLabel.setText("Set Reminder (" + reminderTime + ")");
                }
            } else {
                tvReminderLabel.setText("Reminder disabled");
            }
        });

        findViewById(R.id.layoutReminderTime).setOnClickListener(v -> {
            switchReminder.setChecked(true);
            showTimePicker();
        });

        editingHabitId = getIntent().getLongExtra(HabitConstants.EXTRA_HABIT_ID, -1L);
        if (editingHabitId > 0) {
            loadHabitForEdit(editingHabitId);
        } else {
            selectCategory("Health");
        }

        btnSave.setOnClickListener(v -> saveHabit());
    }

    private void loadHabitForEdit(long habitId) {
        Habit habit = habitRepository.getHabitById(habitId);
        if (habit == null) return;
        tvTitle.setText(R.string.edit_habit);
        btnSave.setText(R.string.update_habit);
        etName.setText(habit.getHabitName());
        etDescription.setText(habit.getDescription());
        selectCategory(habit.getCategory());
        selectedGoal = habit.getDailyGoal();
        tvSelectedGoal.setText(selectedGoal);

        if (habit.getReminderTime() != null && !habit.getReminderTime().isEmpty()) {
            reminderTime = habit.getReminderTime();
            switchReminder.setChecked(true);
            tvReminderLabel.setText("Set Reminder (" + reminderTime + ")");
        }
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        catHealth.setBackgroundResource("Health".equals(category) ? R.drawable.bg_card_selected_purple : R.drawable.bg_card_dark);
        catStudy.setBackgroundResource("Study".equals(category) ? R.drawable.bg_card_selected_purple : R.drawable.bg_card_dark);
        catMindset.setBackgroundResource("Mindset".equals(category) ? R.drawable.bg_card_selected_purple : R.drawable.bg_card_dark);
        catOther.setBackgroundResource("Other".equals(category) ? R.drawable.bg_card_selected_purple : R.drawable.bg_card_dark);
    }

    private void showGoalPicker() {
        final String[] goals = {
                "Daily (1 time per day)",
                "3 times per week",
                "5 times per week",
                "8 glasses per day",
                "30 minutes daily"
        };
        new AlertDialog.Builder(this)
                .setTitle("Select Habit Goal")
                .setItems(goals, (dialog, which) -> {
                    selectedGoal = goals[which];
                    tvSelectedGoal.setText(selectedGoal);
                })
                .show();
    }

    private void showTimePicker() {
        int hour = 8;
        int min = 0;
        if (reminderTime.contains(":")) {
            String[] p = reminderTime.split(":");
            try {
                hour = Integer.parseInt(p[0]);
                min = Integer.parseInt(p[1]);
            } catch (NumberFormatException ignored) {
            }
        }
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            reminderTime = String.format(Locale.US, "%02d:%02d", hourOfDay, minute);
            tvReminderLabel.setText("Set Reminder (" + reminderTime + ")");
        }, hour, min, true).show();
    }

    private void saveHabit() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            etName.setError("Please enter a habit name");
            etName.requestFocus();
            return;
        }

        Habit habit = editingHabitId > 0 ? habitRepository.getHabitById(editingHabitId) : new Habit();
        if (habit == null) habit = new Habit();

        habit.setUserId(sessionManager.getUserId());
        habit.setHabitName(name);
        habit.setDescription(desc.isEmpty() ? selectedGoal : desc);
        habit.setCategory(selectedCategory);
        habit.setIcon(HabitConstants.resolveIconForCategory(selectedCategory, name));
        habit.setDailyGoal(selectedGoal);
        habit.setReminderTime(switchReminder.isChecked() ? reminderTime : "");
        if (editingHabitId <= 0) {
            habit.setCreatedDate(DateUtils.getTodayIso());
        }
        habit.setActive(true);

        if (editingHabitId > 0) {
            habitRepository.updateHabit(habit);
            if (switchReminder.isChecked()) {
                reminderManager.scheduleHabitReminder(habit);
            } else {
                reminderManager.cancelHabitReminder(habit.getHabitId());
            }
            Toast.makeText(this, "Habit updated", Toast.LENGTH_SHORT).show();
        } else {
            long newId = habitRepository.insertHabit(habit);
            habit.setHabitId(newId);
            if (newId > 0 && switchReminder.isChecked()) {
                reminderManager.scheduleHabitReminder(habit);
            }
            Toast.makeText(this, "Habit saved!", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
