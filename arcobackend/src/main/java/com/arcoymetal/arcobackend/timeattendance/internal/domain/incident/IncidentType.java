package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

public enum IncidentType {
    OVERTIME,
    HOLIDAY_OR_REST_DAY_WORK,
    UNJUSTIFIED_ABSENCE,
    TARDINESS,
    PAID_LEAVE,
    UNPAID_LEAVE,
    MEDICAL_INCAPACITY,
    VACATION;

    public boolean requiresTimeRange() {
        return this == OVERTIME || this == HOLIDAY_OR_REST_DAY_WORK;
    }
}
