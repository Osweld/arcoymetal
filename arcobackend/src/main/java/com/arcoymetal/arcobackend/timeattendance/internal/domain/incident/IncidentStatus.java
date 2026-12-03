package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

public enum IncidentStatus {
    PENDING,
    APPROVED,
    REJECTED,
    CANCELLED;

    public boolean isActiveForConflicts() {
        return this == PENDING || this == APPROVED;
    }
}
