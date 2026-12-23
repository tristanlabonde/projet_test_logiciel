package com.test_logiciel.repositories.impl;

import com.test_logiciel.models.Trip;
import com.test_logiciel.repositories.TripRepository;
import java.util.List;

public class JsonTripRepository implements TripRepository {
    @Override
    public List<Trip> findAll() {
        throw new UnsupportedOperationException("Not implemented");
    }
}
