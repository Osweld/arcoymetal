package com.arcoymetal.arcobackend.employee.internal.domain.exception;

public class EmploymentChangeLockedByPayrollException extends RuntimeException {

    public EmploymentChangeLockedByPayrollException() {
        super("No se puede eliminar un cambio laboral que ya fue aplicado a una nómina cerrada.");
    }
}
