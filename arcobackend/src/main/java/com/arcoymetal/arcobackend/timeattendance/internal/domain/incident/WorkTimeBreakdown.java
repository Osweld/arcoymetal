package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record WorkTimeBreakdown(
        BigDecimal totalHours,
        BigDecimal ordinaryDaytimeHours,
        BigDecimal ordinaryNighttimeHours,
        BigDecimal daytimeOvertimeHours,
        BigDecimal nighttimeOvertimeHours,
        boolean holiday,
        boolean weeklyRestDay
) {

    public static final BigDecimal ZERO = new BigDecimal("0.00");

    public WorkTimeBreakdown {
        totalHours = normalizeHours(totalHours, "totalHours");
        ordinaryDaytimeHours = normalizeHours(ordinaryDaytimeHours, "ordinaryDaytimeHours");
        ordinaryNighttimeHours = normalizeHours(ordinaryNighttimeHours, "ordinaryNighttimeHours");
        daytimeOvertimeHours = normalizeHours(daytimeOvertimeHours, "daytimeOvertimeHours");
        nighttimeOvertimeHours = normalizeHours(nighttimeOvertimeHours, "nighttimeOvertimeHours");
    }

    public static WorkTimeBreakdown none(boolean holiday, boolean weeklyRestDay) {
        return new WorkTimeBreakdown(ZERO, ZERO, ZERO, ZERO, ZERO, holiday, weeklyRestDay);
    }

    private static BigDecimal normalizeHours(BigDecimal value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " no puede ser nulo.");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " no puede ser negativo.");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
