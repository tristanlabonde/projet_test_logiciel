package com.test_logiciel.repositories.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.test_logiciel.models.Activity;
import com.test_logiciel.repositories.ActivityRepository;
import com.test_logiciel.repositories.JsonFileReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class JsonActivityRepository implements ActivityRepository {

    private final Path filePath;
    private final ObjectMapper objectMapper;
    private final JsonFileReader fileReader;

    public JsonActivityRepository(Path filePath) {
        this(filePath, Files::readString);
    }

    public JsonActivityRepository(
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
    public List<Activity> findByCity(String city) {

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        try {
            String json = fileReader.read(filePath);

            List<Activity> activities = objectMapper.readValue(
                json,
                new TypeReference<List<Activity>>() {}
            );

            if (activities == null ||
                activities.stream().anyMatch(Objects::isNull)) {

                throw new IllegalStateException("Invalid activities data");
            }

            return activities.stream()
                .filter(activity ->
                    activity.city().strip().equalsIgnoreCase(city.strip())
                )
                .toList();

        } catch (IOException e) {
            throw new IllegalStateException(
                "Unable to read activities from JSON file",
                e
            );
        }
    }
}