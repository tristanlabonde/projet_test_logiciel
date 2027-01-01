package com.test_logiciel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Transports;
import com.test_logiciel.policies.DefaultConnectionTimePolicy;
import com.test_logiciel.repositories.impl.JsonActivityRepository;
import com.test_logiciel.repositories.impl.JsonHotelRepository;
import com.test_logiciel.repositories.impl.JsonTripRepository;
import com.test_logiciel.search.EmptyReason;
import com.test_logiciel.search.HotelSort;
import com.test_logiciel.search.RankingPriority;
import com.test_logiciel.search.SearchCriteria;
import com.test_logiciel.search.TransportSort;
import com.test_logiciel.search.TripRequest;
import com.test_logiciel.search.UserPreferences;
import com.test_logiciel.services.impl.DefaultPackageRanker;
import com.test_logiciel.services.impl.GeocodeMapsService;
import com.test_logiciel.services.impl.HaversineService;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class TripPlannerIT {

    @Test
    void search_buildsPackageFromJsonData() throws URISyntaxException {
        var result = createPlanner().search(criteria(3, 400, null));

        assertNull(result.emptyReason());
        assertFalse(result.packages().isEmpty());
        assertEquals(1, result.packages().size());

        var travelPackage = result.packages().get(0);
        assertEquals("Bordeaux", travelPackage.outboundJourney().getTrips().get(0).startCity());
        assertEquals("Paris", travelPackage.outboundJourney().getTrips().get(0).endCity());
        assertEquals("Paris", travelPackage.returnJourney().getTrips().get(0).startCity());
        assertEquals("Bordeaux", travelPackage.returnJourney().getTrips().get(0).endCity());
        assertEquals("Paris", travelPackage.hotel().city());
        assertEquals(2, travelPackage.activities().size());
        assertEquals(380.0, travelPackage.totalPrice(), 0.001);
        assertEquals(3, travelPackage.nights());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void search_reportsNoReturnWhenFixtureHasNoJourneyOnReturnDate()
        throws URISyntaxException {
        var result = createPlanner().search(criteria(4, 400, null));

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.NO_RETURN, result.emptyReason());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void search_reportsOverBudgetWhenNoPackageFits()
        throws URISyntaxException {
        var result = createPlanner().search(criteria(3, 329, null));

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.OVER_BUDGET, result.emptyReason());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void search_reportsNoHotelWhenMinimumRatingExcludesFixtureHotel()
        throws URISyntaxException {
        var result = createPlanner().search(criteria(3, 400, 5.0));

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.NO_HOTEL, result.emptyReason());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void search_reportsNoOutboundWhenNoRouteStartsInRequestedCity()
        throws URISyntaxException {
        var result = createPlanner().search(
            criteria("Lyon", 3, 400, null, Transports.TRAIN, Set.of())
        );

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.NO_OUTBOUND, result.emptyReason());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void search_reportsUnavailableWhenTripJsonIsMalformed()
        throws URISyntaxException {
        var result = createPlanner("malformed-trips.json")
            .search(criteria(3, 400, null));

        assertTrue(result.packages().isEmpty());
        assertEquals(EmptyReason.DATA_UNAVAILABLE, result.emptyReason());
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("Unable to read trips"));
    }

    @Test
    void search_selectsOnlyActivitiesMatchingRequestedCategory()
        throws URISyntaxException {
        var result = createPlanner().search(
            criteria(
                "Bordeaux",
                3,
                400,
                null,
                Transports.TRAIN,
                Set.of(ActivityCategories.MUSIQUE)
            )
        );

        assertNull(result.emptyReason());
        assertEquals(1, result.packages().size());
        assertEquals(1, result.packages().get(0).activities().size());
        assertEquals(
            ActivityCategories.MUSIQUE,
            result.packages().get(0).activities().get(0).activityCategorie()
        );
        assertEquals(360.0, result.packages().get(0).totalPrice(), 0.001);
    }

    @Test
    void searchKeepsCheapestActivityWithinRemainingPackageBudget()
        throws URISyntaxException {
        var result = createPlanner().search(criteria(3, 360, null));

        assertNull(result.emptyReason());
        assertEquals(1, result.packages().size());
        assertEquals(1, result.packages().get(0).activities().size());
        assertEquals(
            "Musée de Paris",
            result.packages().get(0).activities().get(0).address()
        );
        assertEquals(350.0, result.packages().get(0).totalPrice(), 0.001);
    }

    @Test
    void searchRanksPackagesByHotelPriceWhenTransportIsEqual()
        throws URISyntaxException {
        var result = createPlanner("trips.json", "ranking-hotels.json")
            .search(criteria(3, 500, null));

        assertNull(result.emptyReason());
        assertEquals(2, result.packages().size());
        assertEquals(
            "20 rue de Rivoli",
            result.packages().get(0).hotel().address()
        );
        assertEquals(
            "10 rue Victor Hugo",
            result.packages().get(1).hotel().address()
        );
        assertTrue(
            result.packages().get(0).totalPrice()
                < result.packages().get(1).totalPrice()
        );
    }

    @Test
    void searchUsesBothTransportModesWhenNoPreferenceIsProvided()
        throws URISyntaxException {
        var result = createPlanner("both-transports-trips.json")
            .search(
                criteria(
                    "Bordeaux",
                    3,
                    400,
                    null,
                    null,
                    Set.of()
                )
            );

        assertNull(result.emptyReason());
        assertEquals(4, result.packages().size());
        assertEquals(
            Set.of(Transports.TRAIN, Transports.AVION),
            result.packages().stream()
                .map(travelPackage ->
                    travelPackage.outboundJourney().getTrips().get(0).transport()
                )
                .collect(Collectors.toSet())
        );
    }

    @Test
    void search_acceptsMinimumConnectionAndRejectsShorterConnection()
        throws URISyntaxException {
        var result = createPlanner("connecting-trips.json")
            .search(criteria(3, 400, null));

        assertNull(result.emptyReason());
        assertEquals(1, result.packages().size());

        var outboundTrips = result.packages().get(0).outboundJourney().getTrips();
        assertEquals(2, outboundTrips.size());
        assertEquals("Rouen", outboundTrips.get(0).endCity());
        assertEquals("Rouen", outboundTrips.get(1).startCity());
        assertEquals(
            30,
            Duration.between(
                outboundTrips.get(0).arrivalDateTime(),
                outboundTrips.get(1).departureDateTime()
            ).toMinutes()
        );
    }

    private static TripPlanner createPlanner() throws URISyntaxException {
        return createPlanner("trips.json");
    }

    private static TripPlanner createPlanner(String tripsFixture)
        throws URISyntaxException {
        return createPlanner(tripsFixture, "hotels.json");
    }

    private static TripPlanner createPlanner(
        String tripsFixture,
        String hotelsFixture
    ) throws URISyntaxException {
        var trips = new JsonTripRepository(resourcePath(tripsFixture));
        var hotels = new JsonHotelRepository(resourcePath(hotelsFixture));
        var activities = new JsonActivityRepository(resourcePath("activities.json"));
        var journeyFinder = new JourneyFinder(trips, new DefaultConnectionTimePolicy());
        var hotelFinder = new HotelFinder(hotels);
        var activitySelector = new ActivitySelector(
            activities,
            new GeocodeMapsService("unused-in-this-scenario"),
            new HaversineService()
        );
        return new TripPlanner(
            journeyFinder,
            hotelFinder,
            activitySelector,
            new DefaultPackageRanker()
        );
    }

    private static SearchCriteria criteria(
        int nights,
        double maxBudget,
        Double minHotelRating
    ) {
        return criteria(
            "Bordeaux",
            nights,
            maxBudget,
            minHotelRating,
            Transports.TRAIN,
            Set.of()
        );
    }

    private static SearchCriteria criteria(
        String origin,
        int nights,
        double maxBudget,
        Double minHotelRating,
        Transports transport,
        Set<ActivityCategories> categories
    ) {
        return new SearchCriteria(
            new TripRequest(
                origin,
                "Paris",
                LocalDate.of(2027, 3, 15),
                nights,
                maxBudget
            ),
            new UserPreferences(
                transport,
                TransportSort.PRICE,
                minHotelRating,
                HotelSort.PRICE,
                categories,
                null,
                RankingPriority.TRANSPORT
            )
        );
    }

    private static Path resourcePath(String name) throws URISyntaxException {
        var resource = TripPlannerIT.class.getResource("/integration/" + name);
        if (resource == null) {
            throw new IllegalStateException("Missing integration fixture: " + name);
        }
        return Path.of(resource.toURI());
    }
}
