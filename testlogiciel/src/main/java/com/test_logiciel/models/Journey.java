package com.test_logiciel.models;

import java.time.Duration;
import java.util.List;

import com.test_logiciel.policies.ConnectionTimePolicy;

public final class Journey {

    private final List<Trip> trips;

    public Journey(List<Trip> trips, ConnectionTimePolicy policy) {

        if (trips == null || trips.isEmpty()) {
            throw new IllegalArgumentException("Invalid trips");
        }

        if (policy == null) {
            throw new IllegalArgumentException("Invalid connection policy");
        }

        for (Trip trip : trips) {
            if (trip == null) {
                throw new IllegalArgumentException("Invalid trip");
            }
        }

        for (int i = 0; i < trips.size() - 1; i++) {
            validateConnection(trips.get(i), trips.get(i + 1), policy);
        }

        this.trips = List.copyOf(trips);
    }

    public List<Trip> getTrips() {
        return trips;
    }

    public double price() {
        return trips.stream()
            .mapToDouble(Trip::price)
            .sum();
    }

    public Duration duration() {
        return Duration.between(
            trips.get(0).departureDateTime(),
            trips.get(trips.size() - 1).arrivalDateTime()
        );
    }

    private void validateConnection(Trip first, Trip second,
                                    ConnectionTimePolicy policy) {

        if (!first.endCity().equals(second.startCity())) {
            throw new IllegalArgumentException("Inconsistent connection cities");
        }

        if (first.transport() != second.transport()) {
            throw new IllegalArgumentException("Inconsistent transports");
        }

        Duration connectionTime = Duration.between(
            first.arrivalDateTime(),
            second.departureDateTime()
        );

        Duration minimumTime = policy.getMinimumConnectionTime(
            first.endCity()
        );

        if (minimumTime == null || minimumTime.isNegative()) {
            throw new IllegalArgumentException("Invalid minimum connection time");
        }

        if (connectionTime.compareTo(minimumTime) < 0) {
            throw new IllegalArgumentException("Insufficient connection time");
        }
    }
}