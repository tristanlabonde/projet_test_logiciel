package com.test_logiciel.models;

public class Trip {
    private String startCity;
    
    private String endCity;

    private Transports transport;

    private Integer price;

    public Trip(String startCity, String endCity, Transports transport, Integer price){
        this.setStartCity(startCity);
        this.setEndCity(endCity);
        this.setTransport(transport);
        this.setPrice(price);
    }

    public String getStartCity() {
        return startCity;
    }
    public void setStartCity(String startCity) {
        this.startCity = startCity;
    }

    public String getEndCity() {
        return endCity;
    }
    public void setEndCity(String endCity) {
        this.endCity = endCity;
    }

    public Transports getTransport() {
        return transport;
    }
    public void setTransport(Transports transport) {
        this.transport = transport;
    }

    public Integer getPrice() {
        return price;
    }
    public void setPrice(Integer price) {
        this.price = price;
    }
}
