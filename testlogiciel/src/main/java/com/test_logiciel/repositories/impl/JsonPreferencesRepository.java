package com.test_logiciel.repositories.impl;

import com.test_logiciel.models.UserPreferences;
import com.test_logiciel.repositories.PreferencesRepository;

public class JsonPreferencesRepository implements PreferencesRepository {
    @Override
    public UserPreferences findByUser(String userId) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
