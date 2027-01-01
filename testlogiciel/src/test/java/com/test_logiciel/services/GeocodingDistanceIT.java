package com.test_logiciel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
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
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GeocodingDistanceIT {

    @Test
    void filtersActivitiesUsingGeocodingAndCalculatedDistance()
        throws Exception {
        HttpServer geocodingServer = startGeocodingServer();
        try {
            URI endpoint = URI.create(
                "http://127.0.0.1:" + geocodingServer.getAddress().getPort() + "/search"
            );
            ActivitySelector selector = new ActivitySelector(
                new JsonActivityRepository(resourcePath("activities.json")),
                new GeocodeMapsService(
                    "integration-test-key",
                    HttpClient.newHttpClient(),
                    endpoint
                ),
                new HaversineService()
            );
            SearchCriteria criteria = new SearchCriteria(
                new TripRequest(
                    "Bordeaux",
                    "Paris",
                    LocalDate.of(2027, 3, 15),
                    3,
                    400
                ),
                new UserPreferences(
                    Transports.TRAIN,
                    TransportSort.PRICE,
                    null,
                    HotelSort.PRICE,
                    Set.of(),
                    5.0,
                    RankingPriority.TRANSPORT
                )
            );

            ActivitySelection selection = selector.select(
                criteria,
                new Hotel("10 rue de Rivoli", "Paris", 4.5, 50.0),
                100.0
            );

            assertEquals(1, selection.activities().size());
            assertEquals("Musée de Paris", selection.activities().get(0).address());
            assertTrue(selection.errors().isEmpty());
        } finally {
            geocodingServer.stop(0);
        }
    }

    private static HttpServer startGeocodingServer() throws IOException {
        HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0),
            0
        );
        server.createContext("/search", GeocodingDistanceIT::writeCoordinates);
        server.start();
        return server;
    }

    private static void writeCoordinates(HttpExchange exchange) throws IOException {
        String address = queryAddress(exchange.getRequestURI().getRawQuery());
        String response = switch (address) {
            case "10 rue de Rivoli" -> "[{\"lat\":\"48.8566\",\"lon\":\"2.3522\"}]";
            case "Musée de Paris" -> "[{\"lat\":\"48.8606\",\"lon\":\"2.3376\"}]";
            case "Salle de concert de Paris" -> "[{\"lat\":\"40.7128\",\"lon\":\"-74.0060\"}]";
            default -> "[]";
        };
        byte[] body = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    private static String queryAddress(String rawQuery) {
        for (String parameter : rawQuery.split("&")) {
            if (parameter.startsWith("q=")) {
                return URLDecoder.decode(
                    parameter.substring(2),
                    StandardCharsets.UTF_8
                );
            }
        }
        return "";
    }

    private static Path resourcePath(String name) throws Exception {
        URL resource = GeocodingDistanceIT.class.getResource("/integration/" + name);
        if (resource == null) {
            throw new IllegalStateException("Missing integration fixture: " + name);
        }
        return Path.of(resource.toURI());
    }
}
