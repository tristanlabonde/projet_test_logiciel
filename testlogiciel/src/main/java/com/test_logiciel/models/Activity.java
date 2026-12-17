package com.test_logiciel.models;

import java.time.LocalDate;

public final class Activity {

    private final String address;
    private final String city;
    private final LocalDate date;
    private final ActivityCategories activityCategorie;
    private final double price;

    public Activity(String address, LocalDate date, ActivityCategories activityCategorie, double price, String city) {

        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Invalid address");
        }

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        if (date == null) {
            throw new IllegalArgumentException("Invalid date");
        }

        if (activityCategorie == null) {
            throw new IllegalArgumentException("Invalid activityCategory");
        }

        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        this.address = address;
        this.city = city;
        this.date = date;
        this.activityCategorie = activityCategorie;
        this.price = price;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public LocalDate getDate() {
        return date;
    }

    public ActivityCategories getActivityCategorie() {
        return activityCategorie;
    }

    public double getPrice() {
        return price;
    }
}