package com.test_logiciel.models;

public class Hotel {
    private String address;

    private String city;

    private Double note;

    private Double pricePerNight;

    public Hotel(String address, String city, Double note, Double pricePerNight){
        this.setAddress(address);
        this.setCity(city);
        this.setNote(note);
        this.setPricePerNight(pricePerNight);
    }

    public Double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(Double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
    
    public Double getNote() {
        return note;
    }

    public void setNote(Double note) {
        this.note = note;
    }
}
