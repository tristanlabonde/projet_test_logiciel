package com.test_logiciel.models;

import java.time.LocalDate;

public record TripRequest(
    String origin,
    String destination,
    LocalDate startDate,
    int nights,
    double maxBudget
) {}
