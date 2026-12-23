package com.test_logiciel.repositories;

import com.test_logiciel.models.Hotel;
import java.util.List;

public interface HotelRepository {
    List<Hotel> findByCity(String city);
}
