package com.test_logiciel.services;

import com.test_logiciel.models.Hotel;
import com.test_logiciel.models.SearchCriteria;
import com.test_logiciel.repositories.HotelRepository;
import java.util.List;
import java.util.Objects;

public class HotelFinder {
    private final HotelRepository hotelRepository;

    public HotelFinder(HotelRepository hotelRepository) {
        this.hotelRepository = Objects.requireNonNull(hotelRepository);
    }

    public List<Hotel> find(SearchCriteria criteria) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
