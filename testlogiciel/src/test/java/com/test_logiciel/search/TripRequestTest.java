package com.test_logiciel.search;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class TripRequestTest {

    private String origin;
    private String destination;
    private LocalDate startDate;
    private int nights;
    private double maxBudget;

    @BeforeEach
    void setUp() {
        origin = "Bordeaux";
        destination = "Paris";
        startDate = LocalDate.of(2027, 3, 15);
        nights = 3;
        maxBudget = 500.0;
    }

    @Test
    void constructor_withValidValues_shouldCreateTripRequest() {
        TripRequest request = new TripRequest(
            origin, destination, startDate, nights, maxBudget
        );

        assertEquals(origin, request.origin());
        assertEquals(destination, request.destination());
        assertEquals(startDate, request.startDate());
        assertEquals(nights, request.nights());
        assertEquals(maxBudget, request.maxBudget());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidOrigin_shouldThrowException(String invalidOrigin) {
        assertThrows(IllegalArgumentException.class, () ->
            new TripRequest(
                invalidOrigin, destination, startDate, nights, maxBudget
            )
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidDestination_shouldThrowException(String invalidDestination) {
        assertThrows(IllegalArgumentException.class, () ->
            new TripRequest(
                origin, invalidDestination, startDate, nights, maxBudget
            )
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bordeaux", "bordeaux", " Bordeaux "})
    void constructor_withSameOriginAndDestination_shouldThrowException(String invalidDestination) {
        assertThrows(IllegalArgumentException.class, () ->
            new TripRequest(
                origin, invalidDestination, startDate, nights, maxBudget
            )
        );
    }

    @Test
    void constructor_withNullStartDate_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new TripRequest(origin, destination, null, nights, maxBudget)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 3})
    void constructor_withValidNights_shouldCreateTripRequest(int validNights) {
        TripRequest request = new TripRequest(
            origin, destination, startDate, validNights, maxBudget
        );

        assertEquals(validNights, request.nights());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    void constructor_withInvalidNights_shouldThrowException(int invalidNights) {
        assertThrows(IllegalArgumentException.class, () ->
            new TripRequest(
                origin, destination, startDate, invalidNights, maxBudget
            )
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.01, 500.0})
    void constructor_withValidBudget_shouldCreateTripRequest(double validBudget) {
        TripRequest request = new TripRequest(
            origin, destination, startDate, nights, validBudget
        );

        assertEquals(validBudget, request.maxBudget());
    }

    @ParameterizedTest
    @ValueSource(doubles = {
        -0.01,
        -50.0,
        Double.NaN,
        Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY
    })
    void constructor_withInvalidBudget_shouldThrowException(double invalidBudget) {
        assertThrows(IllegalArgumentException.class, () ->
            new TripRequest(
                origin, destination, startDate, nights, invalidBudget
            )
        );
    }
}