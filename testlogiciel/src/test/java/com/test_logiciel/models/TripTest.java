package com.test_logiciel.models;

import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.search.TripRequest;

import static org.junit.jupiter.api.Assertions.*;

class TripTest {

    private String startCity;
    private String endCity;
    private Transports transport;
    private double price;
    private LocalDateTime departure;
    private LocalDateTime arrival;

    @BeforeEach
    void setUp() {
        startCity = "Bordeaux";
        endCity = "Paris";
        transport = Transports.TRAIN;
        price = 50.0;
        departure = LocalDateTime.of(2027, 3, 15, 8, 0);
        arrival = LocalDateTime.of(2027, 3, 15, 10, 0);
    }

    @Test
    void constructor_withValidValues_shouldCreateTrip() {
        Trip trip = new Trip(startCity, endCity, transport, price, departure, arrival);

        assertEquals(startCity, trip.startCity());
        assertEquals(endCity, trip.endCity());
        assertEquals(transport, trip.transport());
        assertEquals(price, trip.price());
        assertEquals(departure, trip.departureDateTime());
        assertEquals(arrival, trip.arrivalDateTime());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidStartCity_shouldThrowException(String invalidCity) {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(invalidCity, endCity, transport, price, departure, arrival)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidEndCity_shouldThrowException(String invalidCity) {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(startCity, invalidCity, transport, price, departure, arrival)
        );
    }

    @Test
    void constructor_withNullTransport_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(startCity, endCity, null, price, departure, arrival)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.01, 50.0})
    void constructor_withValidPrice_shouldCreateTrip(double validPrice) {
        Trip trip = new Trip(startCity, endCity, transport, validPrice, departure, arrival);

        assertEquals(validPrice, trip.price());
    }

    @ParameterizedTest
    @ValueSource(doubles = {
        -0.01,
        -50.0,
        Double.NaN,
        Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY
    })
    void constructor_withInvalidPrice_shouldThrowException(double invalidPrice) {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(startCity, endCity, transport, invalidPrice, departure, arrival)
        );
    }

    @Test
    void constructor_withNullDeparture_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(startCity, endCity, transport, price, null, arrival)
        );
    }

    @Test
    void constructor_withNullArrival_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(startCity, endCity, transport, price, departure, null)
        );
    }

    @Test
    void constructor_withArrivalBeforeDeparture_shouldThrowException() {
        LocalDateTime invalidArrival = departure.minusNanos(1);

        assertThrows(IllegalArgumentException.class, () ->
            new Trip(startCity, endCity, transport, price, departure, invalidArrival)
        );
    }

    @Test
    void constructor_withArrivalEqualToDeparture_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(startCity, endCity, transport, price, departure, departure)
        );
    }

    @Test
    void constructor_withArrivalJustAfterDeparture_shouldCreateTrip() {
        LocalDateTime validArrival = departure.plusNanos(1);

        Trip trip = new Trip(startCity, endCity, transport, price, departure, validArrival);

        assertEquals(validArrival, trip.arrivalDateTime());
    }

    @Test
    void getDuration_withTwoHourTrip_shouldReturnTwoHours() {
        Trip trip = new Trip(startCity, endCity, transport, price, departure, arrival);

        assertEquals(Duration.ofHours(2), trip.duration());
    }

    @Test
    void getDuration_withOvernightTrip_shouldReturnCorrectDuration() {
        LocalDateTime nightDeparture = LocalDateTime.of(2027, 3, 15, 23, 0);
        LocalDateTime nightArrival = LocalDateTime.of(2027, 3, 16, 2, 0);

        Trip trip = new Trip(
            startCity, endCity, transport, price, nightDeparture, nightArrival
        );

        assertEquals(Duration.ofHours(3), trip.duration());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bordeaux", "bordeaux", " Bordeaux "})
    void constructor_withSameOriginAndDestination_shouldThrowException(
        String invalidDestination
    ) {
        assertThrows(IllegalArgumentException.class, () ->
            new Trip(
                startCity, invalidDestination, transport, price, departure, arrival
            )
        );
    }
}