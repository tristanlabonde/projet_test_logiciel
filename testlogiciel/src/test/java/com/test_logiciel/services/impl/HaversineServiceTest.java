package com.test_logiciel.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.test_logiciel.geocoding.Coordinates;
import com.test_logiciel.services.DistanceService;

import static org.junit.jupiter.api.Assertions.*;

class HaversineServiceTest {

    private static final double TOLERANCE = 0.001;

    private DistanceService distanceService;

    @BeforeEach
    void setUp() {
        distanceService = new HaversineService();
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0",
        "48.8566, 2.3522",
        "-45, -120",
        "90, 180"
    })
    void calculateDistance_withIdenticalCoordinates_shouldReturnZero(
        double latitude,
        double longitude
    ) {
        Coordinates first = new Coordinates(latitude, longitude);
        Coordinates second = new Coordinates(latitude, longitude);

        assertEquals(
            0.0,
            distanceService.calculateDistance(first, second),
            TOLERANCE
        );
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0, 1, 111.194927",
        "0, 0, 1, 0, 111.194927",
        "0, 0, 0, 90, 10007.543398",
        "45, 0, -45, 90, 13343.391197",
        "60, 0, 60, 180, 6671.695599"
    })
    void calculateDistance_withKnownCoordinates_shouldReturnExpectedDistance(
        double lat1,
        double lon1,
        double lat2,
        double lon2,
        double expectedDistance
    ) {
        Coordinates first = new Coordinates(lat1, lon1);
        Coordinates second = new Coordinates(lat2, lon2);

        assertEquals(
            expectedDistance,
            distanceService.calculateDistance(first, second),
            TOLERANCE
        );
    }

    @Test
    void calculateDistance_acrossAntimeridian_shouldReturnCorrectDistance() {
        Coordinates first = new Coordinates(0, 179);
        Coordinates second = new Coordinates(0, -179);

        assertEquals(
            222.389853,
            distanceService.calculateDistance(first, second),
            TOLERANCE
        );
    }

    @ParameterizedTest
    @CsvSource({
        "0, 180, 0, -180",
        "90, 0, 90, 180",
        "-90, 0, -90, 180"
    })
    void calculateDistance_withEquivalentCoordinates_shouldReturnZero(
        double lat1,
        double lon1,
        double lat2,
        double lon2
    ) {
        Coordinates first = new Coordinates(lat1, lon1);
        Coordinates second = new Coordinates(lat2, lon2);

        assertEquals(
            0.0,
            distanceService.calculateDistance(first, second),
            TOLERANCE
        );
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0, 180",
        "90, 0, -90, 0",
        "45, 0, -45, 180",
        "2.5, 0, -2.5, 180"
    })
    void calculateDistance_withAntipodalPoints_shouldReturnMaximumDistance(
        double lat1,
        double lon1,
        double lat2,
        double lon2
    ) {
        Coordinates first = new Coordinates(lat1, lon1);
        Coordinates second = new Coordinates(lat2, lon2);

        assertEquals(
            20015.086796,
            distanceService.calculateDistance(first, second),
            TOLERANCE
        );
    }

    @Test
    void calculateDistance_withReversedCoordinates_shouldReturnSameDistance() {
        Coordinates first = new Coordinates(48.8566, 2.3522);
        Coordinates second = new Coordinates(-33.8688, 151.2093);

        double forward = distanceService.calculateDistance(first, second);
        double backward = distanceService.calculateDistance(second, first);

        assertTrue(forward > 0);
        assertEquals(forward, backward, TOLERANCE);
    }

    @Test
    void calculateDistance_withNullFirstCoordinate_shouldThrowException() {
        Coordinates second = new Coordinates(0, 0);

        assertThrows(NullPointerException.class, () ->
            distanceService.calculateDistance(null, second)
        );
    }

    @Test
    void calculateDistance_withNullSecondCoordinate_shouldThrowException() {
        Coordinates first = new Coordinates(0, 0);

        assertThrows(NullPointerException.class, () ->
            distanceService.calculateDistance(first, null)
        );
    }
}