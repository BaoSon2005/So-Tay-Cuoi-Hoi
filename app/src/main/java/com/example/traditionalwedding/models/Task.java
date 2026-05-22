package com.example.traditionalwedding.models;

public class Task {

    private final String groupName;
    private final String taskName;
    private final String detail;
    private final int iconResId;
    private boolean completed;

    public Task(String groupName, String taskName, String detail, int iconResId, boolean completed) {
        this.groupName = groupName;
        this.taskName = taskName;
        this.detail = detail;
        this.iconResId = iconResId;
        this.completed = completed;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getDetail() {
        return detail;
    }

    public int getIconResId() {
        return iconResId;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
