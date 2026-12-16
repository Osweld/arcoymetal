package com.arcoymetal.arcobackend.payroll.internal.domain.exception;

import java.util.UUID;

public class PayrollRunNotFoundException extends RuntimeException {

    public PayrollRunNotFoundException(UUID payrollRunId) {
        super("No se encontró la planilla con ID: " + payrollRunId);
    }
}
