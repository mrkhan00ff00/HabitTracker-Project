package com.habittracker.app.activities;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.habittracker.app.R;
import com.habittracker.app.adapters.HabitTabsPagerAdapter;
import com.habittracker.app.fragments.HabitListFragment;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.Habit;
import com.habittracker.app.repositories.HabitRepository;
import com.habittracker.app.utilities.BottomNavHelper;
import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.HabitConstants;

import java.util.List;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final int REQ_NOTIF_PERMISSION = 1001;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TextView tvProgressPercent, tvProgressSummary, tvHomeStreak, tvHomeTotalDays, tvHomeAvgProgress;
    private ProgressBar progressToday;
    private ViewPager2 viewPagerHabits;
    private TabLayout tabLayoutHabits;

    private HabitRepository habitRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            goToLogin();
            return;
        }
        setContentView(R.layout.activity_main);

        habitRepository = new HabitRepository(this);

        Toolbar toolbar = findViewById(R.id.toolbarHome);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.setDrawerIndicatorEnabled(false);

        ImageButton btnDrawerMenu = findViewById(R.id.btnDrawerMenu);
        btnDrawerMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        ImageButton btnBell = findViewById(R.id.btnNotificationBell);
        btnBell.setOnClickListener(v -> {
            Toast.makeText(this,
                    sessionManager.isNotificationsEnabled()
                            ? "Habit reminders are active"
                            : "Reminders are currently paused in Settings",
                    Toast.LENGTH_SHORT).show();
        });

        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvProgressSummary = findViewById(R.id.tvProgressSummary);
        tvHomeStreak = findViewById(R.id.tvHomeStreak);
        tvHomeTotalDays = findViewById(R.id.tvHomeTotalDays);
        tvHomeAvgProgress = findViewById(R.id.tvHomeAvgProgress);
        progressToday = findViewById(R.id.progressToday);

        tabLayoutHabits = findViewById(R.id.tabLayoutHabits);
        viewPagerHabits = findViewById(R.id.viewPagerHabits);
        HabitTabsPagerAdapter pagerAdapter = new HabitTabsPagerAdapter(this);
        viewPagerHabits.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayoutHabits, viewPagerHabits, (tab, position) -> {
            if (position == 0) tab.setText(R.string.tab_daily);
            else if (position == 1) tab.setText(R.string.tab_weekly);
            else tab.setText(R.string.tab_completed);
        }).attach();

        AppCompatButton btnAddHabit = findViewById(R.id.btnAddHabit);
        btnAddHabit.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddEditHabitActivity.class)));

        TextView tvSeeAll = findViewById(R.id.tvSeeAllHabits);
        tvSeeAll.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, StatisticsActivity.class)));

        BottomNavHelper.setup(this, BottomNavHelper.TAB_HOME);
        EdgeToEdgeHelper.apply(this, toolbar, findViewById(R.id.includeBottomNav));
        updateDrawerHeader();
        requestNotificationPermissionIfNeeded();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!sessionManager.isLoggedIn()) {
            goToLogin();
            return;
        }
        updateDrawerHeader();
        refreshDashboardAndTabs();
    }

    public void refreshDashboardAndTabs() {
        long userId = sessionManager.getUserId();
        List<Habit> habits = habitRepository.getActiveHabitsForUserOnDate(userId, DateUtils.getTodayIso());
        int total = habits.size();
        int done = 0;
        for (Habit h : habits) {
            if (h.isCompletedToday()) done++;
        }
        int percent = total > 0 ? Math.round((done * 100f) / total) : 0;

        tvProgressPercent.setText(percent + "%");
        tvProgressSummary.setText(done + " of " + total + " habits done");

        ObjectAnimator anim = ObjectAnimator.ofInt(progressToday, "progress", progressToday.getProgress(), percent);
        anim.setDuration(550);
        anim.start();

        int streak = habitRepository.getOverallCurrentStreak(userId);
        int totalDays = habitRepository.getTotalActiveCompletionDays(userId);
        int[] monthStats = habitRepository.getPeriodStats(userId, 30);

        tvHomeStreak.setText(String.valueOf(streak));
        tvHomeTotalDays.setText(String.valueOf(totalDays));
        tvHomeAvgProgress.setText(monthStats[3] + "%");

        for (Fragment f : getSupportFragmentManager().getFragments()) {
            if (f instanceof HabitListFragment) {
                ((HabitListFragment) f).loadHabits();
            }
        }
    }

    private void updateDrawerHeader() {
        if (navigationView != null && navigationView.getHeaderCount() > 0) {
            View header = navigationView.getHeaderView(0);
            if (header != null) {
                TextView tvName = header.findViewById(R.id.tvDrawerName);
                TextView tvEmail = header.findViewById(R.id.tvDrawerEmail);
                if (tvName != null) tvName.setText(sessionManager.getUserName());
                if (tvEmail != null) tvEmail.setText(sessionManager.getUserEmail());
            }
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF_PERMISSION);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIF_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Habit reminder notifications enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notifications denied. Enable them in Settings to receive habit reminders.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_opt_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.menu_opt_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.menu_opt_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.menu_opt_logout) {
            logoutUser();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        drawerLayout.closeDrawer(GravityCompat.START);
        if (id == R.id.drawer_home) {
            return true;
        } else if (id == R.id.drawer_add_habit) {
            startActivity(new Intent(this, AddEditHabitActivity.class));
        } else if (id == R.id.drawer_calendar) {
            startActivity(new Intent(this, CalendarActivity.class));
        } else if (id == R.id.drawer_statistics) {
            startActivity(new Intent(this, StatisticsActivity.class));
        } else if (id == R.id.drawer_habit_details) {
            List<Habit> active = habitRepository.getActiveHabitsForUserOnDate(
                    sessionManager.getUserId(), DateUtils.getTodayIso());
            if (!active.isEmpty()) {
                Intent detailsIntent = new Intent(this, HabitDetailsActivity.class);
                detailsIntent.putExtra(HabitConstants.EXTRA_HABIT_ID, active.get(0).getHabitId());
                startActivity(detailsIntent);
            } else {
                Toast.makeText(this, "Create a habit first to view details", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.drawer_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.drawer_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.drawer_about) {
            startActivity(new Intent(this, AboutActivity.class));
        } else if (id == R.id.drawer_logout) {
            logoutUser();
        }
        return true;
    }

    private void logoutUser() {
        sessionManager.logout();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
