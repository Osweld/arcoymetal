package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class IncidentDateRangeTest {

    @Test
    void shouldExpandInclusiveDatesForValidRange() {
        IncidentDateRange range = new IncidentDateRange(
                LocalDate.of(2026, 5, 13),
                LocalDate.of(2026, 5, 15)
        );

        assertEquals(
                List.of(
                        LocalDate.of(2026, 5, 13),
                        LocalDate.of(2026, 5, 14),
                        LocalDate.of(2026, 5, 15)
                ),
                range.dates()
        );
    }

    @Test
    void shouldAllowSingleDayAndMax60DaysRange() {
        IncidentDateRange singleDay = new IncidentDateRange(
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 1)
        );
        assertEquals(1, singleDay.dates().size());

        IncidentDateRange maxRange = new IncidentDateRange(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 1).plusDays(59)
        );
        assertEquals(60, maxRange.dates().size());
    }

    @Test
    void shouldRejectEndBeforeStartOrExceeding60Days() {
        assertThrows(IllegalArgumentException.class, () -> new IncidentDateRange(
                LocalDate.of(2026, 5, 10),
                LocalDate.of(2026, 5, 9)
        ));

        assertThrows(IllegalArgumentException.class, () -> new IncidentDateRange(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 1).plusDays(60)
        ));
    }

    @Test
    void shouldAllowRangeOnlyForMedicalIncapacityAndVacation() {
        assertDoesNotThrow(() -> IncidentDateRange.validateSupportsDateRange(IncidentType.MEDICAL_INCAPACITY));
        assertDoesNotThrow(() -> IncidentDateRange.validateSupportsDateRange(IncidentType.VACATION));
        assertThrows(IllegalArgumentException.class,
                () -> IncidentDateRange.validateSupportsDateRange(IncidentType.OVERTIME));
        assertThrows(IllegalArgumentException.class,
                () -> IncidentDateRange.validateSupportsDateRange(IncidentType.UNJUSTIFIED_ABSENCE));
    }
}
