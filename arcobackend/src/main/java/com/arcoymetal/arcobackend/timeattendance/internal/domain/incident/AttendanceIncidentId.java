package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.util.Objects;
import java.util.UUID;

public record AttendanceIncidentId(UUID value) {

    public AttendanceIncidentId {
        Objects.requireNonNull(value, "El identificador de la novedad es obligatorio.");
    }

    public static AttendanceIncidentId generate() {
        return new AttendanceIncidentId(UUID.randomUUID());
    }

    public static AttendanceIncidentId of(UUID value) {
        return new AttendanceIncidentId(value);
    }
}
