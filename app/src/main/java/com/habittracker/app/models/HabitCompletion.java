package com.habittracker.app.models;

public class HabitCompletion {
    private long completionId;
    private long habitId;
    private String completionDate;
    private String completionStatus; // COMPLETED or MISSED

    public HabitCompletion() {
    }

    public HabitCompletion(long completionId, long habitId, String completionDate, String completionStatus) {
        this.completionId = completionId;
        this.habitId = habitId;
        this.completionDate = completionDate;
        this.completionStatus = completionStatus;
    }

    public long getCompletionId() {
        return completionId;
    }

    public void setCompletionId(long completionId) {
        this.completionId = completionId;
    }

    public long getHabitId() {
        return habitId;
    }

    public void setHabitId(long habitId) {
        this.habitId = habitId;
    }

    public String getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(String completionDate) {
        this.completionDate = completionDate;
    }

    public String getCompletionStatus() {
        return completionStatus;
    }

    public void setCompletionStatus(String completionStatus) {
        this.completionStatus = completionStatus;
    }
}
