package com.test_logiciel.models;

public class Hotel {
    private String address;

    private String city;

    private double note;

    private double pricePerNight;

    public Hotel(String address, String city, double note, double pricePerNight){
        this.setAddress(address);
        this.setCity(city);
        this.setNote(note);
        this.setPricePerNight(pricePerNight);
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        if (!Double.isFinite(pricePerNight) || pricePerNight <0) {
            throw new IllegalArgumentException("Invalid pricePerNight");
        }
        this.pricePerNight = pricePerNight;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Invalid address");
        }

        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        this.city = city;
    }
    
    public double getNote() {
        return note;
    }

    public void setNote(double note) {
        if (!Double.isFinite(note) || note <1 || note > 5) {
            throw new IllegalArgumentException("Invalid note");
        }
        this.note = note;
    }
}
