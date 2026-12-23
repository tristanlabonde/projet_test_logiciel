package com.test_logiciel.models;

import java.time.Duration;
import java.util.List;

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
        throw new UnsupportedOperationException("Not implemented");
    }

    public Duration duration() {
        throw new UnsupportedOperationException("Not implemented");
    }

    private void validateConnection(Trip first, Trip second,
                                    ConnectionTimePolicy policy) {

        if (!first.getEndCity().equals(second.getStartCity())) {
            throw new IllegalArgumentException("Inconsistent connection cities");
        }

        if (first.getTransport() != second.getTransport()) {
            throw new IllegalArgumentException("Inconsistent transports");
        }

        Duration connectionTime = Duration.between(
            first.getArrivalDateTime(),
            second.getDepartureDateTime()
        );

        Duration minimumTime = policy.getMinimumConnectionTime(
            first.getEndCity()
        );

        if (minimumTime == null || minimumTime.isNegative()) {
            throw new IllegalArgumentException("Invalid minimum connection time");
        }

        if (connectionTime.compareTo(minimumTime) < 0) {
            throw new IllegalArgumentException("Insufficient connection time");
        }
    }
}