package com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday;

import java.util.Objects;
import java.util.UUID;

public record HolidayId(UUID value) {

    public HolidayId {
        Objects.requireNonNull(value, "El identificador del día de asueto es obligatorio.");
    }

    public static HolidayId generate() {
        return new HolidayId(UUID.randomUUID());
    }

    public static HolidayId of(UUID value) {
        return new HolidayId(value);
    }
}
