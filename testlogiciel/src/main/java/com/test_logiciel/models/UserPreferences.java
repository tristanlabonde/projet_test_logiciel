package com.test_logiciel.models;

import java.util.Set;

public record UserPreferences(
    Transports transport,
    TransportSort transportSort,
    Double minNote,
    HotelSort hotelSort,
    Set<ActivityCategories> categories,
    Double maxDistanceKm
) {}
