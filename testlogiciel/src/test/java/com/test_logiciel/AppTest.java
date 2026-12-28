package com.test_logiciel;

import com.test_logiciel.models.ActivityCategories;
import com.test_logiciel.models.Transports;
import com.test_logiciel.search.HotelSort;
import com.test_logiciel.search.RankingPriority;
import com.test_logiciel.search.SearchCriteria;
import com.test_logiciel.search.TransportSort;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    @Test
    void readCriteria_parsesRequestAndPreferences() {
        String input = String.join("\n",
            "Bordeaux",
            "Paris",
            "2027-03-15",
            "3",
            "500,50",
            "train",
            "duration",
            "4",
            "note",
            "sport, musique",
            "25",
            "hotel"
        );
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        SearchCriteria criteria = App.readCriteria(
            new Scanner(input),
            new PrintStream(output, true, StandardCharsets.UTF_8)
        );

        assertEquals("Bordeaux", criteria.request().origin());
        assertEquals("Paris", criteria.request().destination());
        assertEquals(LocalDate.of(2027, 3, 15), criteria.request().startDate());
        assertEquals(3, criteria.request().nights());
        assertEquals(500.50, criteria.request().maxBudget(), 0.001);
        assertEquals(Transports.TRAIN, criteria.preferences().transport());
        assertEquals(TransportSort.DURATION, criteria.preferences().transportSort());
        assertEquals(4.0, criteria.preferences().minNote());
        assertEquals(HotelSort.NOTE, criteria.preferences().hotelSort());
        assertEquals(
            Set.of(ActivityCategories.SPORT, ActivityCategories.MUSIQUE),
            criteria.preferences().categories()
        );
        assertEquals(25.0, criteria.preferences().maxDistanceKm());
        assertEquals(RankingPriority.HOTEL, criteria.preferences().rankingPriority());
    }

    @Test
    void readCriteria_defaultsBlankOptionalPreferences() {
        String input = String.join("\n",
            "Bordeaux",
            "Paris",
            "2027-03-15",
            "2",
            "400",
            "",
            "PRICE",
            "",
            "PRICE",
            "",
            "",
            "",
            "unused"
        );

        SearchCriteria criteria = App.readCriteria(
            new Scanner(input),
            new PrintStream(new ByteArrayOutputStream())
        );

        assertNull(criteria.preferences().transport());
        assertNull(criteria.preferences().minNote());
        assertTrue(criteria.preferences().categories().isEmpty());
        assertNull(criteria.preferences().maxDistanceKm());
        assertEquals(RankingPriority.TRANSPORT, criteria.preferences().rankingPriority());
    }

    @Test
    void readCriteria_rejectsUnknownTransport() {
        String input = String.join("\n",
            "Bordeaux",
            "Paris",
            "2027-03-15",
            "2",
            "400",
            "BUS"
        );

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> App.readCriteria(
                new Scanner(input),
                new PrintStream(new ByteArrayOutputStream())
            )
        );

        assertTrue(exception.getMessage().contains("mode de transport"));
    }
}