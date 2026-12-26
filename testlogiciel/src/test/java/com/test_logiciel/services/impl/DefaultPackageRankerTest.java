package com.test_logiciel.services.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.test_logiciel.models.*;
import com.test_logiciel.policies.ConnectionTimePolicy;
import com.test_logiciel.search.*;
import com.test_logiciel.services.PackageRanker;

import static org.junit.jupiter.api.Assertions.*;

class DefaultPackageRankerTest {

    private PackageRanker ranker;
    private TripRequest request;
    private ConnectionTimePolicy policy;

    @BeforeEach
    void setUp() {
        ranker = new DefaultPackageRanker();

        request = new TripRequest(
            "Bordeaux",
            "Paris",
            LocalDate.of(2027, 3, 15),
            3,
            1000.0
        );

        policy = city -> Duration.ofMinutes(30);
    }

    private SearchCriteria createCriteria(
        TransportSort transportSort,
        HotelSort hotelSort,
        RankingPriority rankingPriority
    ) {
        UserPreferences preferences = new UserPreferences(
            null,
            transportSort,
            null,
            hotelSort,
            Set.of(),
            null,
            rankingPriority
        );

        return new SearchCriteria(request, preferences);
    }

    private TravelPackage createPackage(
        double outboundPrice,
        double returnPrice,
        long outboundMinutes,
        long returnMinutes,
        double hotelPrice,
        double hotelNote
    ) {
        LocalDateTime outboundDeparture =
            request.startDate().atTime(8, 0);

        LocalDateTime returnDeparture =
            request.startDate().plusDays(request.nights()).atTime(18, 0);

        Trip outboundTrip = new Trip(
            request.origin(),
            request.destination(),
            Transports.TRAIN,
            outboundPrice,
            outboundDeparture,
            outboundDeparture.plusMinutes(outboundMinutes)
        );

        Trip returnTrip = new Trip(
            request.destination(),
            request.origin(),
            Transports.TRAIN,
            returnPrice,
            returnDeparture,
            returnDeparture.plusMinutes(returnMinutes)
        );

        Journey outboundJourney =
            new Journey(List.of(outboundTrip), policy);

        Journey returnJourney =
            new Journey(List.of(returnTrip), policy);

        Hotel hotel = new Hotel(
            "10 rue Victor Hugo",
            request.destination(),
            hotelNote,
            hotelPrice
        );

        return new TravelPackage(
            outboundJourney,
            returnJourney,
            hotel,
            request.nights(),
            List.of()
        );
    }


    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withTransportPrice_shouldSortByTotalTransportPrice(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE, HotelSort.PRICE, priority
        );

        TravelPackage first =
            createPackage(70, 30, 120, 150, 80, 4);

        TravelPackage second =
            createPackage(20, 90, 90, 90, 80, 4);

        TravelPackage third =
            createPackage(100, 20, 60, 60, 80, 4);

