package com.arcoymetal.arcobackend.payroll.internal.domain.exception;

import java.util.UUID;

public class PayrollItemNotFoundException extends RuntimeException {

    public PayrollItemNotFoundException(UUID payrollRunId, UUID payrollItemId) {
        super("No se encontró la boleta " + payrollItemId + " dentro de la planilla " + payrollRunId);
    }
}
