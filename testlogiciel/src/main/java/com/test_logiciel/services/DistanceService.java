package com.test_logiciel.services;

import com.test_logiciel.models.Coordinates;

public interface DistanceService {
    double calculateDistance(Coordinates coord1, Coordinates coord2);
}
