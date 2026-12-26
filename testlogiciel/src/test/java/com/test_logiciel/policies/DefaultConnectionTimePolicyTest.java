package com.test_logiciel.policies;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DefaultConnectionTimePolicyTest {

    private ConnectionTimePolicy policy;

    @BeforeEach
    void setUp() {
        policy = new DefaultConnectionTimePolicy();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Paris", "paris", "PARIS", " Paris "})
    void getMinimumConnectionTime_withParis_shouldReturnOneHour(String city) {
        Duration duration = policy.getMinimumConnectionTime(city);

        assertEquals(Duration.ofMinutes(60), duration);
    }

    @Test
    void getMinimumConnectionTime_withRouen_shouldReturnThirtyMinutes() {
        Duration duration = policy.getMinimumConnectionTime("Rouen");

        assertEquals(Duration.ofMinutes(30), duration);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bordeaux", "Angers"})
    void getMinimumConnectionTime_withUnknownCity_shouldReturnDefaultDuration(String city) {
        Duration duration = policy.getMinimumConnectionTime(city);

        assertEquals(Duration.ofMinutes(30), duration);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void getMinimumConnectionTime_withInvalidCity_shouldThrowException(String city) {
        assertThrows(IllegalArgumentException.class, () ->
            policy.getMinimumConnectionTime(city)
        );
    }
}