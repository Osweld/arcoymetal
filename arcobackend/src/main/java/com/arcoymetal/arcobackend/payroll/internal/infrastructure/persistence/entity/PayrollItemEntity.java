package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.arcoymetal.arcobackend.shared.infrastructure.persistence.entity.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payroll_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PayrollItemEntity extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "payroll_run_id", nullable = false, updatable = false)
    private UUID payrollRunId;

    @Column(name = "employee_id", nullable = false, updatable = false)
    private UUID employeeId;

    @Column(name = "employee_full_name", nullable = false, length = 200)
    private String employeeFullName;

    @Column(name = "employee_dui", length = 20)
    private String employeeDui;

    @Column(name = "employee_nit", length = 30)
    private String employeeNit;

    @Column(name = "employee_isss", length = 30)
    private String employeeIsss;

    @Column(name = "employee_nup", length = 30)
    private String employeeNup;

    @Column(name = "pension_fund_institution", length = 30)
    private String pensionFundInstitution;

    @Column(name = "contract_type", nullable = false, length = 30)
    private String contractType;

    @Column(name = "job_title", nullable = false, length = 150)
    private String jobTitle;

    @Column(name = "reference_base_salary", nullable = false, precision = 12, scale = 2)
    private BigDecimal referenceBaseSalary;

    @Column(name = "covered_days", nullable = false)
    private int coveredDays;

    @Column(name = "gross_earnings", nullable = false, precision = 12, scale = 2)
    private BigDecimal grossEarnings;

    @Column(name = "attendance_deductions", nullable = false, precision = 12, scale = 2)
    private BigDecimal attendanceDeductions;

    @Column(name = "isss_employee", nullable = false, precision = 12, scale = 2)
    private BigDecimal isssEmployee;

    @Column(name = "afp_employee", nullable = false, precision = 12, scale = 2)
    private BigDecimal afpEmployee;

    @Column(name = "isr_withholding", nullable = false, precision = 12, scale = 2)
    private BigDecimal isrWithholding;

    @Column(name = "total_deductions", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalDeductions;

    @Column(name = "net_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal netPay;

    @Column(name = "employer_contributions", nullable = false, precision = 12, scale = 2)
    private BigDecimal employerContributions;
}
