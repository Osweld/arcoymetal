package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.util.Objects;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;

public record PayrollCalculationPolicy(
        int standardMonthDays,
        int standardDayHours,
        BigDecimal regularDaytimeOvertimeMultiplier,
        BigDecimal regularNighttimeOvertimeMultiplier,
        BigDecimal holidayOrdinaryDaytimeMultiplier,
        BigDecimal holidayOrdinaryNighttimeMultiplier,
        BigDecimal holidayDaytimeOvertimeMultiplier,
        BigDecimal holidayNighttimeOvertimeMultiplier,
        BigDecimal restDayOrdinaryDaytimeMultiplier,
        BigDecimal restDayOrdinaryNighttimeMultiplier,
        BigDecimal restDayDaytimeOvertimeMultiplier,
        BigDecimal restDayNighttimeOvertimeMultiplier,
        BigDecimal vacationSurchargeRate,
        int medicalIncapacityEmployerDays,
        BigDecimal medicalIncapacityEmployerDiscountRate,
        BigDecimal isssEmployeeRate,
        BigDecimal isssEmployerRate,
        BigDecimal isssMonthlyCap,
        BigDecimal isssBiweeklyCap,
        BigDecimal afpEmployeeRate,
        BigDecimal afpEmployerRate,
        BigDecimal contractorIsrRate,
        boolean applyStatutoryDeductionsToInterns,
        ElSalvadorTaxTables taxTables
) {

    public PayrollCalculationPolicy {
        if (standardMonthDays <= 0) {
            throw new IllegalArgumentException("standardMonthDays must be positive");
        }
        if (standardDayHours <= 0) {
            throw new IllegalArgumentException("standardDayHours must be positive");
        }
        if (medicalIncapacityEmployerDays < 0) {
            throw new IllegalArgumentException("medicalIncapacityEmployerDays cannot be negative");
        }
        Objects.requireNonNull(regularDaytimeOvertimeMultiplier, "regularDaytimeOvertimeMultiplier cannot be null");
        Objects.requireNonNull(regularNighttimeOvertimeMultiplier, "regularNighttimeOvertimeMultiplier cannot be null");
        Objects.requireNonNull(holidayOrdinaryDaytimeMultiplier, "holidayOrdinaryDaytimeMultiplier cannot be null");
        Objects.requireNonNull(holidayOrdinaryNighttimeMultiplier, "holidayOrdinaryNighttimeMultiplier cannot be null");
        Objects.requireNonNull(holidayDaytimeOvertimeMultiplier, "holidayDaytimeOvertimeMultiplier cannot be null");
        Objects.requireNonNull(holidayNighttimeOvertimeMultiplier, "holidayNighttimeOvertimeMultiplier cannot be null");
        Objects.requireNonNull(restDayOrdinaryDaytimeMultiplier, "restDayOrdinaryDaytimeMultiplier cannot be null");
        Objects.requireNonNull(restDayOrdinaryNighttimeMultiplier, "restDayOrdinaryNighttimeMultiplier cannot be null");
        Objects.requireNonNull(restDayDaytimeOvertimeMultiplier, "restDayDaytimeOvertimeMultiplier cannot be null");
        Objects.requireNonNull(restDayNighttimeOvertimeMultiplier, "restDayNighttimeOvertimeMultiplier cannot be null");
        Objects.requireNonNull(vacationSurchargeRate, "vacationSurchargeRate cannot be null");
        Objects.requireNonNull(medicalIncapacityEmployerDiscountRate, "medicalIncapacityEmployerDiscountRate cannot be null");
        Objects.requireNonNull(isssEmployeeRate, "isssEmployeeRate cannot be null");
        Objects.requireNonNull(isssEmployerRate, "isssEmployerRate cannot be null");
        Objects.requireNonNull(isssMonthlyCap, "isssMonthlyCap cannot be null");
        Objects.requireNonNull(isssBiweeklyCap, "isssBiweeklyCap cannot be null");
        Objects.requireNonNull(afpEmployeeRate, "afpEmployeeRate cannot be null");
        Objects.requireNonNull(afpEmployerRate, "afpEmployerRate cannot be null");
        Objects.requireNonNull(contractorIsrRate, "contractorIsrRate cannot be null");
        Objects.requireNonNull(taxTables, "taxTables cannot be null");
    }

    public static PayrollCalculationPolicy elSalvadorDefault() {
        return new PayrollCalculationPolicy(
                30,
                8,
                new BigDecimal("2.00"),
                new BigDecimal("2.50"),
                new BigDecimal("2.00"),
                new BigDecimal("2.50"),
                new BigDecimal("4.00"),
                new BigDecimal("5.00"),
                new BigDecimal("1.50"),
                new BigDecimal("1.875"),
                new BigDecimal("3.00"),
                new BigDecimal("3.75"),
                new BigDecimal("0.30"),
                3,
                new BigDecimal("0.25"),
                new BigDecimal("0.03"),
                new BigDecimal("0.075"),
                new BigDecimal("1000.00"),
                new BigDecimal("500.00"),
                new BigDecimal("0.0725"),
                new BigDecimal("0.0875"),
                new BigDecimal("0.10"),
                false,
                ElSalvadorTaxTables.elSalvadorDefault()
        );
    }

    public BigDecimal isssCapFor(PayrollFrequency frequency) {
        return frequency == PayrollFrequency.MONTHLY ? isssMonthlyCap : isssBiweeklyCap;
    }
}
