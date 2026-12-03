package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Objects;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.InvalidHolidayOrRestDayWorkDateException;

/**
 * Calculadora de dominio puro para desglose horario conforme al Código de Trabajo de El Salvador:
 * - Franja diurna: 06:00 a 19:00
 * - Franja nocturna: 19:00 a 06:00
 * - Jornada ordinaria diaria en asueto/descanso (Art. 161 CT):
 *   8.00 h (480 min) para jornada diurna, o 7.00 h (420 min) si la jornada incluye más de 4 horas nocturnas.
 */
public final class WorkTimeBreakdownCalculator {

    private static final int DAYTIME_START_MINUTE = 6 * 60;      // 06:00 -> 360
    private static final int DAYTIME_END_MINUTE = 19 * 60;       // 19:00 -> 1140
    private static final int NIGHT_SHIFT_THRESHOLD_MINUTES = 4 * 60; // > 4 horas nocturnas -> jornada nocturna
    private static final int ORDINARY_DAYTIME_LIMIT_MINUTES = 8 * 60;
    private static final int ORDINARY_NIGHTTIME_LIMIT_MINUTES = 7 * 60;
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    private WorkTimeBreakdownCalculator() {
    }

    public static WorkTimeBreakdown calculate(
            IncidentType incidentType,
            LocalDate incidentDate,
            TimeRange timeRange,
            boolean isHoliday
    ) {
        Objects.requireNonNull(incidentType, "El tipo de novedad es obligatorio.");
        Objects.requireNonNull(incidentDate, "La fecha de la novedad es obligatoria.");

        boolean isWeeklyRestDay = incidentDate.getDayOfWeek() == DayOfWeek.SUNDAY;

        if (!incidentType.requiresTimeRange()) {
            return WorkTimeBreakdown.none(isHoliday, isWeeklyRestDay);
        }

        Objects.requireNonNull(timeRange, "El rango horario es obligatorio para " + incidentType);

        if (incidentType == IncidentType.HOLIDAY_OR_REST_DAY_WORK && !isHoliday && !isWeeklyRestDay) {
            throw new InvalidHolidayOrRestDayWorkDateException(incidentDate);
        }

        int startMinute = timeRange.startMinuteOfDay();
        int duration = timeRange.durationMinutes();

        if (incidentType == IncidentType.OVERTIME) {
            int daytimeOvertimeMinutes = 0;
            int nighttimeOvertimeMinutes = 0;

            for (int offset = 0; offset < duration; offset++) {
                int minuteOfDay = (startMinute + offset) % TimeRange.MINUTES_PER_DAY;
                if (isDaytimeMinute(minuteOfDay)) {
                    daytimeOvertimeMinutes++;
                } else {
                    nighttimeOvertimeMinutes++;
                }
            }

            BigDecimal daytimeOvertimeHours = toHours(daytimeOvertimeMinutes);
            BigDecimal nighttimeOvertimeHours = toHours(nighttimeOvertimeMinutes);
            BigDecimal totalHours = daytimeOvertimeHours.add(nighttimeOvertimeHours);

            return new WorkTimeBreakdown(
                    totalHours,
                    WorkTimeBreakdown.ZERO,
                    WorkTimeBreakdown.ZERO,
                    daytimeOvertimeHours,
                    nighttimeOvertimeHours,
                    isHoliday,
                    isWeeklyRestDay
            );
        }

        // HOLIDAY_OR_REST_DAY_WORK: determinar si la jornada ordinaria es nocturna (> 4h en franja nocturna)
        int totalNighttimeMinutes = 0;
        for (int offset = 0; offset < duration; offset++) {
            int minuteOfDay = (startMinute + offset) % TimeRange.MINUTES_PER_DAY;
            if (!isDaytimeMinute(minuteOfDay)) {
                totalNighttimeMinutes++;
            }
        }

        int ordinaryLimitMinutes = totalNighttimeMinutes > NIGHT_SHIFT_THRESHOLD_MINUTES
                ? ORDINARY_NIGHTTIME_LIMIT_MINUTES
                : ORDINARY_DAYTIME_LIMIT_MINUTES;

        int ordinaryDaytimeMinutes = 0;
        int ordinaryNighttimeMinutes = 0;
        int daytimeOvertimeMinutes = 0;
        int nighttimeOvertimeMinutes = 0;

        for (int offset = 0; offset < duration; offset++) {
            int minuteOfDay = (startMinute + offset) % TimeRange.MINUTES_PER_DAY;
            boolean daytime = isDaytimeMinute(minuteOfDay);

            if (offset < ordinaryLimitMinutes) {
                if (daytime) {
                    ordinaryDaytimeMinutes++;
                } else {
                    ordinaryNighttimeMinutes++;
                }
            } else {
                if (daytime) {
                    daytimeOvertimeMinutes++;
                } else {
                    nighttimeOvertimeMinutes++;
                }
            }
        }

        BigDecimal ordinaryDaytimeHours = toHours(ordinaryDaytimeMinutes);
        BigDecimal ordinaryNighttimeHours = toHours(ordinaryNighttimeMinutes);
        BigDecimal daytimeOvertimeHours = toHours(daytimeOvertimeMinutes);
        BigDecimal nighttimeOvertimeHours = toHours(nighttimeOvertimeMinutes);
        BigDecimal totalHours = ordinaryDaytimeHours
                .add(ordinaryNighttimeHours)
                .add(daytimeOvertimeHours)
                .add(nighttimeOvertimeHours);

        return new WorkTimeBreakdown(
                totalHours,
                ordinaryDaytimeHours,
                ordinaryNighttimeHours,
                daytimeOvertimeHours,
                nighttimeOvertimeHours,
                isHoliday,
                isWeeklyRestDay
        );
    }

    private static boolean isDaytimeMinute(int minuteOfDay) {
        return minuteOfDay >= DAYTIME_START_MINUTE && minuteOfDay < DAYTIME_END_MINUTE;
    }

    private static BigDecimal toHours(int minutes) {
        return BigDecimal.valueOf(minutes).divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP);
    }
}
