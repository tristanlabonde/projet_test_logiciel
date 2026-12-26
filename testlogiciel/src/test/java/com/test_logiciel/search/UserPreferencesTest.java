package com.test_logiciel.search;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Transports;

import static org.junit.jupiter.api.Assertions.*;

class UserPreferencesTest {

    private Transports transport;
    private TransportSort transportSort;
    private Double minNote;
    private HotelSort hotelSort;
    private Set<ActivityCategories> categories;
    private Double maxDistanceKm;
    private RankingPriority rankingPriority;

    @BeforeEach
    void setUp() {
        transport = Transports.TRAIN;
        transportSort = TransportSort.PRICE;
        minNote = 3.0;
        hotelSort = HotelSort.NOTE;
        categories = Set.of(
            ActivityCategories.SPORT,
            ActivityCategories.MUSIQUE
        );
        maxDistanceKm = 10.0;
        rankingPriority = RankingPriority.TRANSPORT;
    }

    @Test
    void constructor_withValidValues_shouldCreateUserPreferences() {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, minNote,
            hotelSort, categories, maxDistanceKm,
            rankingPriority
        );

        assertEquals(transport, preferences.transport());
        assertEquals(transportSort, preferences.transportSort());
        assertEquals(minNote, preferences.minNote());
        assertEquals(hotelSort, preferences.hotelSort());
        assertEquals(categories, preferences.categories());
        assertEquals(maxDistanceKm, preferences.maxDistanceKm());
        assertEquals(rankingPriority, preferences.rankingPriority());
    }

    // Transport

    @Test
    void constructor_withNullTransport_shouldCreateUserPreferences() {
        UserPreferences preferences = new UserPreferences(
            null, transportSort, minNote,
            hotelSort, categories, maxDistanceKm,
            rankingPriority
        );

        assertNull(preferences.transport());
    }

    @Test
    void constructor_withNullTransportSort_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new UserPreferences(
                transport, null, minNote,
                hotelSort, categories, maxDistanceKm,
                rankingPriority
            )
        );
    }

    // Minimum note

    @Test
    void constructor_withNullMinNote_shouldCreateUserPreferences() {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, null,
            hotelSort, categories, maxDistanceKm,
            rankingPriority
        );

        assertNull(preferences.minNote());
    }

    @ParameterizedTest
    @ValueSource(doubles = {1.0, 1.01, 3.0, 4.99, 5.0})
    void constructor_withValidMinNote_shouldCreateUserPreferences(
        Double validNote
    ) {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, validNote,
            hotelSort, categories, maxDistanceKm,
            rankingPriority
        );

        assertEquals(validNote, preferences.minNote());
    }

    @ParameterizedTest
    @ValueSource(doubles = {
        0.99,
        5.01,
        Double.NaN,
        Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY
    })
    void constructor_withInvalidMinNote_shouldThrowException(
        Double invalidNote
    ) {
        assertThrows(IllegalArgumentException.class, () ->
            new UserPreferences(
                transport, transportSort, invalidNote,
                hotelSort, categories, maxDistanceKm,
                rankingPriority
            )
        );
    }

    // Hotel sort

    @Test
    void constructor_withNullHotelSort_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new UserPreferences(
                transport, transportSort, minNote,
                null, categories, maxDistanceKm,
                rankingPriority
            )
        );
    }

    // Categories

    @Test
    void constructor_withEmptyCategories_shouldCreateUserPreferences() {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, minNote,
            hotelSort, Set.of(), maxDistanceKm,
            rankingPriority
        );

        assertTrue(preferences.categories().isEmpty());
    }

    @Test
    void constructor_withNullCategories_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new UserPreferences(
                transport, transportSort, minNote,
                hotelSort, null, maxDistanceKm,
                rankingPriority
            )
        );
    }

    @Test
    void constructor_withNullCategory_shouldThrowException() {
        Set<ActivityCategories> invalidCategories =
            new HashSet<>(categories);

        invalidCategories.add(null);

        assertThrows(IllegalArgumentException.class, () ->
            new UserPreferences(
                transport, transportSort, minNote,
                hotelSort, invalidCategories, maxDistanceKm,
                rankingPriority
            )
        );
    }

    // Immutability

    @Test
    void constructor_withMutableCategories_shouldMakeDefensiveCopy() {
        Set<ActivityCategories> mutableCategories =
            new HashSet<>(categories);

        UserPreferences preferences = new UserPreferences(
            transport, transportSort, minNote,
            hotelSort, mutableCategories, maxDistanceKm,
            rankingPriority
        );

        mutableCategories.clear();

        assertEquals(categories, preferences.categories());
    }

    @Test
    void categories_shouldReturnUnmodifiableSet() {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, minNote,
            hotelSort, categories, maxDistanceKm,
            rankingPriority
        );

        assertThrows(UnsupportedOperationException.class, () ->
            preferences.categories().add(ActivityCategories.EXPOSITION)
        );
    }

    // Maximum distance

    @Test
    void constructor_withNullMaxDistance_shouldCreateUserPreferences() {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, minNote,
            hotelSort, categories, null,
            rankingPriority
        );

        assertNull(preferences.maxDistanceKm());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.01, 20.0})
    void constructor_withValidMaxDistance_shouldCreateUserPreferences(
        Double validDistance
    ) {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, minNote,
            hotelSort, categories, validDistance,
            rankingPriority
        );

        assertEquals(validDistance, preferences.maxDistanceKm());
    }

    @ParameterizedTest
    @ValueSource(doubles = {
        -0.01,
        -20.0,
        Double.NaN,
        Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY
    })
    void constructor_withInvalidMaxDistance_shouldThrowException(
        Double invalidDistance
    ) {
        assertThrows(IllegalArgumentException.class, () ->
            new UserPreferences(
                transport, transportSort, minNote,
                hotelSort, categories, invalidDistance,
                rankingPriority
            )
        );
    }

    // Ranking priority

    @ParameterizedTest
    @EnumSource(RankingPriority.class)
    void constructor_withValidRankingPriority_shouldCreateUserPreferences(
        RankingPriority validPriority
    ) {
        UserPreferences preferences = new UserPreferences(
            transport, transportSort, minNote,
            hotelSort, categories, maxDistanceKm,
            validPriority
        );

        assertEquals(validPriority, preferences.rankingPriority());
    }

    @Test
    void constructor_withNullRankingPriority_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new UserPreferences(
                transport, transportSort, minNote,
                hotelSort, categories, maxDistanceKm,
                null
            )
        );
    }
}