        assertEquals(
            List.of(first, second, third),
            ranker.sort(List.of(third, second, first), criteria)
        );
    }

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withEqualTransportPrices_shouldSortByDuration(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE, HotelSort.PRICE, priority
        );

        TravelPackage faster =
            createPackage(70, 30, 60, 90, 80, 4);

        TravelPackage slower =
            createPackage(20, 80, 120, 120, 80, 4);

        assertEquals(
            List.of(faster, slower),
            ranker.sort(List.of(slower, faster), criteria)
        );
    }

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withTransportDuration_shouldSortByTotalTransportDuration(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.DURATION, HotelSort.PRICE, priority
        );

        TravelPackage first =
            createPackage(80, 80, 90, 30, 80, 4);

        TravelPackage second =
            createPackage(60, 60, 30, 120, 80, 4);

        TravelPackage third =
            createPackage(20, 20, 150, 20, 80, 4);

        assertEquals(
            List.of(first, second, third),
            ranker.sort(List.of(third, second, first), criteria)
        );
    }

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withEqualTransportDurations_shouldSortByPrice(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.DURATION, HotelSort.PRICE, priority
        );

        TravelPackage cheaper =
            createPackage(40, 60, 60, 120, 80, 4);

        TravelPackage expensive =
            createPackage(70, 50, 90, 90, 80, 4);

        assertEquals(
            List.of(cheaper, expensive),
            ranker.sort(List.of(expensive, cheaper), criteria)
        );
    }

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withHotelPrice_shouldSortByHotelPrice(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE, HotelSort.PRICE, priority
        );

        TravelPackage cheaper =
            createPackage(50, 50, 120, 120, 60, 3);

        TravelPackage expensive =
            createPackage(50, 50, 120, 120, 80, 5);

        assertEquals(
            List.of(cheaper, expensive),
            ranker.sort(List.of(expensive, cheaper), criteria)
        );
    }

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withEqualHotelPrices_shouldSortByNote(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE, HotelSort.PRICE, priority
        );

        TravelPackage betterNote =
            createPackage(50, 50, 120, 120, 80, 5);

        TravelPackage lowerNote =
            createPackage(50, 50, 120, 120, 80, 3);

        assertEquals(
            List.of(betterNote, lowerNote),
            ranker.sort(List.of(lowerNote, betterNote), criteria)
        );
    }

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withHotelNote_shouldSortByDescendingNote(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE, HotelSort.NOTE, priority
        );

        TravelPackage betterNote =
            createPackage(50, 50, 120, 120, 100, 5);

        TravelPackage lowerNote =
            createPackage(50, 50, 120, 120, 60, 3);

        assertEquals(
            List.of(betterNote, lowerNote),
            ranker.sort(List.of(lowerNote, betterNote), criteria)
        );
    }

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void sort_withEqualHotelNotes_shouldSortByPrice(
        RankingPriority priority
    ) {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE, HotelSort.NOTE, priority
        );

        TravelPackage cheaper =
            createPackage(50, 50, 120, 120, 60, 4);

        TravelPackage expensive =
            createPackage(50, 50, 120, 120, 100, 4);

        assertEquals(
            List.of(cheaper, expensive),
            ranker.sort(List.of(expensive, cheaper), criteria)
        );
    }

    @Test
    void sort_withTransportPriority_shouldPrioritizeTransport() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.NOTE,
            RankingPriority.TRANSPORT
        );

        TravelPackage betterTransport =
            createPackage(30, 40, 120, 120, 120, 2);

        TravelPackage betterHotel =
            createPackage(50, 60, 60, 60, 60, 5);

        assertEquals(
            List.of(betterTransport, betterHotel),
            ranker.sort(List.of(betterHotel, betterTransport), criteria)
        );
    }

    @Test
    void sort_withHotelPriority_shouldPrioritizeHotel() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.NOTE,
            RankingPriority.HOTEL
        );

        TravelPackage betterTransport =
            createPackage(30, 40, 120, 120, 120, 2);

        TravelPackage betterHotel =
            createPackage(50, 60, 60, 60, 60, 5);

        assertEquals(
            List.of(betterHotel, betterTransport),
            ranker.sort(List.of(betterTransport, betterHotel), criteria)
        );
    }

    @Test
    void sort_withTransportPriority_shouldUseTransportTieBreakerBeforeHotel() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.NOTE,
            RankingPriority.TRANSPORT
        );

        TravelPackage fasterTransport =
            createPackage(50, 50, 60, 60, 100, 3);

        TravelPackage betterHotel =
            createPackage(50, 50, 120, 120, 60, 5);

        assertEquals(
            List.of(fasterTransport, betterHotel),
            ranker.sort(List.of(betterHotel, fasterTransport), criteria)
        );
    }

    @Test
    void sort_withHotelPriority_shouldUseHotelTieBreakerBeforeTransport() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.NOTE,
            RankingPriority.HOTEL
        );

        TravelPackage cheaperHotel =
            createPackage(80, 80, 120, 120, 60, 4);

        TravelPackage cheaperTransport =
            createPackage(30, 30, 60, 60, 100, 4);

        assertEquals(
            List.of(cheaperHotel, cheaperTransport),
            ranker.sort(List.of(cheaperTransport, cheaperHotel), criteria)
        );
    }

    @Test
    void sort_withEmptyList_shouldReturnEmptyList() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.PRICE,
            RankingPriority.TRANSPORT
        );

        assertTrue(ranker.sort(List.of(), criteria).isEmpty());
    }

    @Test
    void sort_withSinglePackage_shouldReturnSamePackage() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.PRICE,
            RankingPriority.TRANSPORT
        );

        TravelPackage travelPackage =
            createPackage(50, 50, 120, 120, 80, 4);

        assertEquals(
            List.of(travelPackage),
            ranker.sort(List.of(travelPackage), criteria)
        );
    }

    @Test
    void sort_withEqualCriteria_shouldPreserveInitialOrder() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.PRICE,
            RankingPriority.TRANSPORT
        );

        TravelPackage first =
            createPackage(40, 60, 90, 150, 80, 4);

        TravelPackage second =
            createPackage(60, 40, 150, 90, 80, 4);

        List<TravelPackage> packages = List.of(second, first);

        assertEquals(packages, ranker.sort(packages, criteria));
    }

    @Test
    void sort_shouldNotModifyOriginalList() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.PRICE,
            RankingPriority.TRANSPORT
        );

        TravelPackage cheaper =
            createPackage(30, 30, 120, 120, 80, 4);

        TravelPackage expensive =
            createPackage(50, 50, 120, 120, 80, 4);

        List<TravelPackage> packages =
            new ArrayList<>(List.of(expensive, cheaper));

        List<TravelPackage> result =
            ranker.sort(packages, criteria);

        assertEquals(List.of(expensive, cheaper), packages);
        assertEquals(List.of(cheaper, expensive), result);
    }

    @Test
    void sort_withNullPackages_shouldThrowException() {
        SearchCriteria criteria = createCriteria(
            TransportSort.PRICE,
            HotelSort.PRICE,
            RankingPriority.TRANSPORT
        );

        assertThrows(NullPointerException.class, () ->
            ranker.sort(null, criteria)
        );
    }

    @Test
    void sort_withNullCriteria_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            ranker.sort(List.of(), null)
        );
    }
}