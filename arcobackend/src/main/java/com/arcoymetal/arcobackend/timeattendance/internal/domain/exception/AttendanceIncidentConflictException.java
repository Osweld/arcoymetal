package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

public class AttendanceIncidentConflictException extends RuntimeException {
    public AttendanceIncidentConflictException(String message) {
        super(message);
    }
}
