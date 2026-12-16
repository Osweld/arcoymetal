package com.arcoymetal.arcobackend.payroll.internal.domain.run;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class PayrollItem {

    public static final BigDecimal ZERO = new BigDecimal("0.00");

    private final PayrollItemId id;
    private final UUID employeeId;
    private final String employeeFullName;
    private final String employeeDui;
    private final String employeeNit;
    private final String employeeIsss;
    private final String employeeNup;
    private final String pensionFundInstitution;
    private final String contractType;
    private final String jobTitle;
    private final BigDecimal referenceBaseSalary;
    private final int coveredDays;
    private final BigDecimal grossEarnings;
    private final BigDecimal attendanceDeductions;
    private final BigDecimal isssEmployee;
    private final BigDecimal afpEmployee;
    private final BigDecimal isrWithholding;
    private final BigDecimal totalDeductions;
    private final BigDecimal netPay;
    private final BigDecimal employerContributions;
    private final List<PayrollLineItem> lineItems;

    private PayrollItem(
            PayrollItemId id,
            UUID employeeId,
            String employeeFullName,
            String employeeDui,
            String employeeNit,
            String employeeIsss,
            String employeeNup,
            String pensionFundInstitution,
            String contractType,
            String jobTitle,
            BigDecimal referenceBaseSalary,
            int coveredDays,
            BigDecimal grossEarnings,
            BigDecimal attendanceDeductions,
            BigDecimal isssEmployee,
            BigDecimal afpEmployee,
            BigDecimal isrWithholding,
            BigDecimal totalDeductions,
            BigDecimal netPay,
            BigDecimal employerContributions,
            List<PayrollLineItem> lineItems
    ) {
        this.id = Objects.requireNonNull(id, "PayrollItem id cannot be null");
        this.employeeId = Objects.requireNonNull(employeeId, "employeeId cannot be null");
        if (employeeFullName == null || employeeFullName.isBlank()) {
            throw new IllegalArgumentException("employeeFullName cannot be blank");
        }
        this.employeeFullName = employeeFullName.trim();
        this.employeeDui = employeeDui;
        this.employeeNit = employeeNit;
        this.employeeIsss = employeeIsss;
        this.employeeNup = employeeNup;
        this.pensionFundInstitution = pensionFundInstitution;
        if (contractType == null || contractType.isBlank()) {
            throw new IllegalArgumentException("contractType cannot be blank");
        }
        this.contractType = contractType.trim();
        if (jobTitle == null || jobTitle.isBlank()) {
            throw new IllegalArgumentException("jobTitle cannot be blank");
        }
        this.jobTitle = jobTitle.trim();
        this.referenceBaseSalary = requireNonNegativeMoney(referenceBaseSalary, "referenceBaseSalary");
        if (coveredDays <= 0) {
            throw new IllegalArgumentException("coveredDays must be positive");
        }
        this.coveredDays = coveredDays;
        this.grossEarnings = requireNonNegativeMoney(grossEarnings, "grossEarnings");
        this.attendanceDeductions = requireNonNegativeMoney(attendanceDeductions, "attendanceDeductions");
        this.isssEmployee = requireNonNegativeMoney(isssEmployee, "isssEmployee");
        this.afpEmployee = requireNonNegativeMoney(afpEmployee, "afpEmployee");
        this.isrWithholding = requireNonNegativeMoney(isrWithholding, "isrWithholding");
        this.totalDeductions = requireNonNegativeMoney(totalDeductions, "totalDeductions");
        this.netPay = requireNonNegativeMoney(netPay, "netPay");
        this.employerContributions = requireNonNegativeMoney(employerContributions, "employerContributions");
        Objects.requireNonNull(lineItems, "lineItems cannot be null");
        this.lineItems = List.copyOf(lineItems);
    }

    public static PayrollItem create(
            UUID employeeId,
            String employeeFullName,
            String employeeDui,
            String employeeNit,
            String employeeIsss,
            String employeeNup,
            String pensionFundInstitution,
            String contractType,
            String jobTitle,
            BigDecimal referenceBaseSalary,
            int coveredDays,
            BigDecimal grossEarnings,
            BigDecimal attendanceDeductions,
            BigDecimal isssEmployee,
            BigDecimal afpEmployee,
            BigDecimal isrWithholding,
            BigDecimal totalDeductions,
            BigDecimal netPay,
            BigDecimal employerContributions,
            List<PayrollLineItem> lineItems
    ) {
        return new PayrollItem(
                PayrollItemId.generate(),
                employeeId,
                employeeFullName,
                employeeDui,
                employeeNit,
                employeeIsss,
                employeeNup,
                pensionFundInstitution,
                contractType,
                jobTitle,
                referenceBaseSalary,
                coveredDays,
                grossEarnings,
                attendanceDeductions,
                isssEmployee,
                afpEmployee,
                isrWithholding,
                totalDeductions,
                netPay,
                employerContributions,
                lineItems
        );
    }

    public static PayrollItem reconstitute(
            PayrollItemId id,
            UUID employeeId,
            String employeeFullName,
            String employeeDui,
            String employeeNit,
            String employeeIsss,
            String employeeNup,
            String pensionFundInstitution,
            String contractType,
            String jobTitle,
            BigDecimal referenceBaseSalary,
            int coveredDays,
            BigDecimal grossEarnings,
            BigDecimal attendanceDeductions,
            BigDecimal isssEmployee,
            BigDecimal afpEmployee,
            BigDecimal isrWithholding,
            BigDecimal totalDeductions,
            BigDecimal netPay,
            BigDecimal employerContributions,
            List<PayrollLineItem> lineItems
    ) {
        return new PayrollItem(
                id,
                employeeId,
                employeeFullName,
                employeeDui,
                employeeNit,
                employeeIsss,
                employeeNup,
                pensionFundInstitution,
                contractType,
                jobTitle,
                referenceBaseSalary,
                coveredDays,
                grossEarnings,
                attendanceDeductions,
                isssEmployee,
                afpEmployee,
                isrWithholding,
                totalDeductions,
                netPay,
                employerContributions,
                lineItems
        );
    }

    private static BigDecimal requireNonNegativeMoney(BigDecimal value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " cannot be null");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public PayrollItemId getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeFullName() {
        return employeeFullName;
    }

    public String getEmployeeDui() {
        return employeeDui;
    }

    public String getEmployeeNit() {
        return employeeNit;
    }

    public String getEmployeeIsss() {
        return employeeIsss;
    }

    public String getEmployeeNup() {
        return employeeNup;
    }

    public String getPensionFundInstitution() {
        return pensionFundInstitution;
    }

    public String getContractType() {
        return contractType;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public BigDecimal getReferenceBaseSalary() {
        return referenceBaseSalary;
    }

    public int getCoveredDays() {
        return coveredDays;
    }

    public BigDecimal getGrossEarnings() {
        return grossEarnings;
    }

    public BigDecimal getAttendanceDeductions() {
        return attendanceDeductions;
    }

    public BigDecimal getIsssEmployee() {
        return isssEmployee;
    }

    public BigDecimal getAfpEmployee() {
        return afpEmployee;
    }

    public BigDecimal getIsrWithholding() {
        return isrWithholding;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }

    public BigDecimal getEmployerContributions() {
        return employerContributions;
    }

    public List<PayrollLineItem> getLineItems() {
        return lineItems;
    }
}
