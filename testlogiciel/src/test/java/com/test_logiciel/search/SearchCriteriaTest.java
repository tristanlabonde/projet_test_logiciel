package com.test_logiciel.search;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Transports;

import static org.junit.jupiter.api.Assertions.*;

class SearchCriteriaTest {

    private TripRequest request;
    private UserPreferences preferences;

    @BeforeEach
    void setUp() {
        request = new TripRequest(
            "Bordeaux",
            "Paris",
            LocalDate.of(2027, 3, 15),
            3,
            500.0
        );

        preferences = new UserPreferences(
            Transports.TRAIN,
            TransportSort.PRICE,
            3.0,
            HotelSort.NOTE,
            Set.of(ActivityCategories.SPORT),
            10.0,
            RankingPriority.TRANSPORT
        );
    }

    @Test
    void constructor_withValidValues_shouldCreateSearchCriteria() {
        SearchCriteria criteria = new SearchCriteria(request, preferences);

        assertEquals(request, criteria.request());
        assertEquals(preferences, criteria.preferences());
    }

    @Test
    void constructor_withNullRequest_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new SearchCriteria(null, preferences)
        );
    }

    @Test
    void constructor_withNullPreferences_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new SearchCriteria(request, null)
        );
    }
}