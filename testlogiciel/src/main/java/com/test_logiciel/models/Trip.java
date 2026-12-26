package com.test_logiciel.models;

import java.time.Duration;
import java.time.LocalDateTime;

public record Trip(
    String startCity,
    String endCity,
    Transports transport,
    double price,
    LocalDateTime departureDateTime,
    LocalDateTime arrivalDateTime
) {
    public Trip {


        if (startCity == null || startCity.isBlank()) {
            throw new IllegalArgumentException("Invalid start city");
        }

        if (endCity == null || endCity.isBlank()) {
            throw new IllegalArgumentException("Invalid end city");
        }

        if (startCity.strip().equalsIgnoreCase(endCity.strip())) {
            throw new IllegalArgumentException("Start and end cities must be different");
        }

        if (transport == null) {
            throw new IllegalArgumentException("Invalid transport");
        }

        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        if (departureDateTime == null) {
            throw new IllegalArgumentException("Invalid departure date");
        }

        if (arrivalDateTime == null ||
            !arrivalDateTime.isAfter(departureDateTime)) {
            throw new IllegalArgumentException("Invalid arrival date");
        }
    }

    public Duration duration() {
        return Duration.between(departureDateTime, arrivalDateTime);
    }
}