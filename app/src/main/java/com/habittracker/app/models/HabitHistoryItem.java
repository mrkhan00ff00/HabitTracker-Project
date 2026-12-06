package com.habittracker.app.models;

public class HabitHistoryItem {
    private String date;
    private boolean completed;

    public HabitHistoryItem(String date, boolean completed) {
        this.date = date;
        this.completed = completed;
    }

    public String getDate() {
        return date;
    }

    public boolean isCompleted() {
        return completed;
    }
}
