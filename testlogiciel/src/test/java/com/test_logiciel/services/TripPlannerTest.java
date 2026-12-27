package com.test_logiciel.services;

import com.test_logiciel.models.*;
import com.test_logiciel.policies.ConnectionTimePolicy;
import com.test_logiciel.search.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TripPlannerTest {
    private JourneyFinder journeyFinder;
    private HotelFinder hotelFinder;
    private ActivitySelector activitySelector;
    private PackageRanker packageRanker;
    private TripPlanner planner;
    private SearchCriteria criteria;
    private Journey outbound;
    private Journey returning;
    private Hotel hotel;
    private LocalDate startDate;

    @BeforeEach
    void setUp() {
        journeyFinder = mock(JourneyFinder.class);
        hotelFinder = mock(HotelFinder.class);
        activitySelector = mock(ActivitySelector.class);
        packageRanker = mock(PackageRanker.class);
        planner = new TripPlanner(
            journeyFinder, hotelFinder, activitySelector, packageRanker
        );
        startDate = LocalDate.of(2027, 3, 15);
        TripRequest request = new TripRequest("Bordeaux", "Paris", startDate, 2, 300);
        criteria = criteria(request, Transports.TRAIN);
        ConnectionTimePolicy policy = city -> Duration.ZERO;
        outbound = new Journey(List.of(trip("Bordeaux", "Paris", startDate, 100)), policy);
        returning = new Journey(List.of(
            trip("Paris", "Bordeaux", startDate.plusDays(2), 80)
        ), policy);
        hotel = new Hotel("Hotel address", "Paris", 4, 50);
    }

    @Test
    void constructor_rejectsNullDependencies() {
        assertAll(
            () -> assertThrows(NullPointerException.class, () ->
                new TripPlanner(null, hotelFinder, activitySelector, packageRanker)),
            () -> assertThrows(NullPointerException.class, () ->
                new TripPlanner(journeyFinder, null, activitySelector, packageRanker)),
            () -> assertThrows(NullPointerException.class, () ->
                new TripPlanner(journeyFinder, hotelFinder, null, packageRanker)),
            () -> assertThrows(NullPointerException.class, () ->
                new TripPlanner(journeyFinder, hotelFinder, activitySelector, null))
        );
    }

    @Test
    void search_rejectsNullCriteria() {
        assertThrows(NullPointerException.class, () -> planner.search(null));
        verifyNoInteractions(journeyFinder, hotelFinder, activitySelector, packageRanker);
    }

    @Test
    void search_buildsAndRanksPackagesWithinTotalBudget() {
        Activity included = new Activity(
            "Museum", startDate.plusDays(1), ActivityCategories.EXPOSITION, 20, "Paris"
        );
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of(hotel));
        when(activitySelector.select(criteria, hotel, 20))
            .thenReturn(new ActivitySelection(List.of(included), List.of()));
        when(packageRanker.sort(any(), eq(criteria))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        SearchResult result = planner.search(criteria);

        assertEquals(1, result.packages().size());
        assertEquals(300, result.packages().get(0).totalPrice(), 0.001);
        assertNull(result.emptyReason());
        verify(packageRanker).sort(any(), eq(criteria));
    }

    @Test
    void search_returnsNoOutboundWhenNoOutboundJourneyExists() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of());

        SearchResult result = planner.search(criteria);

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.NO_OUTBOUND, result.emptyReason());
        verifyNoInteractions(hotelFinder, activitySelector, packageRanker);
    }

    @Test
    void search_returnsNoReturnWhenNoReturnJourneyExists() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of());

        SearchResult result = planner.search(criteria);

        assertEquals(EmptyReason.NO_RETURN, result.emptyReason());
        verifyNoInteractions(hotelFinder, activitySelector, packageRanker);
    }

    @Test
    void search_reportsUnavailableJourneyData() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenThrow(new IllegalStateException("Trips file unavailable"));

        SearchResult result = planner.search(criteria);

        assertEquals(EmptyReason.DATA_UNAVAILABLE, result.emptyReason());
        assertEquals(List.of("Trips file unavailable"), result.errors());
        verifyNoInteractions(hotelFinder, activitySelector, packageRanker);
    }

    @Test
    void search_usesFallbackMessageWhenJourneyFailureHasNoMessage() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenThrow(new IllegalStateException());

        SearchResult result = planner.search(criteria);

        assertEquals(EmptyReason.DATA_UNAVAILABLE, result.emptyReason());
        assertEquals(List.of("Search data is unavailable"), result.errors());
    }

    @Test
    void search_reportsUnavailableReturnData() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenThrow(new IllegalStateException("Return trips unavailable"));

        SearchResult result = planner.search(criteria);

        assertEquals(EmptyReason.DATA_UNAVAILABLE, result.emptyReason());
        assertEquals(List.of("Return trips unavailable"), result.errors());
        verifyNoInteractions(hotelFinder, activitySelector, packageRanker);
    }

    @Test
    void search_reportsUnavailableHotelData() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria))
            .thenThrow(new IllegalStateException("Hotel data unavailable"));

        SearchResult result = planner.search(criteria);

        assertEquals(EmptyReason.DATA_UNAVAILABLE, result.emptyReason());
        assertEquals(List.of("Hotel data unavailable"), result.errors());
        verifyNoInteractions(activitySelector, packageRanker);
    }

    @Test
    void search_returnsNoHotelWhenNoMatchingHotelsExist() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of());

        SearchResult result = planner.search(criteria);

        assertEquals(EmptyReason.NO_HOTEL, result.emptyReason());
        verifyNoInteractions(activitySelector, packageRanker);
    }

    @Test
    void search_keepsPackageAndReportsActivitySelectorFailure() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of(hotel));
        when(activitySelector.select(criteria, hotel, 20))
            .thenThrow(new IllegalStateException("Activity data unavailable"));
        when(packageRanker.sort(any(), eq(criteria))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        SearchResult result = planner.search(criteria);

        assertEquals(1, result.packages().size());
        assertTrue(result.packages().get(0).activities().isEmpty());
        assertEquals(List.of("Activity data unavailable"), result.errors());
        assertNull(result.emptyReason());
    }

    @Test
    void search_usesFallbackMessageWhenActivityFailureHasNoMessage() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of(hotel));
        when(activitySelector.select(criteria, hotel, 20))
            .thenThrow(new IllegalStateException());
        when(packageRanker.sort(any(), eq(criteria))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        SearchResult result = planner.search(criteria);

        assertEquals(List.of("Activity data is unavailable"), result.errors());
        assertEquals(1, result.packages().size());
    }

    @Test
    void search_usesFallbackMessageWhenActivityFailureMessageIsBlank() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of(hotel));
        when(activitySelector.select(criteria, hotel, 20))
            .thenThrow(new IllegalStateException(" "));
        when(packageRanker.sort(any(), eq(criteria))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        SearchResult result = planner.search(criteria);

        assertEquals(List.of("Activity data is unavailable"), result.errors());
        assertEquals(1, result.packages().size());
    }

    @Test
    void search_reportsErrorsReturnedWithActivitySelection() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of(hotel));
        when(activitySelector.select(criteria, hotel, 20)).thenReturn(
            new ActivitySelection(List.of(), List.of("Could not geocode one activity"))
        );
        when(packageRanker.sort(any(), eq(criteria))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        SearchResult result = planner.search(criteria);

        assertEquals(1, result.packages().size());
        assertEquals(List.of("Could not geocode one activity"), result.errors());
    }

    @Test
    void search_rejectsAnActivitySelectionThatExceedsRemainingBudget() {
        Activity tooExpensive = new Activity(
            "Museum", startDate.plusDays(1), ActivityCategories.EXPOSITION, 21, "Paris"
        );
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of(hotel));
        when(activitySelector.select(criteria, hotel, 20)).thenReturn(
            new ActivitySelection(List.of(tooExpensive), List.of())
        );

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> planner.search(criteria)
        );

        assertEquals(
            "Activity selection exceeded the remaining budget",
            exception.getMessage()
        );
        verifyNoInteractions(packageRanker);
    }

    @Test
    void search_propagatesRankingFailure() {
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(criteria)).thenReturn(List.of(hotel));
        when(activitySelector.select(criteria, hotel, 20))
            .thenReturn(new ActivitySelection(List.of(), List.of()));
        when(packageRanker.sort(any(), eq(criteria)))
            .thenThrow(new IllegalArgumentException("Invalid package ranking"));

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> planner.search(criteria)
        );

        assertEquals("Invalid package ranking", exception.getMessage());
    }

    @Test
    void search_returnsOverBudgetWhenNoCombinationFits() {
        SearchCriteria lowBudgetCriteria = criteria(
            new TripRequest("Bordeaux", "Paris", startDate, 2, 279),
            Transports.TRAIN
        );
        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));
        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));
        when(hotelFinder.find(lowBudgetCriteria)).thenReturn(List.of(hotel));

        SearchResult result = planner.search(lowBudgetCriteria);

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.OVER_BUDGET, result.emptyReason());
        verifyNoInteractions(activitySelector, packageRanker);
    }

    @Test
    void search_usesBothTransportModesWhenNoPreferenceIsSet() {
        SearchCriteria noPreference = criteria(
            new TripRequest("Bordeaux", "Paris", startDate, 2, 300),
            null
        );
        when(journeyFinder.find(any(), any(), any(), any())).thenReturn(List.of());

        SearchResult result = planner.search(noPreference);

        assertEquals(EmptyReason.NO_OUTBOUND, result.emptyReason());
        verify(journeyFinder).find("Bordeaux", "Paris", startDate, Transports.TRAIN);
        verify(journeyFinder).find("Bordeaux", "Paris", startDate, Transports.AVION);
    }

    private static SearchCriteria criteria(TripRequest request, Transports transport) {
        return new SearchCriteria(request, new UserPreferences(
            transport,
            TransportSort.PRICE,
            null,
            HotelSort.PRICE,
            Set.of(),
            null,
            RankingPriority.TRANSPORT
        ));
    }

    private static Trip trip(String from, String to, LocalDate date, double price) {
        return new Trip(
            from, to, Transports.TRAIN, price,
            LocalDateTime.of(date, java.time.LocalTime.of(8, 0)),
            LocalDateTime.of(date, java.time.LocalTime.of(10, 0))
        );
    }
}
