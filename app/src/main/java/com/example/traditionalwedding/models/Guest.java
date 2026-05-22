package com.example.traditionalwedding.models;

public class Guest {

    public static final String SIDE_NOI = "Họ nội";
    public static final String SIDE_NGOAI = "Họ ngoại";
    public static final String SIDE_FRIENDS = "Bạn bè";

    private final String name;
    private final String phone;
    private final String side;
    private final String tableName;
    private final int adultCount;
    private final int childCount;
    private final boolean confirmed;

    public Guest(
            String name,
            String phone,
            String side,
            String tableName,
            int adultCount,
            int childCount,
            boolean confirmed
    ) {
        this.name = name;
        this.phone = phone;
        this.side = side;
        this.tableName = tableName;
        this.adultCount = adultCount;
        this.childCount = childCount;
        this.confirmed = confirmed;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getSide() {
        return side;
    }

    public String getTableName() {
        return tableName;
    }

    public int getAdultCount() {
        return adultCount;
    }

    public int getChildCount() {
        return childCount;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public int getTotalPeople() {
        return adultCount + childCount;
    }
}
