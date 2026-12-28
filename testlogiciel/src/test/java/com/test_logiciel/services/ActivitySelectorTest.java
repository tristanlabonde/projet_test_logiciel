package com.test_logiciel.services;

import com.test_logiciel.geocoding.Coordinates;
import com.test_logiciel.models.Activity;
import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Hotel;
import com.test_logiciel.models.Transports;
import com.test_logiciel.repositories.ActivityRepository;
import com.test_logiciel.search.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ActivitySelectorTest {
    private ActivityRepository repository;
    private GeocodingService geocodingService;
    private DistanceService distanceService;
    private ActivitySelector selector;
    private Hotel hotel;
    private TripRequest request;

    @BeforeEach
    void setUp() {
        repository = mock(ActivityRepository.class);
        geocodingService = mock(GeocodingService.class);
        distanceService = mock(DistanceService.class);
        selector = new ActivitySelector(repository, geocodingService, distanceService);
        hotel = new Hotel("Hotel address", "Paris", 4, 100);
        request = new TripRequest(
            "Bordeaux", "Paris", LocalDate.of(2027, 3, 15), 2, 500
        );
    }

    @Test
    void constructor_rejectsNullDependencies() {
        assertAll(
            () -> assertThrows(NullPointerException.class, () ->
                new ActivitySelector(null, geocodingService, distanceService)),
            () -> assertThrows(NullPointerException.class, () ->
                new ActivitySelector(repository, null, distanceService)),
            () -> assertThrows(NullPointerException.class, () ->
                new ActivitySelector(repository, geocodingService, null))
        );
    }

    @Test
    void select_rejectsNullCriteriaOrHotelBeforeReadingRepository() {
        assertAll(
            () -> assertThrows(NullPointerException.class, () ->
                selector.select(null, hotel, 10)),
            () -> assertThrows(NullPointerException.class, () ->
                selector.select(criteria(Set.of(), null), null, 10))
        );
        verifyNoInteractions(repository, geocodingService, distanceService);
    }

    @Test
    void select_filtersCategoryStayDatesAndRemainingBudget() {
        Activity sport = activity("sport", request.startDate().plusDays(1),
            ActivityCategories.SPORT, 30);
        Activity exhibition = activity("exhibition", request.startDate(),
            ActivityCategories.EXPOSITION, 20);
        Activity tooExpensive = activity("expensive", request.startDate(),
            ActivityCategories.SPORT, 80);
        Activity onReturnDay = activity("return-day", request.startDate().plusDays(2),
            ActivityCategories.SPORT, 5);
        when(repository.findByCity("Paris"))
            .thenReturn(List.of(sport, exhibition, tooExpensive, onReturnDay));

        ActivitySelection result = selector.select(
            criteria(Set.of(ActivityCategories.SPORT), null), hotel, 50
        );

        assertEquals(List.of(sport), result.activities());
        assertTrue(result.errors().isEmpty());
        verifyNoInteractions(geocodingService, distanceService);
    }

    @Test
    void select_includesActivityAtMaximumDistanceAndReportsGeocodingFailure() {
        Activity nearby = activity("nearby", request.startDate(),
            ActivityCategories.SPORT, 10);
        Activity tooFar = activity("too-far", request.startDate().plusDays(1),
            ActivityCategories.SPORT, 10);
        Activity unavailable = activity("unavailable", request.startDate().plusDays(1),
            ActivityCategories.SPORT, 10);
        when(repository.findByCity("Paris"))
            .thenReturn(List.of(nearby, tooFar, unavailable));
        when(geocodingService.geocode(hotel.address()))
            .thenReturn(new Coordinates(48.85, 2.35));
        when(geocodingService.geocode("nearby")).thenReturn(new Coordinates(48.86, 2.35));
        when(geocodingService.geocode("too-far")).thenReturn(new Coordinates(48.87, 2.35));
        when(geocodingService.geocode("unavailable"))
            .thenThrow(new IllegalStateException("service offline"));
        when(distanceService.calculateDistance(any(), any()))
            .thenReturn(5.0, 5.01);

        ActivitySelection result = selector.select(
            criteria(Set.of(), 5.0), hotel, 20
        );

        assertEquals(List.of(nearby), result.activities());
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("service offline"));
    }

    @Test
    void select_returnsNoActivitiesWhenHotelGeocodingFails() {
        Activity activity = activity("museum", request.startDate(),
            ActivityCategories.EXPOSITION, 10);
        when(repository.findByCity("Paris")).thenReturn(List.of(activity));
        when(geocodingService.geocode(hotel.address()))
            .thenThrow(new IllegalStateException("geocoder offline"));

        ActivitySelection result = selector.select(
            criteria(Set.of(), 10.0), hotel, 20
        );

        assertTrue(result.activities().isEmpty());
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("geocoder offline"));
        verify(geocodingService, never()).geocode(activity.address());
        verifyNoInteractions(distanceService);
    }

    @Test
    void select_reportsMissingHotelCoordinatesWithoutTryingActivities() {
        Activity activity = activity("museum", request.startDate(),
            ActivityCategories.EXPOSITION, 10);
        when(repository.findByCity("Paris")).thenReturn(List.of(activity));
        when(geocodingService.geocode(hotel.address())).thenReturn(null);

        ActivitySelection result = selector.select(
            criteria(Set.of(), 10.0), hotel, 20
        );

        assertTrue(result.activities().isEmpty());
        assertEquals(
            List.of("Geocoding returned no coordinates for hotel: " + hotel.address()),
            result.errors()
        );
        verify(geocodingService, never()).geocode(activity.address());
        verifyNoInteractions(distanceService);
    }

    @Test
    void select_usesFallbackWhenHotelGeocodingExceptionHasNoMessage() {
        when(repository.findByCity("Paris")).thenReturn(List.of());
        when(geocodingService.geocode(hotel.address()))
            .thenThrow(new IllegalStateException());

        ActivitySelection result = selector.select(
            criteria(Set.of(), 10.0), hotel, 20
        );

        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("Unknown service error"));
    }

    @Test
    void select_reportsMissingActivityCoordinatesAndContinues() {
        Activity withoutCoordinates = activity("missing", request.startDate(),
            ActivityCategories.SPORT, 10);
        Activity valid = activity("valid", request.startDate().plusDays(1),
            ActivityCategories.SPORT, 10);
        when(repository.findByCity("Paris"))
            .thenReturn(List.of(withoutCoordinates, valid));
        when(geocodingService.geocode(hotel.address()))
            .thenReturn(new Coordinates(48.85, 2.35));
        when(geocodingService.geocode("missing")).thenReturn(null);
        when(geocodingService.geocode("valid")).thenReturn(new Coordinates(48.86, 2.35));
        when(distanceService.calculateDistance(any(), any())).thenReturn(2.0);

        ActivitySelection result = selector.select(
            criteria(Set.of(), 10.0), hotel, 20
        );

        assertEquals(List.of(valid), result.activities());
        assertEquals(
            List.of("Geocoding returned no coordinates for activity: missing"),
            result.errors()
        );
    }

    @Test
    void select_reportsDistanceServiceFailureAndContinues() {
        Activity unavailable = activity("unavailable", request.startDate(),
            ActivityCategories.SPORT, 10);
        Activity valid = activity("valid", request.startDate().plusDays(1),
            ActivityCategories.SPORT, 10);
        when(repository.findByCity("Paris")).thenReturn(List.of(unavailable, valid));
        when(geocodingService.geocode(hotel.address()))
            .thenReturn(new Coordinates(48.85, 2.35));
        when(geocodingService.geocode("unavailable"))
            .thenReturn(new Coordinates(48.86, 2.35));
        when(geocodingService.geocode("valid")).thenReturn(new Coordinates(48.87, 2.35));
        when(distanceService.calculateDistance(any(), any()))
            .thenThrow(new IllegalStateException("distance service offline"))
            .thenReturn(2.0);

        ActivitySelection result = selector.select(
            criteria(Set.of(), 10.0), hotel, 20
        );

        assertEquals(List.of(valid), result.activities());
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("distance service offline"));
    }

    @Test
    void select_reportsNonFiniteOrNegativeDistances() {
        List<Activity> activities = List.of(
            activity("nan", request.startDate(), ActivityCategories.SPORT, 1),
            activity("infinite", request.startDate(), ActivityCategories.SPORT, 1),
            activity("negative", request.startDate(), ActivityCategories.SPORT, 1)
        );
        when(repository.findByCity("Paris")).thenReturn(activities);
        when(geocodingService.geocode(hotel.address()))
            .thenReturn(new Coordinates(48.85, 2.35));
        when(geocodingService.geocode("nan")).thenReturn(new Coordinates(48.86, 2.35));
        when(geocodingService.geocode("infinite")).thenReturn(new Coordinates(48.87, 2.35));
        when(geocodingService.geocode("negative")).thenReturn(new Coordinates(48.88, 2.35));
        when(distanceService.calculateDistance(any(), any()))
            .thenReturn(Double.NaN, Double.POSITIVE_INFINITY, -1.0);

        ActivitySelection result = selector.select(
            criteria(Set.of(), 10.0), hotel, 20
        );

        assertTrue(result.activities().isEmpty());
        assertEquals(3, result.errors().size());
        assertTrue(result.errors().stream()
            .allMatch(error -> error.contains("invalid distance")));
    }

    @Test
    void select_rejectsNegativeOrNonFiniteBudget() {
        assertThrows(IllegalArgumentException.class, () ->
            selector.select(criteria(Set.of(), null), hotel, -1)
        );
        assertThrows(IllegalArgumentException.class, () ->
            selector.select(criteria(Set.of(), null), hotel, Double.NaN)
        );
        assertThrows(IllegalArgumentException.class, () ->
            selector.select(criteria(Set.of(), null), hotel, Double.POSITIVE_INFINITY)
        );
    }

    @Test
    void select_propagatesActivityRepositoryFailure() {
        IllegalStateException repositoryFailure =
            new IllegalStateException("Activity file unavailable");
        when(repository.findByCity("Paris")).thenThrow(repositoryFailure);

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> selector.select(criteria(Set.of(), null), hotel, 20)
        );

        assertSame(repositoryFailure, exception);
        verifyNoInteractions(geocodingService, distanceService);
    }

    private SearchCriteria criteria(Set<ActivityCategories> categories, Double maxDistance) {
        return new SearchCriteria(request, new UserPreferences(
            Transports.TRAIN,
            TransportSort.PRICE,
            null,
            HotelSort.PRICE,
            categories,
            maxDistance,
            RankingPriority.TRANSPORT
        ));
    }

    @Test
    void select_acceptsFreeActivityWithZeroRemainingBudget() {
        Activity free = activity(
            "Free museum",
            request.startDate(),
            ActivityCategories.EXPOSITION,
            0
        );

        when(repository.findByCity("Paris")).thenReturn(List.of(free));

        ActivitySelection result = selector.select(
            criteria(Set.of(), null), hotel, 0
        );

        assertEquals(List.of(free), result.activities());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void select_excludesActivitiesFromOtherCities() {
        Activity wrongCity = new Activity(
            "Museum in Lyon",
            request.startDate(),
            ActivityCategories.EXPOSITION,
            10,
            "Lyon"
        );

        Activity valid = new Activity(
            "Museum in Paris",
            request.startDate().plusDays(1),
            ActivityCategories.EXPOSITION,
            10,
            " pArIs "
        );

        when(repository.findByCity("Paris")).thenReturn(List.of(wrongCity, valid));

        ActivitySelection result = selector.select(
            criteria(Set.of(), null), hotel, 20
        );

        assertEquals(List.of(valid), result.activities());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void select_doesNotExceedCumulativeBudget() {
        Activity first = activity(
            "First activity",
            request.startDate(),
            ActivityCategories.SPORT,
            30
        );

        Activity second = activity(
            "Second activity",
            request.startDate().plusDays(1),
            ActivityCategories.EXPOSITION,
            30
        );

        when(repository.findByCity("Paris")).thenReturn(List.of(first, second));

        ActivitySelection result = selector.select(
            criteria(Set.of(), null), hotel, 50
        );

        assertEquals(1, result.activities().size());

        assertTrue(
            List.of(first, second).contains(result.activities().get(0))
        );

        assertTrue(
            result.activities().stream()
                .mapToDouble(Activity::price)
                .sum() <= 50
        );
    }

    @Test
    void select_acceptsZeroDistance() {
        Activity nearby = activity(
            "Nearby activity",
            request.startDate(),
            ActivityCategories.SPORT,
            10
        );

        Coordinates coordinates = new Coordinates(48.85, 2.35);

        when(repository.findByCity("Paris")).thenReturn(List.of(nearby));

        when(geocodingService.geocode(hotel.address())).thenReturn(coordinates);

        when(geocodingService.geocode(nearby.address())).thenReturn(coordinates);

        when(distanceService.calculateDistance(coordinates, coordinates)).thenReturn(0.0);

        ActivitySelection result = selector.select(
            criteria(Set.of(), 0.0), hotel, 20
        );

        assertEquals(List.of(nearby), result.activities());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void select_excludesActivitiesBeforeStay() {
        Activity before = activity(
            "Before stay",
            request.startDate().minusDays(1),
            ActivityCategories.SPORT,
            10
        );

        Activity valid = activity(
            "During stay",
            request.startDate(),
            ActivityCategories.SPORT,
            10
        );

        when(repository.findByCity("Paris"))
            .thenReturn(List.of(before, valid));

        ActivitySelection result = selector.select(
            criteria(Set.of(), null), hotel, 50
        );

        assertEquals(List.of(valid), result.activities());
    }

    @Test
    void select_keepsOnlyCheapestActivityPerDay() {
        Activity expensive = activity(
            "Expensive activity",
            request.startDate(),
            ActivityCategories.SPORT,
            30
        );

        Activity cheaper = activity(
            "Cheap activity",
            request.startDate(),
            ActivityCategories.EXPOSITION,
            10
        );

        Activity nextDay = activity(
            "Next day activity",
            request.startDate().plusDays(1),
            ActivityCategories.MUSIQUE,
            20
        );

        when(repository.findByCity("Paris")).thenReturn(List.of(expensive, cheaper, nextDay));

        ActivitySelection result = selector.select(
            criteria(Set.of(), null), hotel, 100
        );

        assertEquals(List.of(cheaper, nextDay), result.activities());
    }

    @Test
    void select_maximizesNumberOfActivitiesWithinRemainingBudget() {
        request = new TripRequest(
            "Bordeaux", "Paris", LocalDate.of(2027, 3, 15), 3, 500.0
        );

        Activity expensive = activity(
            "Activity 1",
            request.startDate(),
            ActivityCategories.SPORT,
            60.0
        );

        Activity cheaper1 = activity(
            "Activity 2",
            request.startDate().plusDays(1),
            ActivityCategories.SPORT,
            30.0
        );

        Activity cheaper2 = activity(
            "Activity 3",
            request.startDate().plusDays(2),
            ActivityCategories.SPORT,
            30.0
        );

        when(repository.findByCity("Paris"))
            .thenReturn(List.of(expensive, cheaper1, cheaper2));

        ActivitySelection result = selector.select(
            criteria(Set.of(), null),
            hotel,
            60.0
        );

        assertEquals(2, result.activities().size());
        assertTrue(result.activities().containsAll(List.of(cheaper1, cheaper2)));
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void select_returnsActivitiesInChronologicalOrder() {
        Activity firstDay = activity(
            "First day activity",
            request.startDate(),
            ActivityCategories.SPORT,
            40.0
        );

        Activity secondDay = activity(
            "Second day activity",
            request.startDate().plusDays(1),
            ActivityCategories.EXPOSITION,
            10.0
        );

        when(repository.findByCity("Paris"))
            .thenReturn(List.of(firstDay, secondDay));

        ActivitySelection result = selector.select(
            criteria(Set.of(), null), hotel, 50.0
        );

        assertEquals(List.of(firstDay, secondDay), result.activities());
    }

    private static Activity activity(
        String address,
        LocalDate date,
        ActivityCategories category,
        double price
    ) {
        return new Activity(address, date, category, price, "Paris");
    }
}
