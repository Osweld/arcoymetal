package com.arcoymetal.arcobackend.timeattendance.internal.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentStatus;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentUnit;

public record AttendanceIncidentDetails(
        UUID id,
        UUID employeeId,
        String employeeFullName,
        String employeeDui,
        LocalDate incidentDate,
        IncidentType incidentType,
        IncidentStatus status,
        IncidentUnit unit,
        BigDecimal quantity,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal ordinaryDaytimeHours,
        BigDecimal ordinaryNighttimeHours,
        BigDecimal daytimeOvertimeHours,
        BigDecimal nighttimeOvertimeHours,
        boolean holiday,
        boolean weeklyRestDay,
        String referenceDocument,
        String notes,
        UUID recordedByUserId,
        UUID reviewedByUserId,
        Instant reviewedAt,
        String rejectionReason,
        String cancellationReason
) {
}
