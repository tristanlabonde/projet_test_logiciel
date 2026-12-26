package com.test_logiciel.repositories.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.test_logiciel.models.Hotel;
import com.test_logiciel.repositories.HotelRepository;
import com.test_logiciel.repositories.JsonFileReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class JsonHotelRepository implements HotelRepository {

    private final Path filePath;
    private final ObjectMapper objectMapper;

    //Abstraction de la lecture du fichier pour faciliter les tests unitaires (pvoir mock les lectures de files)
    private final JsonFileReader fileReader;

    public JsonHotelRepository(Path filePath) {
        this(filePath, Files::readString);
    }

    public JsonHotelRepository(
        Path filePath,
        JsonFileReader fileReader
    ) {
        this.filePath = Objects.requireNonNull(filePath);
        this.fileReader = Objects.requireNonNull(fileReader);

        this.objectMapper = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    }

    @Override
    public List<Hotel> findByCity(String city) {

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        try {
            String json = fileReader.read(filePath);

            List<Hotel> hotels = objectMapper.readValue(
                json,
                new TypeReference<List<Hotel>>() {}
            );

            if (hotels == null || hotels.stream().anyMatch(Objects::isNull)) {
                throw new IllegalStateException("Invalid hotels data");
            }

            return hotels.stream()
                .filter(hotel -> hotel.city().strip().equalsIgnoreCase(city.strip()))
                .toList();

        } catch (IOException e) {
            throw new IllegalStateException(
                "Unable to read hotels from JSON file",
                e
            );
        }
    }
}