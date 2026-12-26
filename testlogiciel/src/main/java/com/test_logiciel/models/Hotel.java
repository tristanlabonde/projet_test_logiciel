package com.test_logiciel.models;

public record Hotel(
    String address,
    String city,
    double note,
    double pricePerNight
) {
    public Hotel {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Invalid address");
        }

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        if (!Double.isFinite(note) || note < 1 || note > 5) {
            throw new IllegalArgumentException("Invalid note");
        }

        if (!Double.isFinite(pricePerNight) || pricePerNight < 0) {
            throw new IllegalArgumentException("Invalid pricePerNight");
        }
    }
}