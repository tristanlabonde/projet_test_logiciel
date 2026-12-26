package com.test_logiciel.models;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.test_logiciel.policies.ConnectionTimePolicy;

import static org.junit.jupiter.api.Assertions.*;

class JourneyTest {

    private Trip trip1;
    private Trip trip2;
    private Trip trip3;

    private ConnectionTimePolicy policy;

    @BeforeEach
    void setUp() {
        policy = city -> "Paris".equals(city) ? Duration.ofMinutes(60) : Duration.ofMinutes(30);

        trip1 = new Trip(
            "Angers", "Rouen", Transports.TRAIN, 30.0,
            LocalDateTime.of(2027, 3, 15, 8, 0),
            LocalDateTime.of(2027, 3, 15, 10, 0)
        );

        trip2 = new Trip(
            "Rouen", "Paris", Transports.TRAIN, 40.0,
            LocalDateTime.of(2027, 3, 15, 10, 30),
            LocalDateTime.of(2027, 3, 15, 12, 0)
        );

        trip3 = new Trip(
            "Paris", "Bordeaux", Transports.TRAIN, 70.0,
            LocalDateTime.of(2027, 3, 15, 13, 0),
            LocalDateTime.of(2027, 3, 15, 16, 0)
        );
    }

    @Test
    void constructor_withSingleTrip_shouldCreateJourney() {
        Journey journey = new Journey(List.of(trip1), policy);

        assertEquals(List.of(trip1), journey.getTrips());
    }

    @Test
    void constructor_withMultipleValidTrips_shouldCreateJourney() {
        Journey journey = new Journey(
            List.of(trip1, trip2, trip3), policy
        );

        assertEquals(List.of(trip1, trip2, trip3), journey.getTrips());
    }

    @Test
    void constructor_withNullTrips_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Journey(null, policy)
        );
    }

    @Test
    void constructor_withEmptyTrips_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(), policy)
        );
    }

    @Test
    void constructor_withNullTrip_shouldThrowException() {
        List<Trip> trips = Arrays.asList(trip1, null);

        assertThrows(IllegalArgumentException.class, () ->
            new Journey(trips, policy)
        );
    }


    @Test
    void constructor_withInconsistentCities_shouldThrowException() {
        Trip invalidTrip = new Trip(
            "Lyon", "Paris", Transports.TRAIN, 40.0,
            trip2.departureDateTime(), trip2.arrivalDateTime()
        );

        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(trip1, invalidTrip), policy)
        );
    }

    @Test
    void constructor_withDifferentTransports_shouldThrowException() {
        Trip invalidTrip = new Trip(
            "Rouen", "Paris", Transports.AVION, 40.0,
            trip2.departureDateTime(), trip2.arrivalDateTime()
        );

        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(trip1, invalidTrip), policy)
        );
    }


    @ParameterizedTest
    @CsvSource({
        "Rouen, 30",
        "Rouen, 31",
        "Paris, 60",
        "Paris, 61"
    })
    void constructor_withValidConnection_shouldCreateJourney(
        String city, long connectionMinutes
    ) {
        Trip first = new Trip(
            "Angers", city, Transports.TRAIN, 30.0,
            LocalDateTime.of(2027, 3, 15, 8, 0),
            LocalDateTime.of(2027, 3, 15, 10, 0)
        );

        LocalDateTime departure =
            first.arrivalDateTime().plusMinutes(connectionMinutes);

        Trip second = new Trip(
            city, "Bordeaux", Transports.TRAIN, 40.0,
            departure, departure.plusHours(2)
        );

        Journey journey = new Journey(List.of(first, second), policy);

        assertEquals(2, journey.getTrips().size());
    }

    @ParameterizedTest
    @CsvSource({
        "Rouen, -1",
        "Rouen, 0",
        "Rouen, 29",
        "Paris, 45",
        "Paris, 59"
    })
    void constructor_withInsufficientConnection_shouldThrowException(
        String city, long connectionMinutes
    ) {
        Trip first = new Trip(
            "Angers", city, Transports.TRAIN, 30.0,
            LocalDateTime.of(2027, 3, 15, 8, 0),
            LocalDateTime.of(2027, 3, 15, 10, 0)
        );

        LocalDateTime departure =
            first.arrivalDateTime().plusMinutes(connectionMinutes);

        Trip second = new Trip(
            city, "Bordeaux", Transports.TRAIN, 40.0,
            departure, departure.plusHours(2)
        );

        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(first, second), policy)
        );
    }

    @Test
    void constructor_withInvalidSecondConnection_shouldThrowException() {
        Trip invalidTrip = new Trip(
            "Paris", "Bordeaux", Transports.TRAIN, 70.0,
            trip2.arrivalDateTime().plusMinutes(59),
            trip3.arrivalDateTime()
        );

        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(trip1, trip2, invalidTrip), policy)
        );
    }


    @Test
    void constructor_withNullPolicy_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(trip1), null)
        );
    }

    @Test
    void constructor_withNullMinimumTime_shouldThrowException() {
        ConnectionTimePolicy invalidPolicy = city -> null;

        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(trip1, trip2), invalidPolicy)
        );
    }

    @Test
    void constructor_withNegativeMinimumTime_shouldThrowException() {
        ConnectionTimePolicy invalidPolicy =
            city -> Duration.ofMinutes(-1);

        assertThrows(IllegalArgumentException.class, () ->
            new Journey(List.of(trip1, trip2), invalidPolicy)
        );
    }


    @Test
    void constructor_withMutableList_shouldMakeDefensiveCopy() {
        List<Trip> trips = new ArrayList<>(List.of(trip1, trip2));

        Journey journey = new Journey(trips, policy);

        trips.clear();

        assertEquals(List.of(trip1, trip2), journey.getTrips());
    }

    @Test
    void getTrips_shouldReturnUnmodifiableList() {
        Journey journey = new Journey(List.of(trip1), policy);

        assertThrows(UnsupportedOperationException.class, () ->
            journey.getTrips().add(trip2)
        );
    }


    @Test
    void price_withMultipleTrips_shouldReturnTotalPrice() {
        Journey journey = new Journey(
            List.of(trip1, trip2, trip3), policy
        );

        assertEquals(140.0, journey.price(), 0.001);
    }

    // Duration

    @Test
    void duration_withMultipleTrips_shouldIncludeConnections() {
        Journey journey = new Journey(
            List.of(trip1, trip2, trip3), policy
        );

        assertEquals(Duration.ofHours(8), journey.duration());
    }
}