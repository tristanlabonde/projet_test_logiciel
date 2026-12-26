package com.test_logiciel.repositories.impl;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.models.Activity;
import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.repositories.ActivityRepository;
import com.test_logiciel.repositories.JsonFileReader;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JsonActivityRepositoryTest {

    private Path filePath;
    private JsonFileReader fileReader;
    private ActivityRepository repository;

    @BeforeEach
    void setUp() {
        filePath = Path.of("data", "activities.json");

        fileReader = mock(JsonFileReader.class);

        repository = new JsonActivityRepository(filePath, fileReader);
    }

    private void mockJson(String json) throws IOException {
        when(fileReader.read(filePath)).thenReturn(json);
    }

    private void mockDefaultActivities() throws IOException {
        mockJson("""
            [
                {
                    "address": "10 rue de Rivoli",
                    "city": "Paris",
                    "date": "2027-03-16",
                    "activityCategorie": "EXPOSITION",
                    "price": 20.0
                },
                {
                    "address": "20 rue Victor Hugo",
                    "city": "Paris",
                    "date": "2027-03-16",
                    "activityCategorie": "MUSIQUE",
                    "price": 0.0
                },
                {
                    "address": "30 rue de Rivoli",
                    "city": "Paris",
                    "date": "2027-03-17",
                    "activityCategorie": "SPORT",
                    "price": 15.0
                },
                {
                    "address": "15 rue Sainte-Catherine",
                    "city": "Bordeaux",
                    "date": "2027-03-16",
                    "activityCategorie": "SPORT",
                    "price": 30.0
                }
            ]
            """);
    }

    // Constructeurs

    @Test
    void constructor_withNullPath_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            new JsonActivityRepository(null)
        );
    }

    @Test
    void constructor_withNullFileReader_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            new JsonActivityRepository(filePath, null)
        );
    }

    @Test
    void findByCity_withMatchingActivities_shouldReturnOnlyMatchingActivities()
            throws IOException {

        mockDefaultActivities();

        List<Activity> result = repository.findByCity("Paris");

        assertEquals(
            List.of(
                new Activity(
                    "10 rue de Rivoli",
                    LocalDate.of(2027, 3, 16),
                    ActivityCategories.EXPOSITION,
                    20.0,
                    "Paris"
                ),
                new Activity(
                    "20 rue Victor Hugo",
                    LocalDate.of(2027, 3, 16),
                    ActivityCategories.MUSIQUE,
                    0.0,
                    "Paris"
                ),
                new Activity(
                    "30 rue de Rivoli",
                    LocalDate.of(2027, 3, 17),
                    ActivityCategories.SPORT,
                    15.0,
                    "Paris"
                )
            ),
            result
        );

        verify(fileReader).read(filePath);
    }

    @ParameterizedTest
    @ValueSource(strings = {"paris", "PARIS", " Paris ", "\tParis\t"})
    void findByCity_withDifferentCityFormatting_shouldReturnMatchingActivities(
        String city
    ) throws IOException {

        mockJson("""
            [
                {
                    "address": "10 rue de Rivoli",
                    "city": " pArIs ",
                    "date": "2027-03-16",
                    "activityCategorie": "SPORT",
                    "price": 20.0
                }
            ]
            """);

        assertEquals(
            List.of(
                new Activity(
                    "10 rue de Rivoli",
                    LocalDate.of(2027, 3, 16),
                    ActivityCategories.SPORT,
                    20.0,
                    " pArIs "
                )
            ),
            repository.findByCity(city)
        );
    }

    @Test
    void findByCity_withUnknownCity_shouldReturnEmptyList()
            throws IOException {

        mockDefaultActivities();

        assertTrue(repository.findByCity("Lyon").isEmpty());
    }

    @Test
    void findByCity_withEmptyJsonArray_shouldReturnEmptyList()
            throws IOException {

        mockJson("[]");

        assertTrue(repository.findByCity("Paris").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void findByCity_withInvalidCity_shouldThrowException(
        String invalidCity
    ) {
        assertThrows(IllegalArgumentException.class, () ->
            repository.findByCity(invalidCity)
        );

        verifyNoInteractions(fileReader);
    }

    @Test
    void findByCity_withMissingFile_shouldThrowException()
            throws IOException {

        IOException cause =
            new NoSuchFileException(filePath.toString());

        when(fileReader.read(filePath)).thenThrow(cause);

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> repository.findByCity("Paris")
        );

        assertEquals(
            "Unable to read activities from JSON file",
            exception.getMessage()
        );

        assertSame(cause, exception.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        " ",
        "[{"
    })
    void findByCity_withEmptyOrMalformedFile_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "null",
        "{}",
        "42",
        "\"activity\""
    })
    void findByCity_withInvalidJsonRoot_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[null]",
        """
        [
            {
                "address": "10 rue de Rivoli",
                "city": "Paris",
                "date": "2027-03-16",
                "activityCategorie": "SPORT",
                "price": 20.0
            },
            null
        ]
        """
    })
    void findByCity_withNullActivity_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        [{"city":"Paris","date":"2027-03-16",
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","date":"2027-03-16",
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":"Paris",
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":"Paris",
          "date":"2027-03-16","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":"Paris",
          "date":"2027-03-16","activityCategorie":"SPORT"}]
        """
    })
    void findByCity_withMissingProperty_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        [{"address":null,"city":"Paris","date":"2027-03-16",
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":null,"date":"2027-03-16",
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":"Paris","date":null,
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":"Paris","date":"2027-03-16",
          "activityCategorie":null,"price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":"Paris","date":"2027-03-16",
          "activityCategorie":"SPORT","price":null}]
        """
    })
    void findByCity_withNullProperty_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        [{"address":"","city":"Paris","date":"2027-03-16",
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":" ","date":"2027-03-16",
          "activityCategorie":"SPORT","price":20}]
        """,
        """
        [{"address":"Rue de Rivoli","city":"Paris","date":"2027-03-16",
          "activityCategorie":"SPORT","price":-0.01}]
        """
    })
    void findByCity_withInvalidActivity_shouldThrowException(
        String json
    ) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "invalid-date",
        "16/03/2027",
        "2027-02-29",
        "2027-13-01"
    })
    void findByCity_withInvalidDate_shouldThrowException(
        String invalidDate
    ) throws IOException {

        mockJson("""
            [
                {
                    "address": "Rue de Rivoli",
                    "city": "Paris",
                    "date": "%s",
                    "activityCategorie": "SPORT",
                    "price": 20.0
                }
            ]
            """.formatted(invalidDate));

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "\"CINEMA\"",
        "\"sport\"",
        "0",
        "1",
        "2"
    })
    void findByCity_withInvalidCategory_shouldThrowException(
        String invalidCategory
    ) throws IOException {

        mockJson("""
            [
                {
                    "address": "Rue de Rivoli",
                    "city": "Paris",
                    "date": "2027-03-16",
                    "activityCategorie": %s,
                    "price": 20.0
                }
            ]
            """.formatted(invalidCategory));

        assertThrows(IllegalStateException.class, () ->
            repository.findByCity("Paris")
        );
    }


    @Test
    void findByCity_withUpdatedJson_shouldReturnUpdatedActivities()
            throws IOException {

        mockDefaultActivities();

        assertEquals(3, repository.findByCity("Paris").size());

        mockJson("""
            [
                {
                    "address": "40 rue de Rivoli",
                    "city": "Paris",
                    "date": "2027-03-18",
                    "activityCategorie": "EXPOSITION",
                    "price": 40.0
                }
            ]
            """);

        assertEquals(
            List.of(
                new Activity(
                    "40 rue de Rivoli",
                    LocalDate.of(2027, 3, 18),
                    ActivityCategories.EXPOSITION,
                    40.0,
                    "Paris"
                )
            ),
            repository.findByCity("Paris")
        );

        verify(fileReader, times(2)).read(filePath);
    }
}