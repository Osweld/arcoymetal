package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

public class AttendanceIncidentAccessDeniedException extends RuntimeException {
    public AttendanceIncidentAccessDeniedException(String message) {
        super(message);
    }
}
