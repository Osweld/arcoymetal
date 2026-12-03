package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.InvalidHolidayOrRestDayWorkDateException;

class WorkTimeBreakdownCalculatorTest {

    private static final LocalDate REGULAR_WEDNESDAY = LocalDate.of(2026, 3, 4);
    private static final LocalDate SUNDAY_REST_DAY = LocalDate.of(2026, 3, 8);
    private static final LocalDate HOLIDAY_FRIDAY = LocalDate.of(2026, 5, 1);

    @Test
    void shouldSplitOvertimeAcrossDaytimeAndNighttimeBoundaries() {
        WorkTimeBreakdown result = WorkTimeBreakdownCalculator.calculate(
                IncidentType.OVERTIME,
                REGULAR_WEDNESDAY,
                new TimeRange(LocalTime.of(17, 0), LocalTime.of(21, 30)),
                false
        );

        assertEquals(new BigDecimal("4.50"), result.totalHours());
        assertEquals(new BigDecimal("0.00"), result.ordinaryDaytimeHours());
        assertEquals(new BigDecimal("0.00"), result.ordinaryNighttimeHours());
        assertEquals(new BigDecimal("2.00"), result.daytimeOvertimeHours());
        assertEquals(new BigDecimal("2.50"), result.nighttimeOvertimeHours());
        assertFalse(result.holiday());
        assertFalse(result.weeklyRestDay());
    }

    @Test
    void shouldHandleOvertimeCrossingMidnightAndSixAmBoundary() {
        WorkTimeBreakdown result = WorkTimeBreakdownCalculator.calculate(
                IncidentType.OVERTIME,
                SUNDAY_REST_DAY,
                new TimeRange(LocalTime.of(22, 0), LocalTime.of(7, 0)),
                false
        );

        assertEquals(new BigDecimal("9.00"), result.totalHours());
        assertEquals(new BigDecimal("1.00"), result.daytimeOvertimeHours());
        assertEquals(new BigDecimal("8.00"), result.nighttimeOvertimeHours());
        assertFalse(result.holiday());
        assertTrue(result.weeklyRestDay());
    }

    @Test
    void shouldApply8HourOrdinaryCapForDaytimeShiftOnHoliday() {
        WorkTimeBreakdown result = WorkTimeBreakdownCalculator.calculate(
                IncidentType.HOLIDAY_OR_REST_DAY_WORK,
                HOLIDAY_FRIDAY,
                new TimeRange(LocalTime.of(8, 0), LocalTime.of(18, 0)),
                true
        );

        assertEquals(new BigDecimal("10.00"), result.totalHours());
        assertEquals(new BigDecimal("8.00"), result.ordinaryDaytimeHours());
        assertEquals(new BigDecimal("0.00"), result.ordinaryNighttimeHours());
        assertEquals(new BigDecimal("2.00"), result.daytimeOvertimeHours());
        assertEquals(new BigDecimal("0.00"), result.nighttimeOvertimeHours());
        assertTrue(result.holiday());
        assertFalse(result.weeklyRestDay());
    }

    @Test
    void shouldApply8HourCapWhenNighttimePortionIsAtMost4Hours() {
        WorkTimeBreakdown result = WorkTimeBreakdownCalculator.calculate(
                IncidentType.HOLIDAY_OR_REST_DAY_WORK,
                SUNDAY_REST_DAY,
                new TimeRange(LocalTime.of(11, 0), LocalTime.of(21, 0)),
                false
        );

        assertEquals(new BigDecimal("10.00"), result.totalHours());
        assertEquals(new BigDecimal("8.00"), result.ordinaryDaytimeHours());
        assertEquals(new BigDecimal("0.00"), result.ordinaryNighttimeHours());
        assertEquals(new BigDecimal("0.00"), result.daytimeOvertimeHours());
        assertEquals(new BigDecimal("2.00"), result.nighttimeOvertimeHours());
        assertFalse(result.holiday());
        assertTrue(result.weeklyRestDay());
    }

    @Test
    void shouldApply7HourOrdinaryCapForNighttimeShiftPerElSalvadorArt161() {
        WorkTimeBreakdown result = WorkTimeBreakdownCalculator.calculate(
                IncidentType.HOLIDAY_OR_REST_DAY_WORK,
                HOLIDAY_FRIDAY,
                new TimeRange(LocalTime.of(17, 0), LocalTime.of(2, 0)),
                true
        );

        // 17:00-19:00 = 2h diurnas; 19:00-02:00 = 7h nocturnas (>4h nocturnas -> tope 7h ordinarias)
        // Primeras 7h (17:00-00:00): 2.00h ordinarias diurnas + 5.00h ordinarias nocturnas
        // Excedente 2h (00:00-02:00): 2.00h extra nocturnas
        assertEquals(new BigDecimal("9.00"), result.totalHours());
        assertEquals(new BigDecimal("2.00"), result.ordinaryDaytimeHours());
        assertEquals(new BigDecimal("5.00"), result.ordinaryNighttimeHours());
        assertEquals(new BigDecimal("0.00"), result.daytimeOvertimeHours());
        assertEquals(new BigDecimal("2.00"), result.nighttimeOvertimeHours());
    }

    @Test
    void shouldRejectHolidayOrRestDayWorkOnRegularWorkday() {
        assertThrows(InvalidHolidayOrRestDayWorkDateException.class, () ->
                WorkTimeBreakdownCalculator.calculate(
                        IncidentType.HOLIDAY_OR_REST_DAY_WORK,
                        REGULAR_WEDNESDAY,
                        new TimeRange(LocalTime.of(8, 0), LocalTime.of(16, 0)),
                        false
                )
        );
    }

    @Test
    void shouldRejectEqualStartAndEndTimeOrExcessiveDuration() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeRange(LocalTime.of(8, 0), LocalTime.of(8, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> new TimeRange(LocalTime.of(6, 0), LocalTime.of(23, 0))); // 17h > 16h
    }
}
