package com.test_logiciel.repositories.impl;

import com.test_logiciel.models.Hotel;
import com.test_logiciel.repositories.HotelRepository;
import java.util.List;

public class JsonHotelRepository implements HotelRepository {
    @Override
    public List<Hotel> findByCity(String city) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
