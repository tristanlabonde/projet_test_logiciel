package com.test_logiciel.repositories.impl;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.models.Trip;
import com.test_logiciel.models.Transports;
import com.test_logiciel.repositories.JsonFileReader;
import com.test_logiciel.repositories.TripRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JsonTripRepositoryTest {

    private Path filePath;
    private JsonFileReader fileReader;
    private TripRepository repository;

    private String departure;
    private String arrival;

    @BeforeEach
    void setUp() {
        filePath = Path.of("data", "trips.json");

        fileReader = mock(JsonFileReader.class);

        repository = new JsonTripRepository(filePath, fileReader);

        departure = "2027-03-15T08:00:00";
        arrival = "2027-03-15T10:00:00";
    }

    private void mockJson(String json) throws IOException {
        when(fileReader.read(filePath)).thenReturn(json);
    }

    private void mockTrip(
        String startCity,
        String endCity,
        String transportJson,
        String priceJson,
        String departureDateTime,
        String arrivalDateTime
    ) throws IOException {

        mockJson("""
            [
                {
                    "startCity": "%s",
                    "endCity": "%s",
                    "transport": %s,
                    "price": %s,
                    "departureDateTime": "%s",
                    "arrivalDateTime": "%s"
                }
            ]
            """.formatted(
                startCity,
                endCity,
                transportJson,
                priceJson,
                departureDateTime,
                arrivalDateTime
            ));
    }

    private void mockDefaultTrips() throws IOException {
        mockJson("""
            [
                {
                    "startCity": "Bordeaux",
                    "endCity": "Paris",
                    "transport": "TRAIN",
                    "price": 50.0,
                    "departureDateTime": "2027-03-15T08:00:00",
                    "arrivalDateTime": "2027-03-15T10:00:00"
                },
                {
                    "startCity": "Paris",
                    "endCity": "Bordeaux",
                    "transport": "AVION",
                    "price": 0.0,
                    "departureDateTime": "2027-03-18T18:00:00",
                    "arrivalDateTime": "2027-03-18T19:00:00"
                }
            ]
            """);
    }

    @Test
    void constructor_withNullPath_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            new JsonTripRepository(null)
        );
    }

    @Test
    void constructor_withNullFileReader_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            new JsonTripRepository(filePath, null)
        );
    }

    @Test
    void findAll_withValidTrips_shouldReturnAllTrips()
            throws IOException {

        mockDefaultTrips();

        List<Trip> result = repository.findAll();

        assertEquals(
            List.of(
                new Trip(
                    "Bordeaux",
                    "Paris",
                    Transports.TRAIN,
                    50.0,
                    LocalDateTime.of(2027, 3, 15, 8, 0),
                    LocalDateTime.of(2027, 3, 15, 10, 0)
                ),
                new Trip(
                    "Paris",
                    "Bordeaux",
                    Transports.AVION,
                    0.0,
                    LocalDateTime.of(2027, 3, 18, 18, 0),
                    LocalDateTime.of(2027, 3, 18, 19, 0)
                )
            ),
            result
        );

        verify(fileReader).read(filePath);
    }

    @Test
    void findAll_withEmptyJsonArray_shouldReturnEmptyList()
            throws IOException {

        mockJson("[]");

        assertTrue(repository.findAll().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "[{"})
    void findAll_withEmptyOrMalformedFile_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "null",
        "{}",
        "42",
        "\"trip\""
    })
    void findAll_withInvalidJsonRoot_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[null]",
        """
        [
            {
                "startCity": "Bordeaux",
                "endCity": "Paris",
                "transport": "TRAIN",
                "price": 50.0,
                "departureDateTime": "2027-03-15T08:00:00",
                "arrivalDateTime": "2027-03-15T10:00:00"
            },
            null
        ]
        """
    })
    void findAll_withNullTrip_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        [{"endCity":"Paris","transport":"TRAIN","price":50,
          "departureDateTime":"2027-03-15T08:00:00",
          "arrivalDateTime":"2027-03-15T10:00:00"}]
        """,
        """
        [{"startCity":"Bordeaux","transport":"TRAIN",
          "departureDateTime":"2027-03-15T08:00:00",
          "arrivalDateTime":"2027-03-15T10:00:00"}]
        """,
    })
    void findAll_withMissingProperty_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        [{"startCity":null,"endCity":"Paris",
          "transport":"TRAIN","price":50,
          "departureDateTime":"2027-03-15T08:00:00",
          "arrivalDateTime":"2027-03-15T10:00:00"}]
        """,
        """
        [{"startCity":"Bordeaux","endCity":null,
          "transport":"TRAIN","price":50,
          "departureDateTime":"2027-03-15T08:00:00",
          "arrivalDateTime":"2027-03-15T10:00:00"}]
        """
    })
    void findAll_withNullProperty_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    // Villes invalides

    @ParameterizedTest
    @CsvSource({
        "' ', Paris",
        "Bordeaux, ''",
        "Bordeaux, Bordeaux",
        "Bordeaux, bordeaux",
        "Bordeaux, ' Bordeaux '"
    })
    void findAll_withInvalidCities_shouldThrowException(
        String startCity,
        String endCity
    ) throws IOException {

        mockTrip(
            startCity, endCity,
            "\"TRAIN\"", "50.0",
            departure, arrival
        );

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    // Prix invalide

    @ParameterizedTest
    @ValueSource(strings = {
        "-0.01",
        "-50.0",
        "\"NaN\"",
        "\"Infinity\"",
        "\"-Infinity\""
    })
    void findAll_withInvalidPrice_shouldThrowException(
        String invalidPrice
    ) throws IOException {

        mockTrip(
            "Bordeaux", "Paris",
            "\"TRAIN\"", invalidPrice,
            departure, arrival
        );

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "2027-03-15T07:59:59",
        "2027-03-15T08:00:00"
    })
    void findAll_withInvalidArrivalDateTime_shouldThrowException(String invalidArrival
    ) throws IOException {

        mockTrip(
            "Bordeaux", "Paris",
            "\"TRAIN\"", "50.0",
            departure, invalidArrival
        );

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    // Transports invalides

    @ParameterizedTest
    @ValueSource(strings = {"\"BUS\"", "\"train\""})
    void findAll_withInvalidTransport_shouldThrowException(
        String invalidTransport
    ) throws IOException {

        mockTrip(
            "Bordeaux", "Paris",
            invalidTransport, "50.0",
            departure, arrival
        );

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "1"})
    void findAll_withNumericTransport_shouldThrowException(
        String invalidTransport
    ) throws IOException {

        mockTrip(
            "Bordeaux", "Paris",
            invalidTransport, "50.0",
            departure, arrival
        );

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @Test
    void findAll_shouldReturnUnmodifiableList()
            throws IOException {

        mockDefaultTrips();

        List<Trip> result = repository.findAll();

        assertThrows(UnsupportedOperationException.class, () ->
            result.clear()
        );
    }


    @Test
    void findAll_withTrailingTokens_shouldThrowException()
            throws IOException {

        mockJson("[] []");

        assertThrows(IllegalStateException.class, () ->
            repository.findAll()
        );
    }

    @Test
    void findAll_withUpdatedJson_shouldReturnUpdatedTrips()
            throws IOException {

        mockDefaultTrips();

        assertEquals(2, repository.findAll().size());

        mockTrip(
            "Bordeaux", "Paris",
            "\"TRAIN\"", "80.0",
            departure, arrival
        );

        assertEquals(
            List.of(
                new Trip(
                    "Bordeaux",
                    "Paris",
                    Transports.TRAIN,
                    80.0,
                    LocalDateTime.of(2027, 3, 15, 8, 0),
                    LocalDateTime.of(2027, 3, 15, 10, 0)
                )
            ),
            repository.findAll()
        );

        verify(fileReader, times(2)).read(filePath);
    }
}