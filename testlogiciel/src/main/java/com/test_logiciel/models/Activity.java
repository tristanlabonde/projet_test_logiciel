package com.test_logiciel.models;

import java.time.LocalDate;

public record Activity(
    String address,
    LocalDate date,
    ActivityCategories activityCategorie,
    double price,
    String city
) {
    public Activity {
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
    }
}