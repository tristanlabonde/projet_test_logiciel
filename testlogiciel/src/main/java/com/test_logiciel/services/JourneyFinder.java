package com.test_logiciel.services;

import com.test_logiciel.models.Journey;
import com.test_logiciel.models.Trip;
import com.test_logiciel.models.Transports;
import com.test_logiciel.policies.ConnectionTimePolicy;
import com.test_logiciel.repositories.TripRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public class JourneyFinder {
    private final TripRepository tripRepository;
    private final ConnectionTimePolicy connectionTimePolicy;

    public JourneyFinder(
        TripRepository tripRepository,
        ConnectionTimePolicy connectionTimePolicy
    ) {
        this.tripRepository = Objects.requireNonNull(tripRepository);
        this.connectionTimePolicy = Objects.requireNonNull(connectionTimePolicy);
    }

    public List<Journey> find(
        String origin,
        String destination,
        LocalDate date,
        Transports transport
    ) {
        Objects.requireNonNull(origin);
        Objects.requireNonNull(destination);
        Objects.requireNonNull(date);
        Objects.requireNonNull(transport);

        if (origin.isBlank() || destination.isBlank()) {
            throw new IllegalArgumentException("Invalid journey cities");
        }

        if (origin.strip().equalsIgnoreCase(destination.strip())) {
            throw new IllegalArgumentException("Journey cities must be different");
        }

        List<Trip> availableTrips = tripRepository.findAll().stream()
            .filter(trip -> trip.transport() == transport)
            .toList();
        List<Journey> journeys = new ArrayList<>();

        for (Trip firstTrip : availableTrips) {
            if (sameCity(firstTrip.startCity(), origin)
                && firstTrip.departureDateTime().toLocalDate().equals(date)) {
                List<Trip> path = new ArrayList<>();
                path.add(firstTrip);
                Set<String> visitedCities = new HashSet<>();
                visitedCities.add(normalizeCity(origin));
                visitedCities.add(normalizeCity(firstTrip.endCity()));
                findContinuations(
                    firstTrip,
                    destination,
                    availableTrips,
                    path,
                    visitedCities,
                    journeys
                );
            }
        }

        return List.copyOf(journeys);
    }

    private void findContinuations(
        Trip lastTrip,
        String destination,
        List<Trip> availableTrips,
        List<Trip> path,
        Set<String> visitedCities,
        List<Journey> journeys
    ) {
        if (sameCity(lastTrip.endCity(), destination)) {
            journeys.add(new Journey(path, connectionTimePolicy));
            return;
        }

        for (Trip nextTrip : availableTrips) {
            if (!sameCity(nextTrip.startCity(), lastTrip.endCity())
                || nextTrip.departureDateTime().isBefore(
                    minimumDeparture(lastTrip)
                )
                || visitedCities.contains(normalizeCity(nextTrip.endCity()))) {
                continue;
            }

            path.add(nextTrip);
            visitedCities.add(normalizeCity(nextTrip.endCity()));
            findContinuations(
                nextTrip,
                destination,
                availableTrips,
                path,
                visitedCities,
                journeys
            );
            visitedCities.remove(normalizeCity(nextTrip.endCity()));
            path.remove(path.size() - 1);
        }
    }

    private LocalDateTime minimumDeparture(Trip trip) {
        var minimumConnectionTime =
            connectionTimePolicy.getMinimumConnectionTime(trip.endCity());
        if (minimumConnectionTime == null || minimumConnectionTime.isNegative()) {
            throw new IllegalArgumentException("Invalid minimum connection time");
        }
        return trip.arrivalDateTime().plus(minimumConnectionTime);
    }

    private static boolean sameCity(String first, String second) {
        return normalizeCity(first).equals(normalizeCity(second));
    }

    private static String normalizeCity(String city) {
        return city.strip().toLowerCase(Locale.ROOT);
    }
}
