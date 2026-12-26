package com.test_logiciel.geocoding;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesTest {

    private double latitude;
    private double longitude;

    @BeforeEach
    void setUp() {
        latitude = 44.84;
        longitude = -0.58;
    }

    @Test
    void constructor_withValidValues_shouldCreateCoordinates() {
        Coordinates coordinates = new Coordinates(latitude, longitude);

        assertEquals(latitude, coordinates.latitude());
        assertEquals(longitude, coordinates.longitude());
    }

    @ParameterizedTest
    @ValueSource(doubles = {-90.0, -89.99, 0.0, 89.99, 90.0})
    void constructor_withValidLatitude_shouldCreateCoordinates(double validLatitude) {
        Coordinates coordinates = new Coordinates(validLatitude, longitude);

        assertEquals(validLatitude, coordinates.latitude());
    }

    @ParameterizedTest
    @ValueSource(doubles = {
        -90.01,
        90.01,
        Double.NaN,
        Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY
    })
    void constructor_withInvalidLatitude_shouldThrowException(double invalidLatitude) {
        assertThrows(IllegalArgumentException.class, () ->
            new Coordinates(invalidLatitude, longitude)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {-180.0, -179.99, 0.0, 179.99, 180.0})
    void constructor_withValidLongitude_shouldCreateCoordinates(double validLongitude) {
        Coordinates coordinates = new Coordinates(latitude, validLongitude);

        assertEquals(validLongitude, coordinates.longitude());
    }

    @ParameterizedTest
    @ValueSource(doubles = {
        -180.01,
        180.01,
        Double.NaN,
        Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY
    })
    void constructor_withInvalidLongitude_shouldThrowException(double invalidLongitude) {
        assertThrows(IllegalArgumentException.class, () ->
            new Coordinates(latitude, invalidLongitude)
        );
    }
}