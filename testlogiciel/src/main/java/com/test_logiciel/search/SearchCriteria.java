package com.test_logiciel.search;

public record SearchCriteria(
    TripRequest request,
    UserPreferences preferences
) {
    public SearchCriteria {
        if (request == null) {
            throw new IllegalArgumentException("Invalid trip request");
        }

        if (preferences == null) {
            throw new IllegalArgumentException("Invalid user preferences");
        }
    }
}