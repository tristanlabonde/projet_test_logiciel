package com.test_logiciel.search;

import java.util.List;

import com.test_logiciel.models.TravelPackage;

/**
 * Search outcome. An empty reason is used only when no packages are returned;
 * errors may also be reported alongside packages that could be verified.
 */
public record SearchResult(
    List<TravelPackage> packages,
    EmptyReason emptyReason,
    List<String> errors
) {
    public SearchResult {
        if (packages == null) {
            throw new IllegalArgumentException("Invalid packages");
        }

        for (TravelPackage travelPackage : packages) {
            if (travelPackage == null) {
                throw new IllegalArgumentException("Invalid package");
            }
        }

        if (packages.isEmpty() && emptyReason == null) {
            throw new IllegalArgumentException("Missing empty reason");
        }

        if (!packages.isEmpty() && emptyReason != null) {
            throw new IllegalArgumentException("Unexpected empty reason");
        }

        if (errors == null) {
            throw new IllegalArgumentException("Invalid errors");
        }

        for (String error : errors) {
            if (error == null || error.isBlank()) {
                throw new IllegalArgumentException("Invalid error");
            }
        }

        packages = List.copyOf(packages);
        errors = List.copyOf(errors);
    }
}