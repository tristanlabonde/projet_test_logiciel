package com.test_logiciel.services;

import com.test_logiciel.models.Journey;
import com.test_logiciel.models.Transports;
import com.test_logiciel.policies.ConnectionTimePolicy;
import com.test_logiciel.repositories.TripRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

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
        throw new UnsupportedOperationException("Not implemented");
    }
}
