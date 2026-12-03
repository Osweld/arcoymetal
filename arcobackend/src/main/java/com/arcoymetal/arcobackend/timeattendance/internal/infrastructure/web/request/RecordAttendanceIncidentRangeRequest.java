package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request;

import java.time.LocalDate;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RecordAttendanceIncidentRangeRequest(
        @NotNull(message = "El empleado es obligatorio.")
        UUID employeeId,

        @NotNull(message = "La fecha de inicio es obligatoria.")
        LocalDate startDate,

        @NotNull(message = "La fecha de fin es obligatoria.")
        LocalDate endDate,

        @NotNull(message = "El tipo de novedad es obligatorio.")
        IncidentType incidentType,

        @Size(max = 100, message = "La referencia de constancia no puede exceder 100 caracteres.")
        String referenceDocument,

        @Size(max = 500, message = "Las observaciones no pueden exceder 500 caracteres.")
        String notes
) {
}
