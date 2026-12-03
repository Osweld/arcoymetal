package com.arcoymetal.arcobackend.timeattendance.internal.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentUnit;

public record RecordAttendanceIncidentCommand(
        UUID employeeId,
        LocalDate incidentDate,
        IncidentType incidentType,
        IncidentUnit unit,
        BigDecimal quantity,
        LocalTime startTime,
        LocalTime endTime,
        String referenceDocument,
        String notes,
        UUID actorUserId,
        boolean actorIsAdmin
) {
}
