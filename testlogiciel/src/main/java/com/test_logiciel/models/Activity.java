package com.test_logiciel.models;

import java.time.LocalDate;

public class Activity {
    private String address;

    private String city;

    

    private LocalDate date;

    private ActivityCategories activityCategorie;

    private double price;

    public Activity(String address, LocalDate date, ActivityCategories activityCategories, double price, String city){
        this.setAddress(address);
        this.setDate(date);
        this.setActivityCategorie(activityCategories);
        this.setPrice(price);
        this.setCity(city);
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        this.city = city;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        this.price = price;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Invalid address");
        }

        this.address = address;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Invalid date");
        }
        this.date = date;
    }

    public ActivityCategories getActivityCategorie() {
        return activityCategorie;
    }

    public void setActivityCategorie(ActivityCategories activityCategorie) {
        if (activityCategorie == null) {
            throw new IllegalArgumentException("Invalid activityCategory");
        }
        this.activityCategorie = activityCategorie;
    }
}
