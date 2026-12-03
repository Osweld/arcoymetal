package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

import java.util.UUID;

public class HolidayNotFoundException extends RuntimeException {
    public HolidayNotFoundException(UUID holidayId) {
        super("Día de asueto no encontrado con id: " + holidayId);
    }
}
