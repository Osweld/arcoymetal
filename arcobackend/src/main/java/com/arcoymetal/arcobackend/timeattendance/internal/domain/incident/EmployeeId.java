package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.util.Objects;
import java.util.UUID;

public record EmployeeId(UUID value) {

    public EmployeeId {
        Objects.requireNonNull(value, "El identificador del empleado es obligatorio.");
    }

    public static EmployeeId of(UUID value) {
        return new EmployeeId(value);
    }
}
