package com.test_logiciel.models;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ActivityTest {

    private String address;
    private String city;
    private LocalDate date;
    private ActivityCategories category;
    private double price;

    @BeforeEach
    void setUp() {
        address = "10 rue Victor Hugo";
        city = "Bordeaux";
        date = LocalDate.of(2027, 3, 15);
        category = ActivityCategories.SPORT;
        price = 25.0;
    }

    @Test
    void constructor_withValidValues_shouldCreateActivity() {
        Activity activity = new Activity(address, date, category, price, city);

        assertEquals(address, activity.getAddress());
        assertEquals(city, activity.getCity());
        assertEquals(date, activity.getDate());
        assertEquals(category, activity.getActivityCategorie());
        assertEquals(price, activity.getPrice());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidAddress_shouldThrowException(String invalidAddress) {
        assertThrows(IllegalArgumentException.class, () ->
            new Activity(invalidAddress, date, category, price, city)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidCity_shouldThrowException(String invalidCity) {
        assertThrows(IllegalArgumentException.class, () ->
            new Activity(address, date, category, price, invalidCity)
        );
    }

    @Test
    void constructor_withNullDate_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Activity(address, null, category, price, city)
        );
    }

    @Test
    void constructor_withNullCategory_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Activity(address, date, null, price, city)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.01, 50.0})
    void constructor_withValidPrice_shouldCreateActivity(double validPrice) {
        Activity activity = new Activity(address, date, category, validPrice, city);

        assertEquals(validPrice, activity.getPrice());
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
            new Activity(address, date, category, invalidPrice, city)
        );
    }
}