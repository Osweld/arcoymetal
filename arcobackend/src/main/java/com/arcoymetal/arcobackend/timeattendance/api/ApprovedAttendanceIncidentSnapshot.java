package com.arcoymetal.arcobackend.timeattendance.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ApprovedAttendanceIncidentSnapshot(
        UUID incidentId,
        UUID employeeId,
        LocalDate incidentDate,
        String incidentType,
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
        String referenceDocument
) {
}
