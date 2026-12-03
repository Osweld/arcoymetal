package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

public class InvalidAttendanceIncidentStateException extends RuntimeException {
    public InvalidAttendanceIncidentStateException(String message) {
        super(message);
    }
}
