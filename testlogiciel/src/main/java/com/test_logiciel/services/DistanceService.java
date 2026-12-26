package com.test_logiciel.services;

import com.test_logiciel.geocoding.Coordinates;

public interface DistanceService {
    double calculateDistance(Coordinates coord1, Coordinates coord2);
}
