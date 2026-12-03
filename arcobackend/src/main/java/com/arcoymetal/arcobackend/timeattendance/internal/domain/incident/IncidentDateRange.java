package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/**
 * Rango de fechas inclusivo para registrar novedades diarias de tipo incapacidad médica o vacación.
 */
public record IncidentDateRange(LocalDate startDate, LocalDate endDate) {

    public static final int MAX_RANGE_DAYS = 60;

    public IncidentDateRange {
        Objects.requireNonNull(startDate, "La fecha de inicio es obligatoria.");
        Objects.requireNonNull(endDate, "La fecha de fin es obligatoria.");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio."
            );
        }
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (totalDays > MAX_RANGE_DAYS) {
            throw new IllegalArgumentException(
                    "El rango de fechas no puede exceder " + MAX_RANGE_DAYS + " días consecutivos."
            );
        }
    }

    public static void validateSupportsDateRange(IncidentType incidentType) {
        Objects.requireNonNull(incidentType, "El tipo de novedad es obligatorio.");
        if (incidentType != IncidentType.MEDICAL_INCAPACITY && incidentType != IncidentType.VACATION) {
            throw new IllegalArgumentException(
                    "El registro por rango de fechas solo está permitido para incapacidad médica (MEDICAL_INCAPACITY) y vacación anual (VACATION)."
            );
        }
    }

    public List<LocalDate> dates() {
        return startDate.datesUntil(endDate.plusDays(1)).toList();
    }
}
