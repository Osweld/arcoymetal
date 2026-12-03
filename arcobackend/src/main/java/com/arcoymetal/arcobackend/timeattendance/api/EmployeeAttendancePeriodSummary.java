package com.arcoymetal.arcobackend.timeattendance.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record EmployeeAttendancePeriodSummary(
        UUID employeeId,
        LocalDate fromDate,
        LocalDate toDate,
        BigDecimal regularDaytimeOvertimeHours,
        BigDecimal regularNighttimeOvertimeHours,
        BigDecimal holidayOrdinaryDaytimeHours,
        BigDecimal holidayOrdinaryNighttimeHours,
        BigDecimal holidayDaytimeOvertimeHours,
        BigDecimal holidayNighttimeOvertimeHours,
        BigDecimal restDayOrdinaryDaytimeHours,
        BigDecimal restDayOrdinaryNighttimeHours,
        BigDecimal restDayDaytimeOvertimeHours,
        BigDecimal restDayNighttimeOvertimeHours,
        BigDecimal unjustifiedAbsenceDays,
        BigDecimal tardinessMinutes,
        BigDecimal paidLeaveHours,
        BigDecimal paidLeaveDays,
        BigDecimal unpaidLeaveHours,
        BigDecimal unpaidLeaveDays,
        BigDecimal medicalIncapacityDays,
        BigDecimal vacationDays
) {
}
