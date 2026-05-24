package com.example.traditionalwedding.models;

public class Guest {

    private final String name;
    private final String phone;
    private final int guestCount;
    private final boolean confirmed;

    public Guest(String name, String phone, int guestCount, boolean confirmed) {
        this.name = name;
        this.phone = phone;
        this.guestCount = Math.max(1, guestCount);
        this.confirmed = confirmed;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Guest withConfirmed(boolean newConfirmed) {
        return new Guest(name, phone, guestCount, newConfirmed);
    }
}
