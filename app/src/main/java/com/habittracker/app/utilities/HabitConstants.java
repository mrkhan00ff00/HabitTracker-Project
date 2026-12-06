package com.habittracker.app.utilities;

import com.habittracker.app.R;

public final class HabitConstants {
    public static final String EXTRA_HABIT_ID = "extra_habit_id";
    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_RESET_CODE = "extra_reset_code";

    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_MISSED = "MISSED";

    public static final String ICON_WATER = "water";
    public static final String ICON_BOOK = "book";
    public static final String ICON_DUMBBELL = "dumbbell";
    public static final String ICON_MOON = "moon";

    private HabitConstants() {
    }

    public static int resolveIconRes(String iconKey) {
        if (iconKey == null) return R.drawable.ic_target_small;
        switch (iconKey) {
            case ICON_WATER:
                return R.drawable.ic_water_drop;
            case ICON_BOOK:
                return R.drawable.ic_book_open;
            case ICON_DUMBBELL:
                return R.drawable.ic_dumbbell;
            case ICON_MOON:
                return R.drawable.ic_moon_sleep;
            default:
                return R.drawable.ic_category_health;
        }
    }

    public static String resolveIconForCategory(String category, String habitName) {
        String lower = habitName != null ? habitName.toLowerCase() : "";
        if (lower.contains("water") || lower.contains("drink") || lower.contains("hydrate")) {
            return ICON_WATER;
        }
        if (lower.contains("read") || lower.contains("book") || lower.contains("study")) {
            return ICON_BOOK;
        }
        if (lower.contains("sleep") || lower.contains("bed") || lower.contains("meditat")) {
            return ICON_MOON;
        }
        if (lower.contains("exercise") || lower.contains("run") || lower.contains("gym") || lower.contains("workout")) {
            return ICON_DUMBBELL;
        }
        if ("Study".equalsIgnoreCase(category)) return ICON_BOOK;
        if ("Mindset".equalsIgnoreCase(category)) return ICON_MOON;
        if ("Health".equalsIgnoreCase(category)) return ICON_DUMBBELL;
        return ICON_WATER;
    }
}
