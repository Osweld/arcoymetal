package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

import java.time.LocalDate;

public class HolidayInUseException extends RuntimeException {
    public HolidayInUseException(LocalDate date) {
        super("No se puede modificar la fecha ni eliminar el asueto del " + date
                + " porque existen novedades aprobadas o bloqueadas asociadas a esa fecha.");
    }
}
