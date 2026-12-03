package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AttendanceIncidentResponse(
        UUID id,
        UUID employeeId,
        String employeeFullName,
        String employeeDui,
        LocalDate incidentDate,
        String incidentType,
        String status,
        String unit,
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
