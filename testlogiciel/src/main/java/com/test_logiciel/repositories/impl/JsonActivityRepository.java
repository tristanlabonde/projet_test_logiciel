package com.test_logiciel.repositories.impl;

import com.test_logiciel.models.Activity;
import com.test_logiciel.repositories.ActivityRepository;
import java.util.List;

public class JsonActivityRepository implements ActivityRepository {
    @Override
    public List<Activity> findByCity(String city) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
