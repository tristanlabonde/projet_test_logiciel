package com.test_logiciel.services.impl;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

import com.test_logiciel.geocoding.Coordinates;
import com.test_logiciel.services.GeocodingService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GeocodeMapsServiceTest {

    private HttpClient httpClient;
    private HttpResponse<String> response;
    private GeocodingService service;

    private String apiKey;
    private String address;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        httpClient = mock(HttpClient.class);
        response = mock(HttpResponse.class);

        apiKey = "test-key";
        address = "10 rue Victor Hugo, Paris";

        service = new GeocodeMapsService(apiKey, httpClient);
    }

    private void mockResponse(int statusCode, String body)
            throws IOException, InterruptedException {

        when(response.statusCode()).thenReturn(statusCode);
        when(response.body()).thenReturn(body);

        when(httpClient.send(
            any(HttpRequest.class),
            ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()
        )).thenReturn(response);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[{\"lat\":48.8566,\"lon\":2.3522}]",
        "[{\"lat\":\"48.8566\",\"lon\":\"2.3522\"}]"
    })
    void geocode_withValidCoordinates_shouldReturnCoordinates(
        String body
    ) throws Exception {

        mockResponse(200, body);

        Coordinates result = service.geocode(address);

        assertEquals(new Coordinates(48.8566, 2.3522), result);
    }

    @Test
    void geocode_withMultipleResults_shouldReturnFirstResult()
            throws Exception {

        mockResponse(200, """
            [
                {"lat": 48.8566, "lon": 2.3522},
                {"lat": 44.8378, "lon": -0.5792}
            ]
            """);

        Coordinates result = service.geocode(address);

        assertEquals(new Coordinates(48.8566, 2.3522), result);
    }

    @Test
    void geocode_shouldBuildCorrectHttpRequest() throws Exception {

        mockResponse(200, """
            [{"lat": 48.8566, "lon": 2.3522}]
            """);

        service.geocode("10 rue de l'Église, Paris & France");

        ArgumentCaptor<HttpRequest> captor =
            ArgumentCaptor.forClass(HttpRequest.class);

        verify(httpClient).send(
            captor.capture(),
            ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()
        );

        HttpRequest request = captor.getValue();

        assertEquals("GET", request.method());
        assertEquals("https", request.uri().getScheme());
        assertEquals("geocode.maps.co", request.uri().getHost());
        assertEquals("/search", request.uri().getPath());

        assertEquals(
            "q=10+rue+de+l%27%C3%89glise%2C+Paris+%26+France"
                + "&api_key=test-key",
            request.uri().getRawQuery()
        );

        assertEquals(
            "Bearer " + apiKey,
            request.headers().firstValue("Authorization").orElseThrow()
        );

        assertEquals(
            "application/json",
            request.headers().firstValue("Accept").orElseThrow()
        );

        assertEquals(
            Duration.ofSeconds(10),
            request.timeout().orElseThrow()
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 401, 429, 500, 503})
    void geocode_withInvalidHttpStatus_shouldThrowException(
        int statusCode
    ) throws Exception {

        mockResponse(statusCode, "");

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> service.geocode(address)
        );

        assertEquals(
            "Geocoding API error: HTTP " + statusCode,
            exception.getMessage()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[]",
        "{}",
        "null",
        "\"text\""
    })
    void geocode_withInvalidResults_shouldThrowException(
        String body
    ) throws Exception {

        mockResponse(200, body);

        assertThrows(IllegalStateException.class, () ->
            service.geocode(address)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[null]",
        "[42]",
        "[\"text\"]",
        "[[]]"
    })
    void geocode_withInvalidFirstResult_shouldThrowException(
        String body
    ) throws Exception {

        mockResponse(200, body);

        assertThrows(IllegalStateException.class, () ->
            service.geocode(address)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[{\"lon\":2.3522}]",
        "[{\"lat\":48.8566}]",
        "[{\"lat\":null,\"lon\":2.3522}]",
        "[{\"lat\":48.8566,\"lon\":null}]",
        "[{\"lat\":true,\"lon\":2.3522}]",
        "[{\"lat\":48.8566,\"lon\":{}}]",
        "[{\"lat\":[],\"lon\":2.3522}]",
        "[{\"lat\":\"invalid\",\"lon\":2.3522}]",
        "[{\"lat\":48.8566,\"lon\":\"invalid\"}]",
        "[{\"lat\":\"NaN\",\"lon\":2.3522}]",
        "[{\"lat\":48.8566,\"lon\":\"Infinity\"}]",
        "[{\"lat\":\"-Infinity\",\"lon\":2.3522}]"
    })
    void geocode_withInvalidCoordinates_shouldThrowException(
        String body
    ) throws Exception {

        mockResponse(200, body);

        assertThrows(IllegalStateException.class, () ->
            service.geocode(address)
        );
    }

    @ParameterizedTest
    @CsvSource({
        "-90.01, 0",
        "90.01, 0",
        "0, -180.01",
        "0, 180.01"
    })
    void geocode_withOutOfRangeCoordinates_shouldThrowException(
        double latitude,
        double longitude
    ) throws Exception {

        String body = "[{\"lat\":" + latitude
            + ",\"lon\":" + longitude + "}]";

        mockResponse(200, body);

        assertThrows(IllegalArgumentException.class, () ->
            service.geocode(address)
        );
    }

    @Test
    void geocode_withMalformedJson_shouldThrowException()
            throws Exception {

        mockResponse(200, "{invalid json");

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> service.geocode(address)
        );

        assertInstanceOf(IOException.class, exception.getCause());
    }

    @Test
    void geocode_withIOException_shouldThrowException()
            throws Exception {

        IOException cause = new IOException("Network error");

        when(httpClient.send(
            any(HttpRequest.class),
            ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()
        )).thenThrow(cause);

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> service.geocode(address)
        );

        assertEquals(
            "Unable to contact geocoding API",
            exception.getMessage()
        );

        assertSame(cause, exception.getCause());
    }

    @Test
    void geocode_withInterruptedException_shouldRestoreInterruptStatus()
            throws Exception {

        InterruptedException cause =
            new InterruptedException("Request interrupted");

        when(httpClient.send(
            any(HttpRequest.class),
            ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()
        )).thenThrow(cause);

        try {
            IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.geocode(address)
            );

            assertEquals(
                "Geocoding request interrupted",
                exception.getMessage()
            );

            assertSame(cause, exception.getCause());
            assertTrue(Thread.currentThread().isInterrupted());

        } finally {
            Thread.interrupted();
        }
    }
}