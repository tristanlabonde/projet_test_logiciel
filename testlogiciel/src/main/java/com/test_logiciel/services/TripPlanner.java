package com.test_logiciel.services;

import java.util.Objects;

import com.test_logiciel.search.SearchCriteria;
import com.test_logiciel.search.SearchResult;

public class TripPlanner {
    private final JourneyFinder journeyFinder;
    private final HotelFinder hotelFinder;
    private final ActivitySelector activitySelector;
    private final PackageRanker packageRanker;

    public TripPlanner(
        JourneyFinder journeyFinder,
        HotelFinder hotelFinder,
        ActivitySelector activitySelector,
        PackageRanker packageRanker
    ) {
        this.journeyFinder = Objects.requireNonNull(journeyFinder);
        this.hotelFinder = Objects.requireNonNull(hotelFinder);
        this.activitySelector = Objects.requireNonNull(activitySelector);
        this.packageRanker = Objects.requireNonNull(packageRanker);
    }

    /**
     * Searches both transport modes when the user's transport preference is null.
     */
    public SearchResult search(SearchCriteria criteria) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
