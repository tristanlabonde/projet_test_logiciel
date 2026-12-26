package com.test_logiciel.repositories.impl;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.test_logiciel.models.Hotel;
import com.test_logiciel.repositories.HotelRepository;
import com.test_logiciel.repositories.JsonFileReader;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JsonHotelRepositoryTest {

    private Path filePath;
    private JsonFileReader fileReader;
    private HotelRepository repository;

    @BeforeEach
    void setUp() {
        filePath = Path.of("data", "hotels.json");

        fileReader = mock(JsonFileReader.class);

        repository = new JsonHotelRepository(filePath, fileReader);
    }

    private void mockJson(String json) throws IOException {
        when(fileReader.read(filePath)).thenReturn(json);
    }

    private void mockDefaultHotels() throws IOException {
        mockJson("""
            [
                {
                    "address": "10 rue Victor Hugo",
                    "city": "Paris",
                    "note": 4.5,
                    "pricePerNight": 120.0
                },
                {
                    "address": "20 rue de Rivoli",
                    "city": "Paris",
                    "note": 3.0,
                    "pricePerNight": 0.0
                },
                {
                    "address": "15 rue Sainte-Catherine",
                    "city": "Bordeaux",
                    "note": 4.0,
                    "pricePerNight": 95.0
                }
            ]
            """);
    }

    @Test
    void constructor_withNullPath_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            new JsonHotelRepository(null)
        );
    }

    @Test
    void constructor_withNullFileReader_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            new JsonHotelRepository(filePath, null)
        );
    }

    @Test
    void findByCity_withMatchingHotels_shouldReturnOnlyMatchingHotels()
            throws IOException {

        mockDefaultHotels();

        List<Hotel> result = repository.findByCity("Paris");

        assertEquals(
            List.of(
                new Hotel("10 rue Victor Hugo", "Paris", 4.5, 120.0),
                new Hotel("20 rue de Rivoli", "Paris", 3.0, 0.0)
            ),
            result
        );

        verify(fileReader).read(filePath);
    }

    @ParameterizedTest
    @ValueSource(strings = {"paris", "PARIS", " Paris ", "\tParis\t"})
    void findByCity_withDifferentCityFormatting_shouldReturnMatchingHotels(String city) throws IOException {

        mockJson("""
            [
                {
                    "address": "10 rue Victor Hugo",
                    "city": " pArIs ",
                    "note": 4.5,
                    "pricePerNight": 120.0
                }
            ]
            """);

        assertEquals(List.of(new Hotel("10 rue Victor Hugo", " pArIs ", 4.5, 120.0)),repository.findByCity(city));
    }

    @Test
    void findByCity_withUnknownCity_shouldReturnEmptyList() throws IOException {

        mockDefaultHotels();

        assertTrue(repository.findByCity("Lyon").isEmpty());
    }

    @Test
    void findByCity_withEmptyJsonArray_shouldReturnEmptyList() throws IOException {

        mockJson("[]");

        assertTrue(repository.findByCity("Paris").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void findByCity_withInvalidCity_shouldThrowException(String invalidCity) {

        assertThrows(IllegalArgumentException.class, () ->
            repository.findByCity(invalidCity)
        );

        verifyNoInteractions(fileReader);
    }

    @Test
    void findByCity_withMissingFile_shouldThrowException() throws IOException {

        IOException cause =
            new NoSuchFileException(filePath.toString());

        when(fileReader.read(filePath)).thenThrow(cause);

        IllegalStateException exception = assertThrows(IllegalStateException.class,() -> repository.findByCity("Paris"));

        assertEquals("Unable to read hotels from JSON file",exception.getMessage());

        assertSame(cause, exception.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        " ",
        "[{"
    })
    void findByCity_withEmptyOrMalformedFile_shouldThrowException(String json) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->repository.findByCity("Paris"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "null",
        "{}",
        "42",
        "\"hotel\""
    })
    void findByCity_withInvalidJsonRoot_shouldThrowException(String json) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->repository.findByCity("Paris"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[null]",
        """
        [
            {
                "address": "10 rue Victor Hugo",
                "city": "Paris",
                "note": 4.5,
                "pricePerNight": 120.0
            },
            null
        ]
        """
    })
    void findByCity_withNullHotel_shouldThrowException(String json) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->repository.findByCity("Paris"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[{\"city\":\"Paris\",\"note\":4.5,\"pricePerNight\":120}]",
        "[{\"address\":\"Rue Victor Hugo\",\"note\":4.5,\"pricePerNight\":120}]",
        "[{\"address\":\"Rue Victor Hugo\",\"city\":\"Paris\",\"pricePerNight\":120}]",
        "[{\"address\":\"Rue Victor Hugo\",\"city\":\"Paris\",\"note\":4.5}]"
    })
    void findByCity_withMissingProperty_shouldThrowException(String json) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->repository.findByCity("Paris"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[{\"address\":null,\"city\":\"Paris\",\"note\":4.5,\"pricePerNight\":120}]",
        "[{\"address\":\"Rue Victor Hugo\",\"city\":null,\"note\":4.5,\"pricePerNight\":120}]",
        "[{\"address\":\"Rue Victor Hugo\",\"city\":\"Paris\",\"note\":null,\"pricePerNight\":120}]",
        "[{\"address\":\"Rue Victor Hugo\",\"city\":\"Paris\",\"note\":4.5,\"pricePerNight\":null}]"
    })
    void findByCity_withNullProperty_shouldThrowException(String json) throws IOException {

        mockJson(json);

        assertThrows(IllegalStateException.class, () ->repository.findByCity("Paris"));
    }


    @Test
    void findByCity_withUpdatedJson_shouldReturnUpdatedHotels() throws IOException {

        mockDefaultHotels();

        assertEquals(2, repository.findByCity("Paris").size());

        mockJson("""
            [
                {
                    "address": "30 rue de Rivoli",
                    "city": "Paris",
                    "note": 5.0,
                    "pricePerNight": 150.0
                }
            ]
            """);

        assertEquals(
            List.of(new Hotel("30 rue de Rivoli", "Paris", 5.0, 150.0)),
            repository.findByCity("Paris")
        );

        verify(fileReader, times(2)).read(filePath);
    }
}