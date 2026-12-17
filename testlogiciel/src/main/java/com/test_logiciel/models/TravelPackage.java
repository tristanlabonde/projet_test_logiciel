package com.test_logiciel.models;

import java.util.ArrayList;
import java.util.List;

public class TravelPackage {
    private Journey outboundJourney;
    private Journey returnJourney;
    private Hotel hotel;
    private int nights;
    private List<Activity> activities;

    public TravelPackage(Journey outboundJourney, Journey returnJourney, Hotel hotel, int nights, List<Activity> activities) {
        this.setOutboundJourney(outboundJourney);
        this.setReturnJourney(returnJourney);
        this.setHotel(hotel);
        this.setNights(nights);
        this.setActivities(activities);
    }

    public Journey getOutboundJourney() {
        return outboundJourney;
    }

    public void setOutboundJourney(Journey outboundJourney) {
        if (outboundJourney == null) {
            throw new IllegalArgumentException("Invalid outbound journey");
        }
        this.outboundJourney = outboundJourney;
    }

    public Journey getReturnJourney() {
        return returnJourney;
    }

    public void setReturnJourney(Journey returnJourney) {
        if (returnJourney == null) {
            throw new IllegalArgumentException("Invalid return journey");
        }
        this.returnJourney = returnJourney;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        if(hotel == null){
            throw new IllegalArgumentException("Invalid hotel");
        }
        this.hotel = hotel;
    }

    public int getNights() {
        return nights;
    }

    public void setNights(int nights) {
        if (nights <0 ) {
            throw new IllegalArgumentException("Invalid nights");
        }
        this.nights = nights;
    }

    public List<Activity> getActivities() {
        return List.copyOf(activities);
    }

    public void setActivities(List<Activity> activities) {
        if (activities == null) {
            throw new IllegalArgumentException("Invalid activities");
        }
        this.activities = new ArrayList<>(activities);
    }
}
