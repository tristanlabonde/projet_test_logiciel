package com.test_logiciel.services;

import com.test_logiciel.models.Hotel;
import com.test_logiciel.repositories.HotelRepository;
import com.test_logiciel.search.SearchCriteria;

import java.util.List;
import java.util.Objects;

public class HotelFinder {

    private final HotelRepository hotelRepository;

    public HotelFinder(HotelRepository hotelRepository) {
        this.hotelRepository = Objects.requireNonNull(hotelRepository);
    }

    public List<Hotel> find(SearchCriteria criteria) {
        Objects.requireNonNull(criteria);

        String destination = criteria.request().destination();
        Double minNote = criteria.preferences().minNote();

        List<Hotel> hotels = hotelRepository.findByCity(destination);

        return hotels.stream()
            .filter(hotel -> minNote == null || hotel.note() >= minNote)
            .toList();
    }
}