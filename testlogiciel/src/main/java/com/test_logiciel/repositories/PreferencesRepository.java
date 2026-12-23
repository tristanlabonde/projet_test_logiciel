package com.test_logiciel.repositories;

import com.test_logiciel.models.UserPreferences;

public interface PreferencesRepository {
    UserPreferences findByUser(String userId);
}
