package com.arcoymetal.arcobackend.payroll.internal.domain.exception;

import java.util.UUID;

public class PayrollAlreadyFinalizedException extends RuntimeException {

    public PayrollAlreadyFinalizedException(UUID payrollRunId) {
        super("La planilla " + payrollRunId + " ya fue finalizada y es inmutable.");
    }
}
