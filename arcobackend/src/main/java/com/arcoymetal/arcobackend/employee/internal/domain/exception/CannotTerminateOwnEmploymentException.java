package com.arcoymetal.arcobackend.employee.internal.domain.exception;

public class CannotTerminateOwnEmploymentException extends RuntimeException {

    public CannotTerminateOwnEmploymentException() {
        super("No puedes dar de baja tu propio expediente laboral.");
    }
}
