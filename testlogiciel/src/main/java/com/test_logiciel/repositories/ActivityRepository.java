package com.test_logiciel.repositories;

import com.test_logiciel.models.Activity;
import java.util.List;

public interface ActivityRepository {
    List<Activity> findByCity(String city);
}
