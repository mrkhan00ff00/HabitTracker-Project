package com.habittracker.app.models;

public class HabitStatItem {
    private long habitId;
    private String habitName;
    private String icon;
    private int completionPercent;
    private int barColor;

    public HabitStatItem(long habitId, String habitName, String icon, int completionPercent, int barColor) {
        this.habitId = habitId;
        this.habitName = habitName;
        this.icon = icon;
        this.completionPercent = completionPercent;
        this.barColor = barColor;
    }

    public long getHabitId() {
        return habitId;
    }

    public String getHabitName() {
        return habitName;
    }

    public String getIcon() {
        return icon;
    }

    public int getCompletionPercent() {
        return completionPercent;
    }

    public int getBarColor() {
        return barColor;
    }
}
