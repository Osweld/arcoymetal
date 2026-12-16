package com.arcoymetal.arcobackend.payroll.internal.domain.exception;

import java.time.LocalDate;

public class SalaryAdvanceLockedByPayrollException extends RuntimeException {

    public SalaryAdvanceLockedByPayrollException(LocalDate advanceDate) {
        super("No se puede registrar un adelanto salarial en la fecha " + advanceDate
                + " porque pertenece a una planilla ya finalizada.");
    }
}
