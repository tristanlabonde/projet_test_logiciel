package com.test_logiciel.models;

public class Trip {
    private String startCity;
    
    private String endCity;

    private Transports transport;

    private double price;

    public Trip(String startCity, String endCity, Transports transport, double price){
        this.setStartCity(startCity);
        this.setEndCity(endCity);
        this.setTransport(transport);
        this.setPrice(price);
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
