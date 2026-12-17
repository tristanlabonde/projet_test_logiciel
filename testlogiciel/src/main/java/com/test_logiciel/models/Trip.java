package com.test_logiciel.models;

import java.time.Duration;
import java.time.LocalDateTime;

public class Trip {
    private String startCity;
    
    private String endCity;

    private Transports transport;

    private LocalDateTime departureDateTime;


    private LocalDateTime arrivalDateTime;


    private double price;

    public Trip(String startCity, String endCity, Transports transport, double price, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime){
        this.setStartCity(startCity);
        this.setEndCity(endCity);
        this.setTransport(transport);
        this.setPrice(price);
        this.setDepartureDateTime(departureDateTime);
        this.setArrivalDateTime(arrivalDateTime);
    }

    public Duration getDuration() {
        return Duration.between(departureDateTime, arrivalDateTime);
    }

    public LocalDateTime getDepartureDateTime() {
        return departureDateTime;
    }

    public void setDepartureDateTime(LocalDateTime departureDateTime) {
        if (departureDateTime == null || (arrivalDateTime != null && !departureDateTime.isBefore(arrivalDateTime))) {
            throw new IllegalArgumentException("Invalid departure date");
        }

        this.departureDateTime = departureDateTime;
    }

    public LocalDateTime getArrivalDateTime() {
        return arrivalDateTime;
    }

    public void setArrivalDateTime(LocalDateTime arrivalDateTime) {
        if (arrivalDateTime == null || (departureDateTime != null && !arrivalDateTime.isAfter(departureDateTime))) {
            throw new IllegalArgumentException("Invalid arrival date");
        }

        this.arrivalDateTime = arrivalDateTime;
    }

    public String getStartCity() {
        return startCity;
    }

    public void setStartCity(String startCity) {
        if (startCity == null || startCity.isBlank()) {
            throw new IllegalArgumentException("Invalid City");
        }
        
        this.startCity = startCity;
    }

    public String getEndCity() {
        return endCity;
    }
    public void setEndCity(String endCity) {
        if (endCity == null || endCity.isBlank()) {
            throw new IllegalArgumentException("Invalid City");
        }

        this.endCity = endCity;
    }

    public Transports getTransport() {
        return transport;
    }
    public void setTransport(Transports transport) {
        if (transport == null ) {
            throw new IllegalArgumentException("Invalid transport");
        }

        this.transport = transport;
    }

    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price <0 ) {
            throw new IllegalArgumentException("Invalid price");
        }
        this.price = price;
    }
}
