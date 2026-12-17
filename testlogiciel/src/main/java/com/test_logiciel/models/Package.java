package com.test_logiciel.models;

import java.util.List;

public class Package {
    private List<Trip> outboundTrips;
    private List<Trip> returnTrip;
    private Hotel hotel;
    private Integer nights;
    private List<Activity> activities;

    public Package(List<Trip> outboundTrips, List<Trip> returnTrip, Hotel hotel, Integer nights, List<Activity> activities) {
        this.setOutboundTrips(outboundTrips);
        this.setReturnTrip(returnTrip);
        this.setHotel(hotel);
        this.setNights(nights);
        this.setActivities(activities);
    }

    public List<Trip> getOutboundTrips() {
        return outboundTrips;
    }

    public void setOutboundTrips(List<Trip> outboundTrips) {
        this.outboundTrips = outboundTrips;
    }

    public List<Trip> getReturnTrip() {
        return returnTrip;
    }

    public void setReturnTrip(List<Trip> returnTrip) {
        this.returnTrip = returnTrip;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    public Integer getNights() {
        return nights;
    }

    public void setNights(Integer nights) {
        this.nights = nights;
    }

    public List<Activity> getActivities() {
        return activities;
    }

    public void setActivities(List<Activity> activities) {
        this.activities = activities;
    }
}
