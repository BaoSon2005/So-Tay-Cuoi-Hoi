package com.example.traditionalwedding.models;

public class BudgetItem {

    private final String category;
    private final String note;
    private final double plannedAmount;
    private final double spentAmount;
    private final String date;
    private final String paymentMethod;
    private final int iconResId;
    private final int color;

    public BudgetItem(
            String category,
            String note,
            double plannedAmount,
            double spentAmount,
            String date,
            String paymentMethod,
            int iconResId,
            int color
    ) {
        this.category = category;
        this.note = note;
        this.plannedAmount = plannedAmount;
        this.spentAmount = spentAmount;
        this.date = date;
        this.paymentMethod = paymentMethod;
        this.iconResId = iconResId;
        this.color = color;
    }

    public String getCategory() {
        return category;
    }

    public String getNote() {
        return note;
    }

    public double getPlannedAmount() {
        return plannedAmount;
    }

    public double getSpentAmount() {
        return spentAmount;
    }

    public String getDate() {
        return date;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public int getIconResId() {
        return iconResId;
    }

    public int getColor() {
        return color;
    }
}
