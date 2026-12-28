package com.test_logiciel;

import com.test_logiciel.models.Activity;
import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Journey;
import com.test_logiciel.models.Transports;
import com.test_logiciel.models.TravelPackage;
import com.test_logiciel.policies.DefaultConnectionTimePolicy;
import com.test_logiciel.repositories.impl.JsonActivityRepository;
import com.test_logiciel.repositories.impl.JsonHotelRepository;
import com.test_logiciel.repositories.impl.JsonTripRepository;
import com.test_logiciel.search.HotelSort;
import com.test_logiciel.search.RankingPriority;
import com.test_logiciel.search.SearchCriteria;
import com.test_logiciel.search.SearchResult;
import com.test_logiciel.search.TransportSort;
import com.test_logiciel.search.TripRequest;
import com.test_logiciel.search.UserPreferences;
import com.test_logiciel.services.ActivitySelector;
import com.test_logiciel.services.DistanceService;
import com.test_logiciel.services.GeocodingService;
import com.test_logiciel.services.HotelFinder;
import com.test_logiciel.services.JourneyFinder;
import com.test_logiciel.services.TripPlanner;
import com.test_logiciel.services.impl.DefaultPackageRanker;
import com.test_logiciel.services.impl.GeocodeMapsService;
import com.test_logiciel.services.impl.HaversineService;

