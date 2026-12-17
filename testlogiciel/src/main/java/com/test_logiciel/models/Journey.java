package com.test_logiciel.models;

import java.time.Duration;
import java.util.List;

public class Journey {

    private static final Duration MIN_CONNECTION_TIME =
        Duration.ofMinutes(30);

    private List<Trip> trips;

    public Journey(List<Trip> trips) {
        this.setTrips(trips);
    }

    public List<Trip> getTrips() {
        return List.copyOf(trips);
    }

    public void setTrips(List<Trip> trips) {
        if (trips == null || trips.isEmpty()) {
            throw new IllegalArgumentException("Invalid trips");
        }

        for (Trip trip : trips) {
            if (trip == null) {
                throw new IllegalArgumentException("Invalid trip");
            }
        }

        for (int i = 0; i < trips.size() - 1; i++) {
            validateConnection(trips.get(i), trips.get(i + 1));
        }

        this.trips = List.copyOf(trips);
    }

    private void validateConnection(Trip first, Trip second) {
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

        if (connectionTime.compareTo(MIN_CONNECTION_TIME) < 0) {
            throw new IllegalArgumentException("Insufficient connection time");
        }
    }
}