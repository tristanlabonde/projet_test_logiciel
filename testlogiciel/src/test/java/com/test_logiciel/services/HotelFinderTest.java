package com.test_logiciel.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.test_logiciel.models.Hotel;
import com.test_logiciel.repositories.HotelRepository;
import com.test_logiciel.search.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HotelFinderTest {

    private HotelRepository hotelRepository;
    private HotelFinder hotelFinder;

    private TripRequest request;

    private Hotel hotelBelow;
    private Hotel hotelEqual;
    private Hotel hotelAbove;

    @BeforeEach
    void setUp() {
        hotelRepository = mock(HotelRepository.class);
        hotelFinder = new HotelFinder(hotelRepository);

        request = new TripRequest(
            "Bordeaux",
            "Paris",
            LocalDate.of(2027, 3, 15),
            3,
            500.0
        );

        hotelBelow = new Hotel("10 rue de Rivoli", "Paris", 2.99, 60.0);
        hotelEqual = new Hotel("20 rue de Rivoli", "Paris", 3.0, 80.0);
        hotelAbove = new Hotel("30 rue de Rivoli", "Paris", 3.01, 100.0);
    }

    private SearchCriteria criteriaWithMinNote(Double minNote) {
        UserPreferences preferences = new UserPreferences(
            null,
            TransportSort.PRICE,
            minNote,
            HotelSort.PRICE,
            Set.of(),
            null,
            RankingPriority.TRANSPORT
        );

        return new SearchCriteria(request, preferences);
    }

    @Test
    void constructor_withNullRepository_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            new HotelFinder(null)
        );
    }

    @Test
    void find_withNullCriteria_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
            hotelFinder.find(null)
        );

        verifyNoInteractions(hotelRepository);
    }

    @Test
    void find_withMinimumNote_shouldReturnCompatibleHotels() {
        SearchCriteria criteria = criteriaWithMinNote(3.0);

        when(hotelRepository.findByCity("Paris"))
            .thenReturn(List.of(hotelBelow, hotelEqual, hotelAbove));

        List<Hotel> result = hotelFinder.find(criteria);

        assertEquals(List.of(hotelEqual, hotelAbove), result);

        verify(hotelRepository).findByCity("Paris");
    }

    @Test
    void find_withoutMinimumNote_shouldReturnAllHotels() {
        SearchCriteria criteria = criteriaWithMinNote(null);

        List<Hotel> hotels = List.of(hotelBelow, hotelEqual, hotelAbove);

        when(hotelRepository.findByCity("Paris"))
            .thenReturn(hotels);

        List<Hotel> result = hotelFinder.find(criteria);

        assertEquals(hotels, result);

        verify(hotelRepository).findByCity("Paris");
    }

    @Test
    void find_withNoCompatibleHotels_shouldReturnEmptyList() {
        SearchCriteria criteria = criteriaWithMinNote(4.0);

        when(hotelRepository.findByCity("Paris"))
            .thenReturn(List.of(hotelBelow, hotelEqual, hotelAbove));

        List<Hotel> result = hotelFinder.find(criteria);

        assertTrue(result.isEmpty());
    }

    @Test
    void find_withoutAvailableHotels_shouldReturnEmptyList() {
        SearchCriteria criteria = criteriaWithMinNote(3.0);

        when(hotelRepository.findByCity("Paris"))
            .thenReturn(List.of());

        List<Hotel> result = hotelFinder.find(criteria);

        assertTrue(result.isEmpty());
    }

    @Test
    void find_withRepositoryError_shouldPropagateException() {
        SearchCriteria criteria = criteriaWithMinNote(3.0);

        IllegalStateException exception =
            new IllegalStateException("Data unavailable");

        when(hotelRepository.findByCity("Paris"))
            .thenThrow(exception);

        IllegalStateException result = assertThrows(
            IllegalStateException.class,
            () -> hotelFinder.find(criteria)
        );

        assertSame(exception, result);
    }
}