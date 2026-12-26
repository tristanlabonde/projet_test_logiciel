package com.test_logiciel.services.impl;

import com.test_logiciel.models.TravelPackage;
import com.test_logiciel.search.SearchCriteria;
import com.test_logiciel.services.PackageRanker;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DefaultPackageRanker implements PackageRanker{

    public List<TravelPackage> sort( List<TravelPackage> packages, SearchCriteria criteria) {
        Objects.requireNonNull(packages);
        Objects.requireNonNull(criteria);

        Comparator<TravelPackage> transportByPrice = Comparator.comparingDouble(this::transportPrice);

        Comparator<TravelPackage> transportByDuration = Comparator.comparing(this::transportDuration);

        Comparator<TravelPackage> hotelByPrice = Comparator.comparingDouble(p -> p.hotel().pricePerNight());

        Comparator<TravelPackage> hotelByNote = Comparator.comparingDouble( (TravelPackage p) -> p.hotel().note() ).reversed();

        Comparator<TravelPackage> transportComparator =
            switch (criteria.preferences().transportSort()) {
                case PRICE ->
                    transportByPrice.thenComparing(transportByDuration);
                case DURATION ->
                    transportByDuration.thenComparing(transportByPrice);
            };

        Comparator<TravelPackage> hotelComparator =
            switch (criteria.preferences().hotelSort()) {
                case PRICE ->
                    hotelByPrice.thenComparing(hotelByNote);
                case NOTE ->
                    hotelByNote.thenComparing(hotelByPrice);
            };

        Comparator<TravelPackage> comparator =
            switch (criteria.preferences().rankingPriority()) {
                case TRANSPORT ->
                    transportComparator.thenComparing(hotelComparator);

                case HOTEL ->
                    hotelComparator.thenComparing(transportComparator);
            };

        return packages.stream()
            .sorted(comparator)
            .toList();
    }

    private double transportPrice(TravelPackage travelPackage) {
        return travelPackage.outboundJourney().price()
             + travelPackage.returnJourney().price();
    }

    private Duration transportDuration(TravelPackage travelPackage) {
        return travelPackage.outboundJourney().duration()
            .plus(travelPackage.returnJourney().duration());
    }
}