import java.io.PrintStream;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public final class App {
    private App() {}

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            try {
                SearchCriteria criteria = readCriteria(scanner, System.out);
                SearchResult result = createPlanner(criteria).search(criteria);
                printResult(result, System.out);
            } catch (DateTimeException | IllegalArgumentException | IllegalStateException exception) {
                System.err.println("Erreur : " + exception.getMessage());
            }
        }
    }

    static SearchCriteria readCriteria(Scanner scanner, PrintStream output) {
        String origin = prompt(scanner, output, "Ville de départ : ");
        String destination = prompt(scanner, output, "Destination : ");
        LocalDate startDate = LocalDate.parse(
            prompt(scanner, output, "Date de départ (AAAA-MM-JJ) : ")
        );
        int nights = Integer.parseInt(prompt(scanner, output, "Nombre de nuits : "));
        double budget = parseDouble(
            prompt(scanner, output, "Budget maximal du forfait (€) : ")
        );

        String transportInput = prompt(
            scanner, output, "Transport (TRAIN/AVION, vide pour sans préférence) : "
        );
        Transports transport = transportInput.isBlank()
            ? null
            : parseEnum(Transports.class, transportInput, "mode de transport");

        TransportSort transportSort = parseEnum(
            TransportSort.class,
            prompt(scanner, output, "Classement transport (PRICE/DURATION) : "),
            "classement transport"
        );
        String minNoteInput = prompt(
            scanner, output, "Note minimale de l'hôtel (1-5, vide pour aucune) : "
        );
        Double minNote = minNoteInput.isBlank() ? null : parseDouble(minNoteInput);
        HotelSort hotelSort = parseEnum(
            HotelSort.class,
            prompt(scanner, output, "Classement hôtel (PRICE/NOTE) : "),
            "classement hôtel"
        );

        String categoriesInput = prompt(
            scanner,
            output,
            "Catégories d'activités séparées par des virgules "
                + "(EXPOSITION,SPORT,MUSIQUE ; vide pour toutes) : "
        );
        Set<ActivityCategories> categories = parseCategories(categoriesInput);

        String maxDistanceInput = prompt(
            scanner,
            output,
            "Distance maximale hôtel-activité en km (vide pour aucune) : "
        );
        Double maxDistance = maxDistanceInput.isBlank()
            ? null
            : parseDouble(maxDistanceInput);

        String priorityInput = prompt(
            scanner,
            output,
            "Priorité globale (TRANSPORT/HOTEL, vide pour TRANSPORT) : "
        );
        RankingPriority priority = priorityInput.isBlank()
            ? RankingPriority.TRANSPORT
            : parseEnum(RankingPriority.class, priorityInput, "priorité globale");

        TripRequest request = new TripRequest(
            origin,
            destination,
            startDate,
            nights,
            budget
        );
        UserPreferences preferences = new UserPreferences(
            transport,
            transportSort,
            minNote,
            hotelSort,
            categories,
            maxDistance,
            priority
        );
        return new SearchCriteria(request, preferences);
    }

    private static TripPlanner createPlanner(SearchCriteria criteria) {
        var trips = new JsonTripRepository(java.nio.file.Path.of("data", "trips.json"));
        var hotels = new JsonHotelRepository(java.nio.file.Path.of("data", "hotels.json"));
        var activities = new JsonActivityRepository(
            java.nio.file.Path.of("data", "activities.json")
        );

        GeocodingService geocodingService;
        if (criteria.preferences().maxDistanceKm() == null) {
            geocodingService = address -> {
                throw new IllegalStateException(
                    "Le geocoding est désactivé sans distance maximale"
                );
            };
        } else {
            String apiKey = System.getenv("GEOCODE_MAPS_API_KEY");
            if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException(
                    "Définissez GEOCODE_MAPS_API_KEY pour filtrer par distance"
                );
            }
            geocodingService = new GeocodeMapsService(apiKey);
        }

        DistanceService distanceService = new HaversineService();
        var journeyFinder = new JourneyFinder(trips, new DefaultConnectionTimePolicy());
        var hotelFinder = new HotelFinder(hotels);
        var activitySelector = new ActivitySelector(
            activities,
            geocodingService,
            distanceService
        );
        return new TripPlanner(
            journeyFinder,
            hotelFinder,
            activitySelector,
            new DefaultPackageRanker()
        );
    }

    private static Set<ActivityCategories> parseCategories(String input) {
        if (input.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(input.split(","))
            .map(String::strip)
            .map(value -> parseEnum(
                ActivityCategories.class,
                value,
                "catégorie d'activité"
            ))
            .collect(Collectors.toUnmodifiableSet());
    }

    private static <E extends Enum<E>> E parseEnum(
        Class<E> enumType,
        String value,
        String description
    ) {
        try {
            return Enum.valueOf(enumType, value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                "Valeur invalide pour " + description + " : " + value,
                exception
            );
        }
    }

    private static double parseDouble(String value) {
        return Double.parseDouble(value.strip().replace(',', '.'));
    }

    private static String prompt(Scanner scanner, PrintStream output, String message) {
        output.print(message);
        output.flush();
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Saisie interrompue");
        }
        return scanner.nextLine().strip();
    }

    private static void printResult(SearchResult result, PrintStream output) {
        if (result.packages().isEmpty()) {
            output.println("Aucun forfait trouvé (" + result.emptyReason() + ").");
        } else {
            output.println("Forfaits trouvés : " + result.packages().size());
            for (int index = 0; index < result.packages().size(); index++) {
                output.printf("%nForfait %d%n", index + 1);
                printPackage(result.packages().get(index), output);
            }
        }

        for (String error : result.errors()) {
            output.println("Avertissement : " + error);
        }
    }

    private static void printPackage(TravelPackage travelPackage, PrintStream output) {
        printJourney("Aller", travelPackage.outboundJourney(), output);
        printJourney("Retour", travelPackage.returnJourney(), output);
        output.printf(
            Locale.FRANCE,
            "Hôtel : %s, %s (%.1f/5), %.2f €/nuit, %d nuits%n",
            travelPackage.hotel().address(),
            travelPackage.hotel().city(),
            travelPackage.hotel().note(),
            travelPackage.hotel().pricePerNight(),
            travelPackage.nights()
        );
        for (Activity activity : travelPackage.activities()) {
            output.printf(
                Locale.FRANCE,
                "Activité : %s, %s, %s, %.2f €%n",
                activity.date(),
                activity.activityCategorie(),
                activity.address(),
                activity.price()
            );
        }
        output.printf(
            Locale.FRANCE,
            "Prix total : %.2f €%n",
            travelPackage.totalPrice()
        );
    }

    private static void printJourney(String label, Journey journey, PrintStream output) {
        output.println(label + " :");
        journey.getTrips().forEach(trip -> output.printf(
            Locale.FRANCE,
            "  %s -> %s (%s), %s - %s, %.2f €%n",
            trip.startCity(),
            trip.endCity(),
            trip.transport(),
            trip.departureDateTime(),
            trip.arrivalDateTime(),
            trip.price()
        ));
    }
}
