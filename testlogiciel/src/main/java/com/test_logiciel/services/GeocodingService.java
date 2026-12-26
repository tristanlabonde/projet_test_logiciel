package com.test_logiciel.services;

import com.test_logiciel.geocoding.Coordinates;

public interface GeocodingService {
    Coordinates geocode(String postalAddress);
}
