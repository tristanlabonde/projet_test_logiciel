package com.test_logiciel.models;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.policies.ConnectionTimePolicy;

import static org.junit.jupiter.api.Assertions.*;

class TravelPackageTest {

    private Journey outboundJourney;
    private Journey returnJourney;
    private Hotel hotel;
    private int nights;
    private Activity activity1;
    private Activity activity2;
    private List<Activity> activities;

    @BeforeEach
    void setUp() {
        ConnectionTimePolicy policy = city -> Duration.ofMinutes(30);

        Trip outboundTrip = new Trip(
            "Bordeaux", "Paris", Transports.TRAIN, 50.0,
            LocalDateTime.of(2027, 3, 15, 8, 0),
            LocalDateTime.of(2027, 3, 15, 10, 0)
        );

        Trip returnTrip = new Trip(
            "Paris", "Bordeaux", Transports.AVION, 60.0,
            LocalDateTime.of(2027, 3, 18, 18, 0),
            LocalDateTime.of(2027, 3, 18, 19, 0)
        );

        outboundJourney = new Journey(List.of(outboundTrip), policy);
        returnJourney = new Journey(List.of(returnTrip), policy);

        hotel = new Hotel("10 rue Victor Hugo", "Paris", 4.0, 80.0);

        nights = 3;

        activity1 = new Activity(
            "10 rue de Rivoli",
            LocalDate.of(2027, 3, 16),
            ActivityCategories.EXPOSITION,
            20.0,
            "Paris"
        );

        activity2 = new Activity(
            "20 rue de Rivoli",
            LocalDate.of(2027, 3, 17),
            ActivityCategories.MUSIQUE,
            30.0,
            "Paris"
        );

        activities = List.of(activity1, activity2);
    }

    @Test
    void constructor_withValidValues_shouldCreateTravelPackage() {
        TravelPackage travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, nights, activities
        );

        assertEquals(outboundJourney, travelPackage.outboundJourney());
        assertEquals(returnJourney, travelPackage.returnJourney());
        assertEquals(hotel, travelPackage.hotel());
        assertEquals(nights, travelPackage.nights());
        assertEquals(activities, travelPackage.activities());
    }

    @Test
    void constructor_withNullOutboundJourney_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new TravelPackage(null, returnJourney, hotel, nights, activities)
        );
    }

    @Test
    void constructor_withNullReturnJourney_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new TravelPackage(outboundJourney, null, hotel, nights, activities)
        );
    }

    @Test
    void constructor_withNullHotel_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new TravelPackage(
                outboundJourney, returnJourney, null, nights, activities
            )
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 3})
    void constructor_withValidNights_shouldCreateTravelPackage(int validNights) {
        TravelPackage travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, validNights, List.of()
        );

        assertEquals(validNights, travelPackage.nights());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    void constructor_withInvalidNights_shouldThrowException(int invalidNights) {
        assertThrows(IllegalArgumentException.class, () ->
            new TravelPackage(
                outboundJourney, returnJourney, hotel, invalidNights, activities
            )
        );
    }

    @Test
    void constructor_withNullActivities_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new TravelPackage(
                outboundJourney, returnJourney, hotel, nights, null
            )
        );
    }

    @Test
    void constructor_withEmptyActivities_shouldCreateTravelPackage() {
        TravelPackage travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, nights, List.of()
        );

        assertTrue(travelPackage.activities().isEmpty());
    }

    @Test
    void constructor_withNullActivity_shouldThrowException() {
        List<Activity> invalidActivities = Arrays.asList(activity1, null);

        assertThrows(IllegalArgumentException.class, () ->
            new TravelPackage(
                outboundJourney, returnJourney, hotel, nights, invalidActivities
            )
        );
    }

    @Test
    void constructor_withActivitiesOnSameDate_shouldThrowException() {
        Activity conflictingActivity = new Activity(
            "30 rue de Rivoli",
            activity1.date(),
            ActivityCategories.SPORT,
            15.0,
            "Paris"
        );

        List<Activity> invalidActivities =
            List.of(activity1, conflictingActivity);

        assertThrows(IllegalArgumentException.class, () ->
            new TravelPackage(
                outboundJourney, returnJourney, hotel, nights, invalidActivities
            )
        );
    }

    @Test
    void constructor_withMutableActivities_shouldMakeDefensiveCopy() {
        List<Activity> mutableActivities = new ArrayList<>(activities);

        TravelPackage travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, nights, mutableActivities
        );

        mutableActivities.clear();

        assertEquals(activities, travelPackage.activities());
    }

    @Test
    void activities_shouldReturnUnmodifiableList() {
        TravelPackage travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, nights, activities
        );

        assertThrows(UnsupportedOperationException.class, () ->
            travelPackage.activities().clear()
        );
    }

    @Test
    void totalPrice_withActivities_shouldReturnCorrectPrice() {
        TravelPackage travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, nights, activities
        );

        assertEquals(400.0, travelPackage.totalPrice(), 0.001);
    }

    @Test
    void totalPrice_withoutActivities_shouldReturnCorrectPrice() {
        TravelPackage travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, nights, List.of()
        );

        assertEquals(350.0, travelPackage.totalPrice(), 0.001);
    }
}