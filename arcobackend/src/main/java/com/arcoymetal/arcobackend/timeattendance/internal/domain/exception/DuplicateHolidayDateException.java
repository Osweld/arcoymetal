package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

import java.time.LocalDate;

public class DuplicateHolidayDateException extends RuntimeException {
    public DuplicateHolidayDateException(LocalDate date) {
        super("Ya existe un día de asueto registrado para la fecha " + date);
    }
}
