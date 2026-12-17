package com.test_logiciel.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class HotelTest {

    private String address;
    private String city;
    private double note;
    private double pricePerNight;

    @BeforeEach
    void setUp() {
        address = "10 rue Victor Hugo";
        city = "Bordeaux";
        note = 3.0;
        pricePerNight = 80.0;
    }

    @Test
    void constructor_withValidValues_shouldCreateHotel() {
        Hotel hotel = new Hotel(address, city, note, pricePerNight);

        assertEquals(address, hotel.getAddress());
        assertEquals(city, hotel.getCity());
        assertEquals(note, hotel.getNote());
        assertEquals(pricePerNight, hotel.getPricePerNight());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidAddress_shouldThrowException(String invalidAddress) {
        assertThrows(IllegalArgumentException.class, () ->
            new Hotel(invalidAddress, city, note, pricePerNight)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_withInvalidCity_shouldThrowException(String invalidCity) {
        assertThrows(IllegalArgumentException.class, () ->
            new Hotel(address, invalidCity, note, pricePerNight)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {1.0, 1.01, 3.0, 4.99, 5.0})
    void constructor_withValidNote_shouldCreateHotel(double validNote) {
        Hotel hotel = new Hotel(address, city, validNote, pricePerNight);

        assertEquals(validNote, hotel.getNote());
    }

    @ParameterizedTest
    @ValueSource(doubles = {
        0.99,
        5.01,
        Double.NaN,
        Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY
    })
    void constructor_withInvalidNote_shouldThrowException(double invalidNote) {
        assertThrows(IllegalArgumentException.class, () ->
            new Hotel(address, city, invalidNote, pricePerNight)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.01, 80.0})
    void constructor_withValidPrice_shouldCreateHotel(double validPrice) {
        Hotel hotel = new Hotel(address, city, note, validPrice);

        assertEquals(validPrice, hotel.getPricePerNight());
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
            new Hotel(address, city, note, invalidPrice)
        );
    }
}