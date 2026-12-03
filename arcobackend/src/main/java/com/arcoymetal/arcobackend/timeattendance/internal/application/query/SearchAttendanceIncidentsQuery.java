package com.arcoymetal.arcobackend.timeattendance.internal.application.query;

import java.time.LocalDate;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentStatus;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;

public record SearchAttendanceIncidentsQuery(
        UUID employeeId,
        LocalDate fromDate,
        LocalDate toDate,
        IncidentType incidentType,
        IncidentStatus status,
        int page,
        int size
) {
    public SearchAttendanceIncidentsQuery {
        page = Math.max(page, 0);
        size = size <= 0 ? 20 : Math.min(size, 100);
    }
}
