package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

public class AttendanceIncidentLockedByPayrollException extends RuntimeException {
    public AttendanceIncidentLockedByPayrollException(String message) {
        super(message);
    }
}
