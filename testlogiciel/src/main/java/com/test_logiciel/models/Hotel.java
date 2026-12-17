package com.test_logiciel.models;

public final class Hotel {

    private final String address;
    private final String city;
    private final double note;
    private final double pricePerNight;

    public Hotel(String address, String city, double note, double pricePerNight) {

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

        this.address = address;
        this.city = city;
        this.note = note;
        this.pricePerNight = pricePerNight;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public double getNote() {
        return note;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }
}