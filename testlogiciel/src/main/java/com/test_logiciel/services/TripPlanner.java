package com.test_logiciel.services;

import com.test_logiciel.models.Hotel;
import com.test_logiciel.models.Journey;
import com.test_logiciel.models.Transports;
import com.test_logiciel.models.TravelPackage;
import com.test_logiciel.search.ActivitySelection;
import com.test_logiciel.search.EmptyReason;
import java.util.ArrayList;
import java.util.List;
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
        Objects.requireNonNull(criteria);
        var request = criteria.request();
        List<Transports> transports = criteria.preferences().transport() == null
            ? List.of(Transports.values())
            : List.of(criteria.preferences().transport());

        List<Journey> outboundJourneys = new ArrayList<>();
        try {
            for (Transports transport : transports) {
                outboundJourneys.addAll(journeyFinder.find(
                    request.origin(),
                    request.destination(),
                    request.startDate(),
                    transport
                ));
            }
        } catch (IllegalStateException exception) {
            return unavailable(exception);
        }
        if (outboundJourneys.isEmpty()) {
            return empty(EmptyReason.NO_OUTBOUND);
        }

        List<Journey> returnJourneys = new ArrayList<>();
        try {
            var returnDate = request.startDate().plusDays(request.nights());
            for (Transports transport : transports) {
                returnJourneys.addAll(journeyFinder.find(
                    request.destination(),
                    request.origin(),
                    returnDate,
                    transport
                ));
            }
        } catch (IllegalStateException exception) {
            return unavailable(exception);
        }
        if (returnJourneys.isEmpty()) {
            return empty(EmptyReason.NO_RETURN);
        }

        List<Hotel> hotels;
        try {
            hotels = hotelFinder.find(criteria);
        } catch (IllegalStateException exception) {
            return unavailable(exception);
        }
        if (hotels.isEmpty()) {
            return empty(EmptyReason.NO_HOTEL);
        }

        List<TravelPackage> packages = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        boolean overBudget = false;
        for (Journey outboundJourney : outboundJourneys) {
            for (Journey returnJourney : returnJourneys) {
                for (Hotel hotel : hotels) {
                    double basePrice = outboundJourney.price()
                        + returnJourney.price()
                        + hotel.pricePerNight() * request.nights();
                    if (basePrice > request.maxBudget()) {
                        overBudget = true;
                        continue;
                    }

                    ActivitySelection activitySelection;
                    try {
                        activitySelection = activitySelector.select(
                            criteria,
                            hotel,
                            request.maxBudget() - basePrice
                        );
                    } catch (IllegalStateException exception) {
                        errors.add(messageOrFallback(
                            exception,
                            "Activity data is unavailable"
                        ));
                        activitySelection = new ActivitySelection(
                            List.of(),
                            List.of()
                        );
                    }
                    for (String error : activitySelection.errors()) {
                        if (!errors.contains(error)) {
                            errors.add(error);
                        }
                    }
                    double activitiesPrice = activitySelection.activities()
                        .stream()
                        .mapToDouble(activity -> activity.price())
                        .sum();
                    if (activitiesPrice > request.maxBudget() - basePrice) {
                        throw new IllegalStateException(
                            "Activity selection exceeded the remaining budget"
                        );
                    }
                    packages.add(new TravelPackage(
                        outboundJourney,
                        returnJourney,
                        hotel,
                        request.nights(),
                        activitySelection.activities()
                    ));
                }
            }
        }

        if (packages.isEmpty()) {
            return empty(overBudget ? EmptyReason.OVER_BUDGET : EmptyReason.NO_HOTEL);
        }
        return new SearchResult(packageRanker.sort(packages, criteria), null, errors);
    }

    private static SearchResult empty(EmptyReason reason) {
        return new SearchResult(List.of(), reason, List.of());
    }

    private static SearchResult unavailable(IllegalStateException exception) {
        return new SearchResult(
            List.of(),
            EmptyReason.DATA_UNAVAILABLE,
            List.of(messageOrFallback(exception, "Search data is unavailable"))
        );
    }

    private static String messageOrFallback(
        IllegalStateException exception,
        String fallback
    ) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}
