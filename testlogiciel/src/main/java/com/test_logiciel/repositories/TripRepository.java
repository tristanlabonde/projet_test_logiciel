package com.test_logiciel.repositories;

import com.test_logiciel.models.Trip;
import java.util.List;

public interface TripRepository {
    List<Trip> findAll();
}
