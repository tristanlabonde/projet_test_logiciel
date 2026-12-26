package com.test_logiciel.search;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.models.Activity;
import com.test_logiciel.models.ActivityCategories;

import static org.junit.jupiter.api.Assertions.*;

class ActivitySelectionTest {

    private Activity activity1;
    private Activity activity2;
    private List<Activity> activities;
    private List<String> errors;

    @BeforeEach
    void setUp() {
        activity1 = new Activity(
            "10 rue de Rivoli",
            LocalDate.of(2027, 3, 15),
            ActivityCategories.EXPOSITION,
            20.0,
            "Paris"
        );

        activity2 = new Activity(
            "20 rue de Rivoli",
            LocalDate.of(2027, 3, 16),
            ActivityCategories.SPORT,
            30.0,
            "Paris"
        );

        activities = List.of(activity1, activity2);
        errors = List.of("Geocoding service unavailable");
    }

    // Valid selections

    @Test
    void constructor_withActivitiesWithoutErrors_shouldCreateActivitySelection() {
        ActivitySelection selection = new ActivitySelection(
            activities, List.of()
        );

        assertEquals(activities, selection.activities());
        assertTrue(selection.errors().isEmpty());
    }

    @Test
    void constructor_withActivitiesAndErrors_shouldCreateActivitySelection() {
        ActivitySelection selection = new ActivitySelection(
            activities, errors
        );

        assertEquals(activities, selection.activities());
        assertEquals(errors, selection.errors());
    }

    @Test
    void constructor_withEmptyActivitiesWithoutErrors_shouldCreateActivitySelection() {
        ActivitySelection selection = new ActivitySelection(
            List.of(), List.of()
        );

        assertTrue(selection.activities().isEmpty());
        assertTrue(selection.errors().isEmpty());
    }

    @Test
    void constructor_withEmptyActivitiesAndErrors_shouldCreateActivitySelection() {
        ActivitySelection selection = new ActivitySelection(
            List.of(), errors
        );

        assertTrue(selection.activities().isEmpty());
        assertEquals(errors, selection.errors());
    }

    // Activities

    @Test
    void constructor_withNullActivities_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new ActivitySelection(null, errors)
        );
    }

    @Test
    void constructor_withNullActivity_shouldThrowException() {
        List<Activity> invalidActivities = Arrays.asList(activity1, null);

        assertThrows(IllegalArgumentException.class, () ->
            new ActivitySelection(invalidActivities, errors)
        );
    }

    // Errors

    @Test
    void constructor_withNullErrors_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new ActivitySelection(activities, null)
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
            new ActivitySelection(activities, invalidErrors)
        );
    }

    // Immutability

    @Test
    void constructor_withMutableActivities_shouldMakeDefensiveCopy() {
        List<Activity> mutableActivities = new ArrayList<>(activities);

        ActivitySelection selection = new ActivitySelection(
            mutableActivities, errors
        );

        mutableActivities.clear();

        assertEquals(activities, selection.activities());
    }

    @Test
    void constructor_withMutableErrors_shouldMakeDefensiveCopy() {
        List<String> mutableErrors = new ArrayList<>(errors);

        ActivitySelection selection = new ActivitySelection(
            activities, mutableErrors
        );

        mutableErrors.clear();

        assertEquals(errors, selection.errors());
    }

    @Test
    void activities_shouldReturnUnmodifiableList() {
        ActivitySelection selection = new ActivitySelection(
            activities, errors
        );

        assertThrows(UnsupportedOperationException.class, () ->
            selection.activities().clear()
        );
    }

    @Test
    void errors_shouldReturnUnmodifiableList() {
        ActivitySelection selection = new ActivitySelection(
            activities, errors
        );

        assertThrows(UnsupportedOperationException.class, () ->
            selection.errors().clear()
        );
    }
}