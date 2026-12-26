package com.test_logiciel.policies;

import java.time.Duration;

@FunctionalInterface
public interface ConnectionTimePolicy {

    Duration getMinimumConnectionTime(String city);

    /*
    Utilisiation:

    Map<String, Duration> connectionTimes = Map.of(
        "Rouen", Duration.ofMinutes(30),
        "Paris", Duration.ofMinutes(60)
    );

    ConnectionTimePolicy policy = city ->
        connectionTimes.getOrDefault(city, Duration.ofMinutes(30));
    
    Journey journey = new Journey(
        List.of(trip1, trip2, trip3),
        policy
    );
    */
}