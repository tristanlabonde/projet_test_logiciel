package com.test_logiciel.models;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record TravelPackage(
    Journey outboundJourney,
    Journey returnJourney,
    Hotel hotel,
    int nights,
    List<Activity> activities
) {
    public TravelPackage {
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

        activities = List.copyOf(activities);
    }

    private static void validateActivities(List<Activity> activities) {
        if (activities == null) {
            throw new IllegalArgumentException("Invalid activities");
        }

        Set<LocalDate> usedDates = new HashSet<>();

        for (Activity activity : activities) {
            if (activity == null) {
                throw new IllegalArgumentException("Invalid activity");
            }

            if (!usedDates.add(activity.date())) {
                throw new IllegalArgumentException(
                    "Multiple activities on the same date"
                );
            }
        }
    }

    public double totalPrice() {
        double transportPrice = outboundJourney.price() + returnJourney.price();

        double hotelPrice = hotel.pricePerNight() * nights;

        double activitiesPrice = activities.stream()
            .mapToDouble(Activity::price)
            .sum();

        return transportPrice + hotelPrice + activitiesPrice;
    }
}