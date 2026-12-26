package com.test_logiciel.services;

import com.test_logiciel.models.TravelPackage;
import com.test_logiciel.search.SearchCriteria;

import java.util.List;

public interface PackageRanker {

    List<TravelPackage> sort(
        List<TravelPackage> packages,
        SearchCriteria criteria
    );
}