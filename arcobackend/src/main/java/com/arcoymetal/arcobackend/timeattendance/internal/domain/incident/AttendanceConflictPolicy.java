package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentConflictException;

/**
 * Política de dominio que valida inconsistencias y solapamientos de novedades para un empleado
 * en una misma fecha.
 */
public final class AttendanceConflictPolicy {

    private static final BigDecimal ONE_DAY = new BigDecimal("1.00");

    private AttendanceConflictPolicy() {
    }

    public static void validateNoConflicts(
            AttendanceIncident candidate,
            List<AttendanceIncident> existingOnSameDate
    ) {
        Objects.requireNonNull(candidate, "La novedad candidata es obligatoria.");
        Objects.requireNonNull(existingOnSameDate, "La lista de novedades existentes es obligatoria.");

        List<AttendanceIncident> activeOthers = existingOnSameDate.stream()
                .filter(existing -> !existing.getId().equals(candidate.getId()))
                .filter(existing -> existing.getStatus().isActiveForConflicts())
                .toList();

        if (activeOthers.isEmpty()) {
            return;
        }

        if (candidate.isFullDayBlocking()) {
            throw new AttendanceIncidentConflictException(
                    "No se puede registrar una novedad de día completo en " + candidate.getIncidentDate()
                            + " porque ya existen otras novedades activas para el empleado en esa fecha."
            );
        }

        for (AttendanceIncident existing : activeOthers) {
            if (existing.isFullDayBlocking()) {
                throw new AttendanceIncidentConflictException(
                        "No se puede registrar " + candidate.getIncidentType() + " en " + candidate.getIncidentDate()
                                + " porque el empleado ya tiene una novedad de día completo ("
                                + existing.getIncidentType() + ") en esa fecha."
                );
            }

            if (candidate.getTimeRange() != null && existing.getTimeRange() != null
                    && candidate.getTimeRange().overlapsWith(existing.getTimeRange())) {
                throw new AttendanceIncidentConflictException(
                        "El rango horario " + candidate.getTimeRange().startTime() + "–"
                                + candidate.getTimeRange().endTime()
                                + " se solapa con otra novedad registrada en la fecha " + candidate.getIncidentDate() + "."
                );
            }
        }

        if (candidate.getUnit() == IncidentUnit.DAYS) {
            BigDecimal accumulatedDays = candidate.getQuantity();
            for (AttendanceIncident existing : activeOthers) {
                if (existing.getUnit() == IncidentUnit.DAYS) {
                    accumulatedDays = accumulatedDays.add(existing.getQuantity());
                }
            }
            if (accumulatedDays.compareTo(ONE_DAY) > 0) {
                throw new AttendanceIncidentConflictException(
                        "La suma de ausencias o permisos en días para la fecha " + candidate.getIncidentDate()
                                + " no puede exceder 1.00 día."
                );
            }
        }
    }
}
