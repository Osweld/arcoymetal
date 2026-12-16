package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollConceptCode;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineType;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollUnit;

/**
 * Pure domain calculation engine for El Salvador payroll rules.
 */
public final class PayrollCalculationEngine {

    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal TWO = new BigDecimal("2");
    private static final BigDecimal SIXTY = new BigDecimal("60");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final int INTERMEDIATE_SCALE = 6;

    private final PayrollCalculationPolicy policy;

    public PayrollCalculationEngine(PayrollCalculationPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "policy cannot be null");
    }

    public static PayrollCalculationEngine elSalvadorDefault() {
        return new PayrollCalculationEngine(PayrollCalculationPolicy.elSalvadorDefault());
    }

    public PayrollItem calculateEmployeeItem(
            LocalDate periodStart,
            LocalDate periodEnd,
            PayrollFrequency frequency,
            EmployeePayrollCalculationInput input
    ) {
        return calculateEmployeeItemWithAdvances(periodStart, periodEnd, frequency, input).item();
    }

    public EmployeePayrollCalculationResult calculateEmployeeItemWithAdvances(
            LocalDate periodStart,
            LocalDate periodEnd,
            PayrollFrequency frequency,
            EmployeePayrollCalculationInput input
    ) {
        Objects.requireNonNull(periodStart, "periodStart cannot be null");
        Objects.requireNonNull(periodEnd, "periodEnd cannot be null");
        Objects.requireNonNull(frequency, "frequency cannot be null");
        Objects.requireNonNull(input, "input cannot be null");
        if (periodStart.isAfter(periodEnd)) {
            throw new IllegalArgumentException("periodStart cannot be after periodEnd");
        }

        int periodTotalDays = (int) ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
        List<PayrollLineItem> lines = new ArrayList<>();
        int lineOrder = 1;

        BigDecimal grossEarnings = ZERO;
        int totalCoveredDays = 0;

        boolean multipleTranches = input.tranches().size() > 1;
        for (CompensationTrancheInput tranche : input.tranches()) {
            BigDecimal nominalPeriodSalary = frequency == PayrollFrequency.BIWEEKLY
                    ? tranche.baseSalary().divide(TWO, INTERMEDIATE_SCALE, RoundingMode.HALF_UP)
                    : tranche.baseSalary();

            BigDecimal earnedBase;
            if (tranche.coveredDays() == periodTotalDays && !multipleTranches) {
                earnedBase = nominalPeriodSalary.setScale(2, RoundingMode.HALF_UP);
            } else {
                earnedBase = nominalPeriodSalary
                        .multiply(BigDecimal.valueOf(tranche.coveredDays()))
                        .divide(BigDecimal.valueOf(periodTotalDays), 2, RoundingMode.HALF_UP);
            }

            String description = (multipleTranches || tranche.coveredDays() < periodTotalDays)
                    ? "Salario base prorrateado (" + tranche.trancheStart() + " a " + tranche.trancheEnd() + ")"
                    : "Salario base ordinario";

            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.EARNING,
                    PayrollConceptCode.BASE_SALARY,
                    description,
                    BigDecimal.valueOf(tranche.coveredDays()),
                    PayrollUnit.DAYS,
                    earnedBase
            ));
            grossEarnings = grossEarnings.add(earnedBase);
            totalCoveredDays += tranche.coveredDays();
        }

        CompensationTrancheInput referenceTranche = input.tranches().getLast();
        BigDecimal dailyRate = referenceTranche.baseSalary()
                .divide(BigDecimal.valueOf(policy.standardMonthDays()), INTERMEDIATE_SCALE, RoundingMode.HALF_UP);
        BigDecimal hourlyRate = dailyRate
                .divide(BigDecimal.valueOf(policy.standardDayHours()), INTERMEDIATE_SCALE, RoundingMode.HALF_UP);

        AttendanceSummaryInput att = input.attendance();

        // Operational earnings (overtime, holiday work, rest day work, vacation surcharge)
        grossEarnings = addHoursEarning(
                lines, lineOrder, att.regularDaytimeOvertimeHours(), hourlyRate,
                policy.regularDaytimeOvertimeMultiplier(), PayrollConceptCode.OT_DAYTIME,
                "Horas extra diurnas", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.regularNighttimeOvertimeHours(), hourlyRate,
                policy.regularNighttimeOvertimeMultiplier(), PayrollConceptCode.OT_NIGHTTIME,
                "Horas extra nocturnas", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.holidayOrdinaryDaytimeHours(), hourlyRate,
                policy.holidayOrdinaryDaytimeMultiplier(), PayrollConceptCode.HOLIDAY_ORD_DAY,
                "Trabajo en asueto (horas ordinarias diurnas)", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.holidayOrdinaryNighttimeHours(), hourlyRate,
                policy.holidayOrdinaryNighttimeMultiplier(), PayrollConceptCode.HOLIDAY_ORD_NIGHT,
                "Trabajo en asueto (horas ordinarias nocturnas)", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.holidayDaytimeOvertimeHours(), hourlyRate,
                policy.holidayDaytimeOvertimeMultiplier(), PayrollConceptCode.HOLIDAY_OT_DAY,
                "Horas extra diurnas en asueto", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.holidayNighttimeOvertimeHours(), hourlyRate,
                policy.holidayNighttimeOvertimeMultiplier(), PayrollConceptCode.HOLIDAY_OT_NIGHT,
                "Horas extra nocturnas en asueto", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.restDayOrdinaryDaytimeHours(), hourlyRate,
                policy.restDayOrdinaryDaytimeMultiplier(), PayrollConceptCode.REST_DAY_ORD_DAY,
                "Trabajo en descanso semanal (horas ordinarias diurnas)", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.restDayOrdinaryNighttimeHours(), hourlyRate,
                policy.restDayOrdinaryNighttimeMultiplier(), PayrollConceptCode.REST_DAY_ORD_NIGHT,
                "Trabajo en descanso semanal (horas ordinarias nocturnas)", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.restDayDaytimeOvertimeHours(), hourlyRate,
                policy.restDayDaytimeOvertimeMultiplier(), PayrollConceptCode.REST_DAY_OT_DAY,
                "Horas extra diurnas en descanso semanal", grossEarnings
        );
        lineOrder = lines.size() + 1;

        grossEarnings = addHoursEarning(
                lines, lineOrder, att.restDayNighttimeOvertimeHours(), hourlyRate,
                policy.restDayNighttimeOvertimeMultiplier(), PayrollConceptCode.REST_DAY_OT_NIGHT,
                "Horas extra nocturnas en descanso semanal", grossEarnings
        );
        lineOrder = lines.size() + 1;

        if (isPositive(att.vacationDays())) {
            BigDecimal vacationSurcharge = att.vacationDays()
                    .multiply(dailyRate)
                    .multiply(policy.vacationSurchargeRate())
                    .setScale(2, RoundingMode.HALF_UP);
            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.EARNING,
                    PayrollConceptCode.VACATION_SURCHARGE,
                    "Recargo legal por vacaciones (30%)",
                    att.vacationDays(),
                    PayrollUnit.DAYS,
                    vacationSurcharge
            ));
            grossEarnings = grossEarnings.add(vacationSurcharge);
        }

        // Operational deductions from attendance
        BigDecimal attendanceDeductions = ZERO;

        if (isPositive(att.unjustifiedAbsenceDays())) {
            BigDecimal absenceDiscount = att.unjustifiedAbsenceDays()
                    .multiply(dailyRate)
                    .setScale(2, RoundingMode.HALF_UP);
            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.DEDUCTION,
                    PayrollConceptCode.UNJUSTIFIED_ABSENCE,
                    "Descuento por ausencias injustificadas",
                    att.unjustifiedAbsenceDays(),
                    PayrollUnit.DAYS,
                    absenceDiscount
            ));
            attendanceDeductions = attendanceDeductions.add(absenceDiscount);
        }

        if (isPositive(att.tardinessMinutes())) {
            BigDecimal tardinessDiscount = att.tardinessMinutes()
                    .divide(SIXTY, INTERMEDIATE_SCALE, RoundingMode.HALF_UP)
                    .multiply(hourlyRate)
                    .setScale(2, RoundingMode.HALF_UP);
            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.DEDUCTION,
                    PayrollConceptCode.TARDINESS,
                    "Descuento por tardanzas",
                    att.tardinessMinutes(),
                    PayrollUnit.MINUTES,
                    tardinessDiscount
            ));
            attendanceDeductions = attendanceDeductions.add(tardinessDiscount);
        }

        if (isPositive(att.unpaidLeaveDays())) {
            BigDecimal unpaidDaysDiscount = att.unpaidLeaveDays()
                    .multiply(dailyRate)
                    .setScale(2, RoundingMode.HALF_UP);
            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.DEDUCTION,
                    PayrollConceptCode.UNPAID_LEAVE,
                    "Permiso sin goce de sueldo (días)",
                    att.unpaidLeaveDays(),
                    PayrollUnit.DAYS,
                    unpaidDaysDiscount
            ));
            attendanceDeductions = attendanceDeductions.add(unpaidDaysDiscount);
        }

        if (isPositive(att.unpaidLeaveHours())) {
            BigDecimal unpaidHoursDiscount = att.unpaidLeaveHours()
                    .multiply(hourlyRate)
                    .setScale(2, RoundingMode.HALF_UP);
            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.DEDUCTION,
                    PayrollConceptCode.UNPAID_LEAVE,
                    "Permiso sin goce de sueldo (horas)",
                    att.unpaidLeaveHours(),
                    PayrollUnit.HOURS,
                    unpaidHoursDiscount
            ));
            attendanceDeductions = attendanceDeductions.add(unpaidHoursDiscount);
        }

        if (isPositive(att.medicalIncapacityDays())) {
            BigDecimal employerDaysCap = BigDecimal.valueOf(policy.medicalIncapacityEmployerDays());
            BigDecimal days1to3 = att.medicalIncapacityDays().min(employerDaysCap);
            BigDecimal days4Plus = att.medicalIncapacityDays().subtract(days1to3);

            if (isPositive(days1to3)) {
                BigDecimal discount25 = days1to3
                        .multiply(dailyRate)
                        .multiply(policy.medicalIncapacityEmployerDiscountRate())
                        .setScale(2, RoundingMode.HALF_UP);
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.DEDUCTION,
                        PayrollConceptCode.MEDICAL_INCAPACITY_DAYS_1_3,
                        "Incapacidad médica días 1-3 (patrono cubre 75%, ajuste 25%)",
                        days1to3,
                        PayrollUnit.DAYS,
                        discount25
                ));
                attendanceDeductions = attendanceDeductions.add(discount25);
            }

            if (isPositive(days4Plus)) {
                BigDecimal discount100 = days4Plus
                        .multiply(dailyRate)
                        .setScale(2, RoundingMode.HALF_UP);
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.DEDUCTION,
                        PayrollConceptCode.MEDICAL_INCAPACITY_ISSS,
                        "Incapacidad médica día 4+ (subsidio a cargo del ISSS)",
                        days4Plus,
                        PayrollUnit.DAYS,
                        discount100
                ));
                attendanceDeductions = attendanceDeductions.add(discount100);
            }
        }

        // Paid leave informational lines
        if (isPositive(att.paidLeaveDays())) {
            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.INFO,
                    PayrollConceptCode.PAID_LEAVE_INFO,
                    "Permiso con goce de sueldo (días)",
                    att.paidLeaveDays(),
                    PayrollUnit.DAYS,
                    ZERO
            ));
        }
        if (isPositive(att.paidLeaveHours())) {
            lines.add(PayrollLineItem.create(
                    lineOrder++,
                    PayrollLineType.INFO,
                    PayrollConceptCode.PAID_LEAVE_INFO,
                    "Permiso con goce de sueldo (horas)",
                    att.paidLeaveHours(),
                    PayrollUnit.HOURS,
                    ZERO
            ));
        }

        // Statutory deductions & withholdings by contract type
        BigDecimal taxableBase = grossEarnings.subtract(attendanceDeductions).max(ZERO);
        BigDecimal isssEmployee = ZERO;
        BigDecimal afpEmployee = ZERO;
        BigDecimal isrWithholding = ZERO;
        BigDecimal employerContributions = ZERO;

        String contractType = referenceTranche.contractType();
        if (isPayrollContract(contractType)) {
            BigDecimal isssBase = taxableBase.min(policy.isssCapFor(frequency));
            isssEmployee = isssBase.multiply(policy.isssEmployeeRate()).setScale(2, RoundingMode.HALF_UP);
            afpEmployee = taxableBase.multiply(policy.afpEmployeeRate()).setScale(2, RoundingMode.HALF_UP);

            BigDecimal isrBase = taxableBase.subtract(isssEmployee).subtract(afpEmployee).max(ZERO);
            isrWithholding = policy.taxTables().calculateIsr(isrBase, frequency);

            if (isPositive(isssEmployee)) {
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.DEDUCTION,
                        PayrollConceptCode.ISSS_EMPLOYEE,
                        "Cotización laboral ISSS (3.00%)",
                        policy.isssEmployeeRate().multiply(ONE_HUNDRED),
                        PayrollUnit.PERCENT,
                        isssEmployee
                ));
            }
            if (isPositive(afpEmployee)) {
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.DEDUCTION,
                        PayrollConceptCode.AFP_EMPLOYEE,
                        "Cotización laboral AFP / Pensión (7.25%)",
                        policy.afpEmployeeRate().multiply(ONE_HUNDRED),
                        PayrollUnit.PERCENT,
                        afpEmployee
                ));
            }
            if (isPositive(isrWithholding)) {
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.DEDUCTION,
                        PayrollConceptCode.ISR_WITHHOLDING,
                        "Retención de ISR (tabla progresiva El Salvador)",
                        BigDecimal.ONE,
                        PayrollUnit.FIXED,
                        isrWithholding
                ));
            }

            BigDecimal isssEmployer = isssBase.multiply(policy.isssEmployerRate()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal afpEmployer = taxableBase.multiply(policy.afpEmployerRate()).setScale(2, RoundingMode.HALF_UP);
            employerContributions = isssEmployer.add(afpEmployer);

            if (isPositive(isssEmployer)) {
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.EMPLOYER_CONTRIBUTION,
                        PayrollConceptCode.ISSS_EMPLOYER,
                        "Aporte patronal ISSS (7.50%)",
                        policy.isssEmployerRate().multiply(ONE_HUNDRED),
                        PayrollUnit.PERCENT,
                        isssEmployer
                ));
            }
            if (isPositive(afpEmployer)) {
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.EMPLOYER_CONTRIBUTION,
                        PayrollConceptCode.AFP_EMPLOYER,
                        "Aporte patronal AFP / Pensión (8.75%)",
                        policy.afpEmployerRate().multiply(ONE_HUNDRED),
                        PayrollUnit.PERCENT,
                        afpEmployer
                ));
            }
        } else if (isContractorContract(contractType)) {
            isrWithholding = taxableBase.multiply(policy.contractorIsrRate()).setScale(2, RoundingMode.HALF_UP);
            if (isPositive(isrWithholding)) {
                lines.add(PayrollLineItem.create(
                        lineOrder++,
                        PayrollLineType.DEDUCTION,
                        PayrollConceptCode.ISR_PROFESSIONAL_SERVICES,
                        "Retención fija ISR servicios profesionales (10.00%)",
                        policy.contractorIsrRate().multiply(ONE_HUNDRED),
                        PayrollUnit.PERCENT,
                        isrWithholding
                ));
            }
        }

        BigDecimal deductionsBeforeAdvances = attendanceDeductions
                .add(isssEmployee)
                .add(afpEmployee)
                .add(isrWithholding)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal remainingNet = grossEarnings.subtract(deductionsBeforeAdvances).max(ZERO);
        BigDecimal salaryAdvanceDeductions = ZERO;
        Map<UUID, BigDecimal> appliedAdvanceAmounts = new LinkedHashMap<>();

        if (!input.salaryAdvances().isEmpty()) {
            List<SalaryAdvanceInput> sortedAdvances = input.salaryAdvances().stream()
                    .sorted(Comparator.comparing(SalaryAdvanceInput::advanceDate))
                    .toList();

            for (SalaryAdvanceInput advance : sortedAdvances) {
                BigDecimal requested = advance.amount().setScale(2, RoundingMode.HALF_UP);
                BigDecimal discounted = requested.min(remainingNet).setScale(2, RoundingMode.HALF_UP);

                if (isPositive(discounted)) {
                    String noteSuffix = (advance.notes() != null && !advance.notes().isBlank())
                            ? " — " + advance.notes().trim()
                            : "";
                    String description;
                    if (discounted.compareTo(requested) < 0) {
                        description = "Adelanto salarial (" + advance.advanceDate()
                                + ") — parcial $" + discounted + " de $" + requested
                                + " por límite de líquido disponible" + noteSuffix;
                    } else {
                        description = "Adelanto salarial (" + advance.advanceDate() + ")" + noteSuffix;
                    }
                    if (description.length() > 255) {
                        description = description.substring(0, 255);
                    }

                    lines.add(PayrollLineItem.create(
                            lineOrder++,
                            PayrollLineType.DEDUCTION,
                            PayrollConceptCode.SALARY_ADVANCE,
                            description,
                            BigDecimal.ONE,
                            PayrollUnit.FIXED,
                            discounted
                    ));
                    salaryAdvanceDeductions = salaryAdvanceDeductions.add(discounted);
                    remainingNet = remainingNet.subtract(discounted);
                    appliedAdvanceAmounts.put(advance.advanceId(), discounted);
                } else {
                    String description = "Adelanto salarial (" + advance.advanceDate()
                            + ") — sin líquido disponible para descontar ($" + requested + ")";
                    lines.add(PayrollLineItem.create(
                            lineOrder++,
                            PayrollLineType.INFO,
                            PayrollConceptCode.SALARY_ADVANCE,
                            description,
                            BigDecimal.ONE,
                            PayrollUnit.FIXED,
                            ZERO
                    ));
                }
            }
        }

        BigDecimal totalDeductions = deductionsBeforeAdvances
                .add(salaryAdvanceDeductions)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal netPay = grossEarnings.subtract(totalDeductions).max(ZERO).setScale(2, RoundingMode.HALF_UP);

        PayrollItem item = PayrollItem.create(
                input.employeeId(),
                input.fullName(),
                input.dui(),
                input.nit(),
                input.isss(),
                input.nup(),
                input.pensionFundInstitution(),
                contractType,
                referenceTranche.jobTitle(),
                referenceTranche.baseSalary(),
                totalCoveredDays,
                grossEarnings.setScale(2, RoundingMode.HALF_UP),
                attendanceDeductions.setScale(2, RoundingMode.HALF_UP),
                isssEmployee,
                afpEmployee,
                isrWithholding,
                totalDeductions,
                netPay,
                employerContributions.setScale(2, RoundingMode.HALF_UP),
                lines
        );

        return new EmployeePayrollCalculationResult(item, appliedAdvanceAmounts);
    }

    private BigDecimal addHoursEarning(
            List<PayrollLineItem> lines,
            int lineOrder,
            BigDecimal hours,
            BigDecimal hourlyRate,
            BigDecimal multiplier,
            PayrollConceptCode conceptCode,
            String description,
            BigDecimal currentGross
    ) {
        if (!isPositive(hours)) {
            return currentGross;
        }
        BigDecimal amount = hours.multiply(hourlyRate)
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
        lines.add(PayrollLineItem.create(
                lineOrder,
                PayrollLineType.EARNING,
                conceptCode,
                description,
                hours,
                PayrollUnit.HOURS,
                amount
        ));
        return currentGross.add(amount);
    }

    private boolean isPayrollContract(String contractType) {
        if ("INTERN".equals(contractType)) {
            return policy.applyStatutoryDeductionsToInterns();
        }
        return "FULL_TIME".equals(contractType)
                || "PART_TIME".equals(contractType)
                || "TEMPORARY".equals(contractType);
    }

    private boolean isContractorContract(String contractType) {
        return "CONTRACTOR".equals(contractType);
    }

    private static boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }
}
