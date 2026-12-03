package com.arcoymetal.arcobackend.timeattendance.internal.application.command;

import java.time.LocalDate;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;

public record RecordAttendanceIncidentRangeCommand(
        UUID employeeId,
        LocalDate startDate,
        LocalDate endDate,
        IncidentType incidentType,
        String referenceDocument,
        String notes,
        UUID actorUserId,
        boolean actorIsAdmin
) {
}
