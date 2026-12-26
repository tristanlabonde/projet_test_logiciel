package com.test_logiciel.repositories.impl;

import com.test_logiciel.repositories.PreferencesRepository;
import com.test_logiciel.search.UserPreferences;

public class JsonPreferencesRepository implements PreferencesRepository {
    @Override
    public UserPreferences findByUser(String userId) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
