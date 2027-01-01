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
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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

    @Test
    void search_withoutTransportPreference_shouldAllowMixedTransports() {
        SearchCriteria noPreference = criteria(criteria.request(), null);

        Journey flightReturn = new Journey(
            List.of(new Trip(
                "Paris", "Bordeaux", Transports.AVION, 80,
                startDate.plusDays(2).atTime(8, 0),
                startDate.plusDays(2).atTime(10, 0)
            )),
            city -> Duration.ZERO
        );

        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));

        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.AVION))
            .thenReturn(List.of());

        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of());

        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.AVION))
            .thenReturn(List.of(flightReturn));

        when(hotelFinder.find(noPreference))
            .thenReturn(List.of(hotel));

        when(activitySelector.select(noPreference, hotel, 20))
            .thenReturn(new ActivitySelection(List.of(), List.of()));

        when(packageRanker.sort(any(), eq(noPreference)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        SearchResult result = planner.search(noPreference);

        assertEquals(1, result.packages().size());

        TravelPackage travelPackage = result.packages().get(0);

        assertEquals(outbound, travelPackage.outboundJourney());
        assertEquals(flightReturn, travelPackage.returnJourney());
        assertNull(result.emptyReason());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void search_withTrainPreference_shouldRejectFlightReturn() {
        Journey flightReturn = new Journey(
            List.of(new Trip(
                "Paris", "Bordeaux", Transports.AVION, 80,
                startDate.plusDays(2).atTime(8, 0),
                startDate.plusDays(2).atTime(10, 0)
            )),
            city -> Duration.ZERO
        );

        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));

        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of());

        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.AVION))
            .thenReturn(List.of(flightReturn));

        SearchResult result = planner.search(criteria);

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.NO_RETURN, result.emptyReason());

        verify(journeyFinder, never())
            .find(anyString(), anyString(), any(), eq(Transports.AVION));

        verifyNoInteractions(hotelFinder, activitySelector, packageRanker);
    }

    @Test
    void search_withMultipleCompatibleOptions_shouldReturnAllCombinations() {
        ConnectionTimePolicy policy = city -> Duration.ZERO;

        Journey secondOutbound = new Journey(
            List.of(trip("Bordeaux", "Paris", startDate, 90)),
            policy
        );

        Journey secondReturn = new Journey(
            List.of(trip("Paris", "Bordeaux", startDate.plusDays(2), 65)),
            policy
        );

        Hotel secondHotel = new Hotel(
            "Second hotel address", "Paris", 3, 40
        );

        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound, secondOutbound));

        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning, secondReturn));

        when(hotelFinder.find(criteria))
            .thenReturn(List.of(hotel, secondHotel));

        when(activitySelector.select(eq(criteria), any(Hotel.class), anyDouble()))
            .thenReturn(new ActivitySelection(List.of(), List.of()));

        when(packageRanker.sort(any(), eq(criteria)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        SearchResult result = planner.search(criteria);

        Set<TravelPackage> expected = Set.of(
            new TravelPackage(outbound, returning, hotel, 2, List.of()),
            new TravelPackage(outbound, returning, secondHotel, 2, List.of()),

            new TravelPackage(outbound, secondReturn, hotel, 2, List.of()),
            new TravelPackage(outbound, secondReturn, secondHotel, 2, List.of()),

            new TravelPackage(secondOutbound, returning, hotel, 2, List.of()),
            new TravelPackage(secondOutbound, returning, secondHotel, 2, List.of()),

            new TravelPackage(secondOutbound, secondReturn, hotel, 2, List.of()),
            new TravelPackage(secondOutbound, secondReturn, secondHotel, 2, List.of())
        );

        assertEquals(8, result.packages().size());
        assertEquals(expected, Set.copyOf(result.packages()));
        assertNull(result.emptyReason());
        assertTrue(result.errors().isEmpty());

        verify(activitySelector, times(8))
            .select(eq(criteria), any(Hotel.class), anyDouble());

        verify(activitySelector).select(criteria, hotel, 20);
        verify(activitySelector).select(criteria, hotel, 35);
        verify(activitySelector).select(criteria, hotel, 30);
        verify(activitySelector).select(criteria, hotel, 45);

        verify(activitySelector).select(criteria, secondHotel, 40);
        verify(activitySelector).select(criteria, secondHotel, 55);
        verify(activitySelector).select(criteria, secondHotel, 50);
        verify(activitySelector).select(criteria, secondHotel, 65);
    }

    @Test
    void search_withMixedBudgetOptions_shouldReturnOnlyAffordablePackages() {
        Hotel exactBudgetHotel = new Hotel(
            "Exact budget hotel", "Paris", 4, 60
        );

        Hotel expensiveHotel = new Hotel(
            "Expensive hotel", "Paris", 5, 61
        );

        when(journeyFinder.find("Bordeaux", "Paris", startDate, Transports.TRAIN))
            .thenReturn(List.of(outbound));

        when(journeyFinder.find("Paris", "Bordeaux", startDate.plusDays(2), Transports.TRAIN))
            .thenReturn(List.of(returning));

        when(hotelFinder.find(criteria))
            .thenReturn(List.of(hotel, exactBudgetHotel, expensiveHotel));

        when(activitySelector.select(criteria, hotel, 20))
            .thenReturn(new ActivitySelection(List.of(), List.of()));

        when(activitySelector.select(criteria, exactBudgetHotel, 0))
            .thenReturn(new ActivitySelection(List.of(), List.of()));

        when(packageRanker.sort(any(), eq(criteria)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        SearchResult result = planner.search(criteria);

        assertEquals(2, result.packages().size());

        assertEquals(
            Set.of(
                new TravelPackage(outbound, returning, hotel, 2, List.of()),
                new TravelPackage(outbound, returning, exactBudgetHotel, 2, List.of())
            ),
            Set.copyOf(result.packages())
        );

        assertTrue(result.packages().stream()
            .allMatch(travelPackage -> travelPackage.totalPrice() <= 300));

        assertNull(result.emptyReason());
        assertTrue(result.errors().isEmpty());

        verify(activitySelector, never())
            .select(eq(criteria), eq(expensiveHotel), anyDouble());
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
