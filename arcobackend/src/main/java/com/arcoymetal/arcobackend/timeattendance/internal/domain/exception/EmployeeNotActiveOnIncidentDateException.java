package com.arcoymetal.arcobackend.timeattendance.internal.domain.exception;

import java.time.LocalDate;
import java.util.UUID;

public class EmployeeNotActiveOnIncidentDateException extends RuntimeException {
    public EmployeeNotActiveOnIncidentDateException(UUID employeeId, LocalDate incidentDate) {
        super("El empleado " + employeeId + " no tiene un periodo laboral vigente en la fecha " + incidentDate);
    }
}
