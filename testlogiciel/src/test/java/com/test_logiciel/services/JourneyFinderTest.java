package com.test_logiciel.services;

import com.test_logiciel.models.Journey;
import com.test_logiciel.models.Transports;
import com.test_logiciel.models.Trip;
import com.test_logiciel.policies.ConnectionTimePolicy;
import com.test_logiciel.repositories.TripRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JourneyFinderTest {

    private TripRepository tripRepository;
    private ConnectionTimePolicy policy;
    private JourneyFinder finder;
    private LocalDate date;

    @BeforeEach
    void setUp() {
        tripRepository = mock(TripRepository.class);
        policy = city -> Duration.ofMinutes(30);
        finder = new JourneyFinder(tripRepository, policy);
        date = LocalDate.of(2027, 3, 15);
    }

    @Test
    void find_returnsDirectAndValidIndirectJourneysForRequestedDateAndMode() {
        Trip direct = trip("Bordeaux", "Paris", date.atTime(8, 0),
            date.atTime(10, 0), Transports.TRAIN, 90);

        Trip firstLeg = trip("Bordeaux", "Tours", date.atTime(7, 0),
            date.atTime(8, 0), Transports.TRAIN, 25);

        Trip secondLeg = trip("Tours", "Paris", date.atTime(8, 30),
            date.atTime(10, 30), Transports.TRAIN, 30);

        Trip tooShortConnection = trip("Tours", "Paris", date.atTime(8, 20),
            date.atTime(10, 0), Transports.TRAIN, 10);

        Trip wrongTransport = trip("Bordeaux", "Paris", date.atTime(9, 0),
            date.atTime(10, 0), Transports.AVION, 20);

        Trip wrongDate = trip("Bordeaux", "Paris", date.plusDays(1).atTime(9, 0),
            date.plusDays(1).atTime(10, 0), Transports.TRAIN, 20);

        when(tripRepository.findAll()).thenReturn(List.of(
            direct, firstLeg, secondLeg,
            tooShortConnection, wrongTransport, wrongDate
        ));

        List<Journey> result =
            finder.find("Bordeaux", "Paris", date, Transports.TRAIN);

        assertEquals(2, result.size());
        assertEquals(List.of(direct), result.get(0).getTrips());
        assertEquals(List.of(firstLeg, secondLeg), result.get(1).getTrips());
    }

    @Test
    void find_doesNotAllowCityCycles() {
        Trip first = trip("Bordeaux", "Tours", date.atTime(7, 0),
            date.atTime(8, 0), Transports.TRAIN, 20);

        Trip cycle = trip("Tours", "Bordeaux", date.atTime(8, 30),
            date.atTime(9, 0), Transports.TRAIN, 20);

        Trip direct = trip("Bordeaux", "Paris", date.atTime(9, 30),
            date.atTime(11, 0), Transports.TRAIN, 50);

        when(tripRepository.findAll()).thenReturn(
            List.of(first, cycle, direct)
        );

        List<Journey> result =
            finder.find("Bordeaux", "Paris", date, Transports.TRAIN);

        assertEquals(1, result.size());
        assertEquals(List.of(direct), result.get(0).getTrips());
    }

    @Test
    void find_rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () ->
            finder.find("Paris", " paris ", date, Transports.TRAIN)
        );

        assertThrows(NullPointerException.class, () ->
            finder.find("Bordeaux", "Paris", null, Transports.TRAIN)
        );

        assertThrows(IllegalArgumentException.class, () ->
            finder.find("", "Paris", date, Transports.TRAIN)
        );

        assertThrows(IllegalArgumentException.class, () ->
            finder.find("Paris", "", date, Transports.TRAIN)
        );

        verifyNoInteractions(tripRepository);
    }

    private static Trip trip(
        String from,
        String to,
        LocalDateTime departure,
        LocalDateTime arrival,
        Transports transport,
        double price
    ) {
        return new Trip(from, to, transport, price, departure, arrival);
    }
}