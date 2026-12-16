package com.arcoymetal.arcobackend.payroll.internal.domain.exception;

import java.time.LocalDate;

public class PayrollPeriodOverlapException extends RuntimeException {

    public PayrollPeriodOverlapException(LocalDate periodStart, LocalDate periodEnd) {
        super("Ya existe una planilla que se solapa con el rango " + periodStart + " a " + periodEnd + ".");
    }
}
