package com.test_logiciel.search;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.models.*;

import static org.junit.jupiter.api.Assertions.*;

class SearchResultTest {

    private TravelPackage travelPackage;
    private List<TravelPackage> packages;
    private List<String> errors;

    @BeforeEach
    void setUp() {
        Trip outboundTrip = new Trip(
            "Bordeaux", "Paris", Transports.TRAIN, 50.0,
            LocalDateTime.of(2027, 3, 15, 8, 0),
            LocalDateTime.of(2027, 3, 15, 10, 0)
        );

        Trip returnTrip = new Trip(
            "Paris", "Bordeaux", Transports.TRAIN, 60.0,
            LocalDateTime.of(2027, 3, 16, 18, 0),
            LocalDateTime.of(2027, 3, 16, 20, 0)
        );

        Journey outboundJourney = new Journey(
            List.of(outboundTrip), city -> Duration.ofMinutes(30)
        );

        Journey returnJourney = new Journey(
            List.of(returnTrip), city -> Duration.ofMinutes(30)
        );

        Hotel hotel = new Hotel("10 rue Victor Hugo", "Paris", 4.0, 80.0);

        travelPackage = new TravelPackage(
            outboundJourney, returnJourney, hotel, 1, List.of()
        );

        packages = List.of(travelPackage);
        errors = List.of("Geocoding service unavailable");
    }

    // Valid results

    @Test
    void constructor_withPackagesWithoutErrors_shouldCreateSearchResult() {
        SearchResult result = new SearchResult(packages, null, List.of());

        assertEquals(packages, result.packages());
        assertNull(result.emptyReason());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void constructor_withPackagesAndErrors_shouldCreateSearchResult() {
        SearchResult result = new SearchResult(packages, null, errors);

        assertEquals(packages, result.packages());
        assertNull(result.emptyReason());
        assertEquals(errors, result.errors());
    }

    @Test
    void constructor_withEmptyPackagesAndReason_shouldCreateSearchResult() {
        SearchResult result = new SearchResult(
            List.of(), EmptyReason.OVER_BUDGET, List.of()
        );

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.OVER_BUDGET, result.emptyReason());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void constructor_withEmptyPackagesAndErrors_shouldCreateSearchResult() {
        SearchResult result = new SearchResult(
            List.of(), EmptyReason.DATA_UNAVAILABLE, errors
        );

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.DATA_UNAVAILABLE, result.emptyReason());
        assertEquals(errors, result.errors());
    }

    // Packages

    @Test
    void constructor_withNullPackages_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new SearchResult(null, null, List.of())
        );
    }

    @Test
    void constructor_withNullPackage_shouldThrowException() {
        List<TravelPackage> invalidPackages = Arrays.asList(travelPackage, null);

        assertThrows(IllegalArgumentException.class, () ->
            new SearchResult(invalidPackages, null, List.of())
        );
    }

    // Empty reason

    @Test
    void constructor_withPackagesAndEmptyReason_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new SearchResult(packages, EmptyReason.OVER_BUDGET, List.of())
        );
    }

    @Test
    void constructor_withEmptyPackagesAndNullReason_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new SearchResult(List.of(), null, List.of())
        );
    }

    // Errors

    @Test
    void constructor_withNullErrors_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new SearchResult(packages, null, null)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidError_shouldThrowException(String invalidError) {
        List<String> invalidErrors = Arrays.asList(
            "Geocoding service unavailable", invalidError
        );

        assertThrows(IllegalArgumentException.class, () ->
            new SearchResult(packages, null, invalidErrors)
        );
    }

    // Immutability

    @Test
    void constructor_withMutablePackages_shouldMakeDefensiveCopy() {
        List<TravelPackage> mutablePackages = new ArrayList<>(packages);

        SearchResult result = new SearchResult(
            mutablePackages, null, errors
        );

        mutablePackages.clear();

        assertEquals(packages, result.packages());
    }

    @Test
    void constructor_withMutableErrors_shouldMakeDefensiveCopy() {
        List<String> mutableErrors = new ArrayList<>(errors);

        SearchResult result = new SearchResult(
            packages, null, mutableErrors
        );

        mutableErrors.clear();

        assertEquals(errors, result.errors());
    }

    @Test
    void packages_shouldReturnUnmodifiableList() {
        SearchResult result = new SearchResult(packages, null, errors);

        assertThrows(UnsupportedOperationException.class, () ->
            result.packages().clear()
        );
    }

    @Test
    void errors_shouldReturnUnmodifiableList() {
        SearchResult result = new SearchResult(packages, null, errors);

        assertThrows(UnsupportedOperationException.class, () ->
            result.errors().clear()
        );
    }
}