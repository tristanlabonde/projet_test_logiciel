package com.test_logiciel.models;

import java.util.List;

public record ActivitySelection(
    List<Activity> activities,
    List<String> errors
) {}
