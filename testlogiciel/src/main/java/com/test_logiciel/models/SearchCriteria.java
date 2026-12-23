package com.test_logiciel.models;

public record SearchCriteria(
    TripRequest request,
    UserPreferences preferences
) {}
