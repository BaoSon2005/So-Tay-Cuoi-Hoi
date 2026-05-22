package com.example.traditionalwedding.models;

public class WeddingEvent {

    public enum Status {
        COMPLETED,
        CURRENT,
        UPCOMING
    }

    private final String title;
    private final String description;
    private final String dateLabel;
    private final long eventTimeMillis;
    private final Status status;
    private final int progressPercent;
    private final int iconResId;

    public WeddingEvent(
            String title,
            String description,
            String dateLabel,
            long eventTimeMillis,
            Status status,
            int progressPercent,
            int iconResId
    ) {
        this.title = title;
        this.description = description;
        this.dateLabel = dateLabel;
        this.eventTimeMillis = eventTimeMillis;
        this.status = status;
        this.progressPercent = progressPercent;
        this.iconResId = iconResId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDateLabel() {
        return dateLabel;
    }

    public long getEventTimeMillis() {
        return eventTimeMillis;
    }

    public Status getStatus() {
        return status;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public int getIconResId() {
        return iconResId;
    }
}
