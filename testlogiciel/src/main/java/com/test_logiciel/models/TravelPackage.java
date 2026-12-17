package com.test_logiciel.models;

import java.util.ArrayList;
import java.util.List;

public class TravelPackage {
    private List<Trip> outboundTrips;
    private List<Trip> returnTrips;
    private Hotel hotel;
    private int nights;
    private List<Activity> activities;

    public TravelPackage(List<Trip> outboundTrips, List<Trip> returnTrips, Hotel hotel, int nights, List<Activity> activities) {
        this.setOutboundTrips(outboundTrips);
        this.setReturnTrips(returnTrips);
        this.setHotel(hotel);
        this.setNights(nights);
        this.setActivities(activities);
    }

    public List<Trip> getOutboundTrips() {
        return List.copyOf(outboundTrips);
    }

    public void setOutboundTrips(List<Trip> outboundTrips) {
        if (outboundTrips == null) {
            throw new IllegalArgumentException("Invalid outbound trips");
        }
        this.outboundTrips = new ArrayList<>(outboundTrips);
    }

    public List<Trip> getReturnTrips() {
        return List.copyOf(returnTrips);
    }

    public void setReturnTrips(List<Trip> returnTrips) {
        if (returnTrips == null) {
            throw new IllegalArgumentException("Invalid return trips");
        }
        this.returnTrips = new ArrayList<>(returnTrips);
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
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
