package com.test_logiciel.search;

import java.util.List;

import com.test_logiciel.models.Activity;

public record ActivitySelection(
    List<Activity> activities,
    List<String> errors
) {
    public ActivitySelection {
        if (activities == null) {
            throw new IllegalArgumentException("Invalid activities");
        }

        for (Activity activity : activities) {
            if (activity == null) {
                throw new IllegalArgumentException("Invalid activity");
            }
        }

        if (errors == null) {
            throw new IllegalArgumentException("Invalid errors");
        }

        for (String error : errors) {
            if (error == null || error.isBlank()) {
                throw new IllegalArgumentException("Invalid error");
            }
        }

        activities = List.copyOf(activities);
        errors = List.copyOf(errors);
    }
}