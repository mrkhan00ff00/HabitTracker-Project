package com.habittracker.app.utilities;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.habittracker.app.R;
import com.habittracker.app.activities.CalendarActivity;
import com.habittracker.app.activities.MainActivity;
import com.habittracker.app.activities.SettingsActivity;
import com.habittracker.app.activities.StatisticsActivity;

public final class BottomNavHelper {
    public static final int TAB_HOME = 0;
    public static final int TAB_CALENDAR = 1;
    public static final int TAB_STATS = 2;
    public static final int TAB_SETTINGS = 3;

    private BottomNavHelper() {
    }

    public static void setup(Activity activity, int activeTab) {
        View navHome = activity.findViewById(R.id.navHome);
        View navCalendar = activity.findViewById(R.id.navCalendar);
        View navStats = activity.findViewById(R.id.navStats);
        View navSettings = activity.findViewById(R.id.navSettings);

        ImageView iconHome = activity.findViewById(R.id.iconNavHome);
        ImageView iconCalendar = activity.findViewById(R.id.iconNavCalendar);
        ImageView iconStats = activity.findViewById(R.id.iconNavStats);
        ImageView iconSettings = activity.findViewById(R.id.iconNavSettings);

        TextView labelHome = activity.findViewById(R.id.labelNavHome);
        TextView labelCalendar = activity.findViewById(R.id.labelNavCalendar);
        TextView labelStats = activity.findViewById(R.id.labelNavStats);
        TextView labelSettings = activity.findViewById(R.id.labelNavSettings);

        int activeColor = ContextCompat.getColor(activity, R.color.purple_glow);
        int inactiveColor = ContextCompat.getColor(activity, R.color.text_secondary);

        setTabTint(iconHome, labelHome, activeTab == TAB_HOME ? activeColor : inactiveColor);
        setTabTint(iconCalendar, labelCalendar, activeTab == TAB_CALENDAR ? activeColor : inactiveColor);
        setTabTint(iconStats, labelStats, activeTab == TAB_STATS ? activeColor : inactiveColor);
        setTabTint(iconSettings, labelSettings, activeTab == TAB_SETTINGS ? activeColor : inactiveColor);

        navHome.setOnClickListener(v -> {
            if (activeTab != TAB_HOME) {
                Intent intent = new Intent(activity, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        navCalendar.setOnClickListener(v -> {
            if (activeTab != TAB_CALENDAR) {
                Intent intent = new Intent(activity, CalendarActivity.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        navStats.setOnClickListener(v -> {
            if (activeTab != TAB_STATS) {
                Intent intent = new Intent(activity, StatisticsActivity.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        navSettings.setOnClickListener(v -> {
            if (activeTab != TAB_SETTINGS) {
                Intent intent = new Intent(activity, SettingsActivity.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
    }

    private static void setTabTint(ImageView icon, TextView label, int color) {
        if (icon != null) icon.setColorFilter(color);
        if (label != null) label.setTextColor(color);
    }
}
