package com.test_logiciel.policies;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;

public final class DefaultConnectionTimePolicy implements ConnectionTimePolicy {

    private static final Duration DEFAULT_CONNECTION_TIME =
        Duration.ofMinutes(30);

    private static final Map<String, Duration> CONNECTION_TIMES = Map.of(
        "rouen", Duration.ofMinutes(30),
        "paris", Duration.ofMinutes(60)
    );

    @Override
    public Duration getMinimumConnectionTime(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        String normalizedCity = city.strip().toLowerCase(Locale.ROOT);

        return CONNECTION_TIMES.getOrDefault(
            normalizedCity, DEFAULT_CONNECTION_TIME
        );
    }
}