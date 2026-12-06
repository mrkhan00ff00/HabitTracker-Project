package com.habittracker.app.models;

public class CalendarDay {
    private int dayNumber; // 0 for empty padding cell
    private String fullDate; // yyyy-MM-dd
    private boolean hasCompletion;
    private boolean selected;

    public CalendarDay(int dayNumber, String fullDate, boolean hasCompletion, boolean selected) {
        this.dayNumber = dayNumber;
        this.fullDate = fullDate;
        this.hasCompletion = hasCompletion;
        this.selected = selected;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public String getFullDate() {
        return fullDate;
    }

    public boolean isHasCompletion() {
        return hasCompletion;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
