package com.test_logiciel.services;

import com.test_logiciel.models.ActivitySelection;
import com.test_logiciel.models.Hotel;
import com.test_logiciel.models.SearchCriteria;
import com.test_logiciel.repositories.ActivityRepository;
import java.util.Objects;

public class ActivitySelector {
    private final ActivityRepository activityRepository;
    private final GeocodingService geocodingService;
    private final DistanceService distanceService;

    public ActivitySelector(
        ActivityRepository activityRepository,
        GeocodingService geocodingService,
        DistanceService distanceService
    ) {
        this.activityRepository = Objects.requireNonNull(activityRepository);
        this.geocodingService = Objects.requireNonNull(geocodingService);
        this.distanceService = Objects.requireNonNull(distanceService);
    }

    public ActivitySelection select(
        SearchCriteria criteria,
        Hotel hotel,
        double remainingBudget
    ) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
