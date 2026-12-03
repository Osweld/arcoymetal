package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

import java.time.LocalDate;

public class InvalidHolidayOrRestDayWorkDateException extends RuntimeException {
    public InvalidHolidayOrRestDayWorkDateException(LocalDate incidentDate) {
        super("La fecha " + incidentDate
                + " no corresponde a un día de asueto registrado ni a día de descanso semanal (domingo).");
    }
}
