package com.test_logiciel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Hotel;
import com.test_logiciel.models.Transports;
import com.test_logiciel.repositories.impl.JsonActivityRepository;
import com.test_logiciel.search.ActivitySelection;
import com.test_logiciel.search.HotelSort;
import com.test_logiciel.search.RankingPriority;
import com.test_logiciel.search.SearchCriteria;
import com.test_logiciel.search.TransportSort;
import com.test_logiciel.search.TripRequest;
import com.test_logiciel.search.UserPreferences;
import com.test_logiciel.services.impl.GeocodeMapsService;
import com.test_logiciel.services.impl.HaversineService;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ActivitySelectorIT {

    @Test
    void selectsMaximumActivitiesForDistinctDatesFromSeveralOptions()
        throws URISyntaxException {
        ActivitySelector selector = new ActivitySelector(
            new JsonActivityRepository(resourcePath("alternative-activities.json")),
            new GeocodeMapsService("unused-without-distance-filter"),
            new HaversineService()
        );
        SearchCriteria criteria = new SearchCriteria(
            new TripRequest(
                "Bordeaux",
                "Paris",
                LocalDate.of(2027, 3, 15),
                3,
                380
            ),
            new UserPreferences(
                Transports.TRAIN,
                TransportSort.PRICE,
                null,
                HotelSort.PRICE,
                Set.<ActivityCategories>of(),
                null,
                RankingPriority.TRANSPORT
            )
        );

        ActivitySelection selection = selector.select(
            criteria,
            new Hotel("10 rue de Rivoli", "Paris", 4.5, 50.0),
            50.0
        );

        assertEquals(2, selection.activities().size());
        assertEquals(
            Set.of("Musée à petit prix", "Concert à petit prix"),
            selection.activities().stream()
                .map(activity -> activity.address())
                .collect(Collectors.toSet())
        );
        assertEquals(
            Set.of(LocalDate.of(2027, 3, 16), LocalDate.of(2027, 3, 17)),
            selection.activities().stream()
                .map(activity -> activity.date())
                .collect(Collectors.toSet())
        );
        assertEquals(45.0, selection.activities().stream()
            .mapToDouble(activity -> activity.price())
            .sum(), 0.001);
        assertEquals(0, selection.errors().size());
    }

    private static Path resourcePath(String name) throws URISyntaxException {
        URL resource = ActivitySelectorIT.class.getResource("/integration/" + name);
        if (resource == null) {
            throw new IllegalStateException("Missing integration fixture: " + name);
        }
        return Path.of(resource.toURI());
    }
}
