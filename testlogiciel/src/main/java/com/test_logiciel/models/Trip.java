package com.test_logiciel.models;

import java.time.Duration;
import java.time.LocalDateTime;

public final class Trip {

    private final String startCity;
    private final String endCity;
    private final Transports transport;
    private final LocalDateTime departureDateTime;
    private final LocalDateTime arrivalDateTime;
    private final double price;

    public Trip(String startCity, String endCity, Transports transport, double price, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime) {

        if (startCity == null || startCity.isBlank()) {
            throw new IllegalArgumentException("Invalid start city");
        }

        if (endCity == null || endCity.isBlank()) {
            throw new IllegalArgumentException("Invalid end city");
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

        this.startCity = startCity;
        this.endCity = endCity;
        this.transport = transport;
        this.departureDateTime = departureDateTime;
        this.arrivalDateTime = arrivalDateTime;
        this.price = price;
    }

    public String getStartCity() {
        return startCity;
    }

    public String getEndCity() {
        return endCity;
    }

    public Transports getTransport() {
        return transport;
    }

    public LocalDateTime getDepartureDateTime() {
        return departureDateTime;
    }

    public LocalDateTime getArrivalDateTime() {
        return arrivalDateTime;
    }

    public double getPrice() {
        return price;
    }

    public Duration getDuration() {
        return Duration.between(departureDateTime, arrivalDateTime);
    }
}