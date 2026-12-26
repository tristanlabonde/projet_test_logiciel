package com.test_logiciel.repositories.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.test_logiciel.models.Trip;
import com.test_logiciel.repositories.TripRepository;
import com.test_logiciel.repositories.JsonFileReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class JsonTripRepository implements TripRepository {

    private final Path filePath;
    private final ObjectMapper objectMapper;
    private final JsonFileReader fileReader;

    public JsonTripRepository(Path filePath) {
        this(filePath, Files::readString);
    }

    public JsonTripRepository(
        Path filePath,
        JsonFileReader fileReader
    ) {
        this.filePath = Objects.requireNonNull(filePath);
        this.fileReader = Objects.requireNonNull(fileReader);

        this.objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS);
    }

    @Override
    public List<Trip> findAll() {

        try {
            String json = fileReader.read(filePath);

            List<Trip> trips = objectMapper.readValue(json,new TypeReference<List<Trip>>() {});

            if (trips == null || trips.stream().anyMatch(Objects::isNull)) {
                throw new IllegalStateException("Invalid trips data");
            }

            return List.copyOf(trips);

        } catch (IOException e) {
            throw new IllegalStateException(
                "Unable to read trips from JSON file",
                e
            );
        }
    }
}