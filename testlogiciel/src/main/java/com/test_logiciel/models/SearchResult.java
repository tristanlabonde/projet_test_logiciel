package com.test_logiciel.models;

import java.util.List;

/**
 * Search outcome. An empty reason is used only when no packages are returned;
 * errors may also be reported alongside packages that could be verified.
 */
public record SearchResult(
    List<TravelPackage> packages,
    EmptyReason emptyReason,
    List<String> errors
) {}
