package com.test_logiciel.models;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TravelPackage {

    private final Journey outboundJourney;
    private final Journey returnJourney;
    private final Hotel hotel;
    private final int nights;
    private final List<Activity> activities;

    public TravelPackage(Journey outboundJourney, Journey returnJourney, Hotel hotel, int nights, List<Activity> activities) {

        if (outboundJourney == null) {
            throw new IllegalArgumentException("Invalid outbound journey");
        }

        if (returnJourney == null) {
            throw new IllegalArgumentException("Invalid return journey");
        }

        if (hotel == null) {
            throw new IllegalArgumentException("Invalid hotel");
        }

        if (nights < 0) {
            throw new IllegalArgumentException("Invalid nights");
        }

        validateActivities(activities);

        this.outboundJourney = outboundJourney;
        this.returnJourney = returnJourney;
        this.hotel = hotel;
        this.nights = nights;
        this.activities = List.copyOf(activities);
    }

    private void validateActivities(List<Activity> activities) {

        if (activities == null) {
            throw new IllegalArgumentException("Invalid activities");
        }

        Set<LocalDate> usedDates = new HashSet<>();

        for (Activity activity : activities) {

            if (activity == null) {
                throw new IllegalArgumentException("Invalid activity");
            }

            if (!usedDates.add(activity.getDate())) {
                throw new IllegalArgumentException(
                    "Multiple activities on the same date"
                );
            }
        }
    }

    public Journey getOutboundJourney() {
        return outboundJourney;
    }

    public Journey getReturnJourney() {
        return returnJourney;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public int getNights() {
        return nights;
    }

    public List<Activity> getActivities() {
        return activities;
    }

    public double totalPrice() {
        throw new UnsupportedOperationException("Not implemented");
    }
}