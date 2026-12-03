package com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class HolidayTest {

    @Test
    void shouldCreateAndUpdateHolidayWithTrimmedValues() {
        Holiday holiday = Holiday.create(
                LocalDate.of(2026, 4, 3),
                "  Viernes Santo  ",
                "  Asueto móvil de Semana Santa  "
        );

        assertNotNull(holiday.getId());
        assertEquals(LocalDate.of(2026, 4, 3), holiday.getHolidayDate());
        assertEquals("Viernes Santo", holiday.getName());
        assertEquals("Asueto móvil de Semana Santa", holiday.getDescription());

        holiday.update(LocalDate.of(2026, 4, 4), "Sábado Santo", "   ");
        assertEquals(LocalDate.of(2026, 4, 4), holiday.getHolidayDate());
        assertEquals("Sábado Santo", holiday.getName());
        assertNull(holiday.getDescription());
    }

    @Test
    void shouldRejectNullDateOrBlankName() {
        assertThrows(IllegalArgumentException.class, () -> Holiday.create(null, "Año Nuevo", null));
        assertThrows(IllegalArgumentException.class, () -> Holiday.create(LocalDate.of(2026, 1, 1), "   ", null));
    }

    @Test
    void shouldRejectOverlyLongNameOrDescription() {
        String longName = "A".repeat(121);
        String longDescription = "D".repeat(501);

        assertThrows(IllegalArgumentException.class,
                () -> Holiday.create(LocalDate.of(2026, 5, 1), longName, null));
        assertThrows(IllegalArgumentException.class,
                () -> Holiday.create(LocalDate.of(2026, 5, 1), "Día del Trabajo", longDescription));
    }
}
