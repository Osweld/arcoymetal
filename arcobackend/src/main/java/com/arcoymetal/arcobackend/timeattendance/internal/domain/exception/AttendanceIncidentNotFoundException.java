package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

import java.util.UUID;

public class AttendanceIncidentNotFoundException extends RuntimeException {
    public AttendanceIncidentNotFoundException(UUID incidentId) {
        super("Novedad de asistencia no encontrada con id: " + incidentId);
    }
}
