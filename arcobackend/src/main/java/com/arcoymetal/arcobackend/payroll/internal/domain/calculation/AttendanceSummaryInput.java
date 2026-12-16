package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.util.Objects;

public record AttendanceSummaryInput(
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

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    public AttendanceSummaryInput {
        regularDaytimeOvertimeHours = nonNullNonNegative(regularDaytimeOvertimeHours, "regularDaytimeOvertimeHours");
        regularNighttimeOvertimeHours = nonNullNonNegative(regularNighttimeOvertimeHours, "regularNighttimeOvertimeHours");
        holidayOrdinaryDaytimeHours = nonNullNonNegative(holidayOrdinaryDaytimeHours, "holidayOrdinaryDaytimeHours");
        holidayOrdinaryNighttimeHours = nonNullNonNegative(holidayOrdinaryNighttimeHours, "holidayOrdinaryNighttimeHours");
        holidayDaytimeOvertimeHours = nonNullNonNegative(holidayDaytimeOvertimeHours, "holidayDaytimeOvertimeHours");
        holidayNighttimeOvertimeHours = nonNullNonNegative(holidayNighttimeOvertimeHours, "holidayNighttimeOvertimeHours");
        restDayOrdinaryDaytimeHours = nonNullNonNegative(restDayOrdinaryDaytimeHours, "restDayOrdinaryDaytimeHours");
        restDayOrdinaryNighttimeHours = nonNullNonNegative(restDayOrdinaryNighttimeHours, "restDayOrdinaryNighttimeHours");
        restDayDaytimeOvertimeHours = nonNullNonNegative(restDayDaytimeOvertimeHours, "restDayDaytimeOvertimeHours");
        restDayNighttimeOvertimeHours = nonNullNonNegative(restDayNighttimeOvertimeHours, "restDayNighttimeOvertimeHours");
        unjustifiedAbsenceDays = nonNullNonNegative(unjustifiedAbsenceDays, "unjustifiedAbsenceDays");
        tardinessMinutes = nonNullNonNegative(tardinessMinutes, "tardinessMinutes");
        paidLeaveHours = nonNullNonNegative(paidLeaveHours, "paidLeaveHours");
        paidLeaveDays = nonNullNonNegative(paidLeaveDays, "paidLeaveDays");
        unpaidLeaveHours = nonNullNonNegative(unpaidLeaveHours, "unpaidLeaveHours");
        unpaidLeaveDays = nonNullNonNegative(unpaidLeaveDays, "unpaidLeaveDays");
        medicalIncapacityDays = nonNullNonNegative(medicalIncapacityDays, "medicalIncapacityDays");
        vacationDays = nonNullNonNegative(vacationDays, "vacationDays");
    }

    public static AttendanceSummaryInput empty() {
        return new AttendanceSummaryInput(
                ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO,
                ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO
        );
    }

    private static BigDecimal nonNullNonNegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name + " cannot be null");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(name + " cannot be negative");
        }
        return value;
    }
}
