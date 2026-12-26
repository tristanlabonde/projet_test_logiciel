package com.test_logiciel.search;

import java.time.LocalDate;

public record TripRequest(
    String origin,
    String destination,
    LocalDate startDate,
    int nights,
    double maxBudget
) {
    public TripRequest {
        if (origin == null || origin.isBlank()) {
            throw new IllegalArgumentException("Invalid origin");
        }

        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Invalid destination");
        }

        if (origin.strip().equalsIgnoreCase(destination.strip())) {
            throw new IllegalArgumentException("Origin and destination must be different");
        }

        if (startDate == null) {
            throw new IllegalArgumentException("Invalid start date");
        }

        if (nights < 0) {
            throw new IllegalArgumentException("Invalid nights");
        }

        if (!Double.isFinite(maxBudget) || maxBudget < 0) {
            throw new IllegalArgumentException("Invalid budget");
        }
    }
}