package com.test_logiciel.search;

import java.util.Set;

import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Transports;

public record UserPreferences(
    Transports transport,
    TransportSort transportSort,
    Double minNote,
    HotelSort hotelSort,
    Set<ActivityCategories> categories,
    Double maxDistanceKm,
    RankingPriority rankingPriority
) {
    public UserPreferences {
        if (transportSort == null) {
            throw new IllegalArgumentException("Invalid transport sort");
        }

        if (minNote != null &&
            (!Double.isFinite(minNote) || minNote < 1 || minNote > 5)) {
            throw new IllegalArgumentException("Invalid minimum note");
        }

        if (hotelSort == null) {
            throw new IllegalArgumentException("Invalid hotel sort");
        }

        if (categories == null) {
            throw new IllegalArgumentException("Invalid categories");
        }

        for (ActivityCategories category : categories) {
            if (category == null) {
                throw new IllegalArgumentException("Invalid category");
            }
        }

        if (maxDistanceKm != null &&
            (!Double.isFinite(maxDistanceKm) || maxDistanceKm < 0)) {
            throw new IllegalArgumentException("Invalid maximum distance");
        }

        if (rankingPriority == null) {
            throw new IllegalArgumentException("Invalid ranking priority");
        }

        categories = Set.copyOf(categories);
    }
}