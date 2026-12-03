package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentUnit;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RecordAttendanceIncidentRequest(
        @NotNull(message = "El empleado es obligatorio.")
        UUID employeeId,

        @NotNull(message = "La fecha de la novedad es obligatoria.")
        LocalDate incidentDate,

        @NotNull(message = "El tipo de novedad es obligatorio.")
        IncidentType incidentType,

        IncidentUnit unit,

        BigDecimal quantity,

        LocalTime startTime,

        LocalTime endTime,

        @Size(max = 100, message = "La referencia de constancia no puede exceder 100 caracteres.")
        String referenceDocument,

        @Size(max = 500, message = "Las observaciones no pueden exceder 500 caracteres.")
        String notes
) {
}
