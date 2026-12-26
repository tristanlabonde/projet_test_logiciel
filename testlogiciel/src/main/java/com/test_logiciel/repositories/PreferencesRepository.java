package com.test_logiciel.repositories;

import com.test_logiciel.search.UserPreferences;

public interface PreferencesRepository {
    UserPreferences findByUser(String userId);
}
