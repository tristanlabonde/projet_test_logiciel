package com.test_logiciel.services.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.test_logiciel.geocoding.Coordinates;
import com.test_logiciel.services.GeocodingService;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

public class GeocodeMapsService implements GeocodingService {

    private static final URI DEFAULT_SEARCH_ENDPOINT =
        URI.create("https://geocode.maps.co/search");

    private final String apiKey;
    private final HttpClient httpClient;
    private final URI searchEndpoint;
    private final ObjectMapper objectMapper;

    private long lastRequestTime = 0;


    
    public GeocodeMapsService(String apiKey) {
        this(apiKey, HttpClient.newHttpClient(), DEFAULT_SEARCH_ENDPOINT);
    }

    public GeocodeMapsService(String apiKey, HttpClient httpClient) {
        this(apiKey, httpClient, DEFAULT_SEARCH_ENDPOINT);
    }

    public GeocodeMapsService(
        String apiKey,
        HttpClient httpClient,
        URI searchEndpoint
    ) {
        this.apiKey = apiKey;
        this.httpClient = httpClient;
        this.searchEndpoint = Objects.requireNonNull(searchEndpoint);
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public synchronized Coordinates geocode(String postalAddress) {

        try {
            long elapsed = System.currentTimeMillis() - lastRequestTime;
            long remaining = 1000 - elapsed;

            if (remaining > 0) {
                Thread.sleep(remaining);
            }

            lastRequestTime = System.currentTimeMillis();

            String separator = searchEndpoint.getRawQuery() == null ? "?" : "&";
            String url = searchEndpoint + separator + "q="
                    + URLEncoder.encode(postalAddress, StandardCharsets.UTF_8)
                    + "&api_key="
                    + URLEncoder.encode(apiKey.trim(), StandardCharsets.UTF_8);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new IllegalStateException("Geocoding API error: HTTP "+ response.statusCode());
            }

            JsonNode results = objectMapper.readTree(response.body());

            if (!results.isArray() || results.isEmpty()) {
                throw new IllegalStateException("No coordinates found for: " + postalAddress);
            }

            JsonNode firstResult = results.get(0);
            if (!firstResult.isObject()) {
                throw new IllegalStateException("Invalid coordinates in geocoding API response");
            }

            double latitude = readCoordinate(firstResult.path("lat"));
            double longitude = readCoordinate(firstResult.path("lon"));

            return new Coordinates(latitude, longitude);

        } catch (IOException e) {
            throw new IllegalStateException("Unable to contact geocoding API", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException("Geocoding request interrupted", e);
        }
    }

    private double readCoordinate(JsonNode value) {
        if (value == null || (!value.isNumber() && !value.isTextual())) {
            throw new IllegalStateException("Invalid coordinates in geocoding API response");
        }

        double coordinate = value.asDouble(Double.NaN);
        
        if (!Double.isFinite(coordinate)) {
            throw new IllegalStateException("Invalid coordinates in geocoding API response");
        }

        return coordinate;
    }
}