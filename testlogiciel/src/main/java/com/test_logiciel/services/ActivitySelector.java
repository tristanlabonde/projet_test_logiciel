package com.test_logiciel.services;

import com.test_logiciel.geocoding.Coordinates;
import com.test_logiciel.models.Activity;
import com.test_logiciel.models.Hotel;
import com.test_logiciel.repositories.ActivityRepository;
import com.test_logiciel.search.ActivitySelection;
import com.test_logiciel.search.SearchCriteria;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ActivitySelector {
    private final ActivityRepository activityRepository;
    private final GeocodingService geocodingService;
    private final DistanceService distanceService;
    private final Map<String, Coordinates> coordinatesByAddress =
        new ConcurrentHashMap<>();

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
        Objects.requireNonNull(criteria);
        Objects.requireNonNull(hotel);
        if (!Double.isFinite(remainingBudget) || remainingBudget < 0) {
            throw new IllegalArgumentException("Invalid remaining budget");
        }

        var request = criteria.request();
        var preferences = criteria.preferences();
        LocalDate endDate = request.startDate().plusDays(request.nights());
        List<Activity> candidates = activityRepository.findByCity(hotel.city())
            .stream()
            .filter(activity -> sameCity(activity.city(), hotel.city()))
            .filter(activity -> !activity.date().isBefore(request.startDate())
                && activity.date().isBefore(endDate))
            .filter(activity -> preferences.categories().isEmpty()
                || preferences.categories().contains(activity.activityCategorie()))
            .sorted(Comparator.comparing(Activity::date)
                .thenComparingDouble(Activity::price))
            .toList();

        List<String> errors = new ArrayList<>();
        Coordinates hotelCoordinates = null;
        if (preferences.maxDistanceKm() != null) {
            try {
                hotelCoordinates = geocodeAddress(hotel.address());
                if (hotelCoordinates == null) {
                    errors.add("Geocoding returned no coordinates for hotel: "
                        + hotel.address());
                }
            } catch (IllegalStateException exception) {
                errors.add("Unable to geocode hotel address: " + hotel.address()
                    + " (" + errorMessage(exception) + ")");
            }
            if (hotelCoordinates == null) {
                return new ActivitySelection(List.of(), errors);
            }
        }

        List<Activity> selected = new ArrayList<>();
        Set<LocalDate> usedDates = new HashSet<>();
        double budgetUsed = 0;
        for (Activity activity : candidates) {
            if (usedDates.contains(activity.date())
                || activity.price() > remainingBudget - budgetUsed) {
                continue;
            }

            if (preferences.maxDistanceKm() != null
                && !isWithinDistance(
                    activity,
                    hotelCoordinates,
                    preferences.maxDistanceKm(),
                    errors
                )) {
                continue;
            }

            selected.add(activity);
            usedDates.add(activity.date());
            budgetUsed += activity.price();
        }
        return new ActivitySelection(selected, errors);
    }

    private boolean isWithinDistance(
        Activity activity,
        Coordinates hotelCoordinates,
        double maximumDistanceKm,
        List<String> errors
    ) {
        try {
            Coordinates activityCoordinates = geocodeAddress(activity.address());
            if (activityCoordinates == null) {
                errors.add("Geocoding returned no coordinates for activity: "
                    + activity.address());
                return false;
            }
            double distance = distanceService.calculateDistance(
                hotelCoordinates,
                activityCoordinates
            );
            if (!Double.isFinite(distance) || distance < 0) {
                errors.add("Distance service returned an invalid distance for activity: "
                    + activity.address());
                return false;
            }
            return distance <= maximumDistanceKm;
        } catch (IllegalStateException exception) {
            errors.add("Unable to determine distance for activity: "
                + activity.address() + " (" + errorMessage(exception) + ")");
            return false;
        }
    }

    private static String errorMessage(IllegalStateException exception) {
        return exception.getMessage() == null
            ? "Unknown service error"
            : exception.getMessage();
    }

    private Coordinates geocodeAddress(String address) {
        return coordinatesByAddress.computeIfAbsent(
            address,
            geocodingService::geocode
        );
    }

    private static boolean sameCity(String first, String second) {
        return first.strip().toLowerCase(Locale.ROOT)
            .equals(second.strip().toLowerCase(Locale.ROOT));
    }
}
