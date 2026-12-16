package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.employee.api.ActiveEmployeeCompensationProvider;
import com.arcoymetal.arcobackend.employee.api.EmployeePeriodCompensationSnapshot;
import com.arcoymetal.arcobackend.employee.api.PayrollCompensationTranche;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.SalaryAdvanceRepository;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvance;
import com.arcoymetal.arcobackend.payroll.internal.domain.calculation.AttendanceSummaryInput;
import com.arcoymetal.arcobackend.payroll.internal.domain.calculation.CompensationTrancheInput;
import com.arcoymetal.arcobackend.payroll.internal.domain.calculation.EmployeePayrollCalculationInput;
import com.arcoymetal.arcobackend.payroll.internal.domain.calculation.EmployeePayrollCalculationResult;
import com.arcoymetal.arcobackend.payroll.internal.domain.calculation.PayrollCalculationEngine;
import com.arcoymetal.arcobackend.payroll.internal.domain.calculation.SalaryAdvanceInput;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRun;
import com.arcoymetal.arcobackend.timeattendance.api.ApprovedAttendanceProvider;
import com.arcoymetal.arcobackend.timeattendance.api.EmployeeAttendancePeriodSummary;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class PayrollCalculationAssembler {

    private final ActiveEmployeeCompensationProvider compensationProvider;
    private final ApprovedAttendanceProvider attendanceProvider;
    private final SalaryAdvanceRepository salaryAdvanceRepository;
    private final PayrollCalculationEngine calculationEngine = PayrollCalculationEngine.elSalvadorDefault();

    List<PayrollItem> calculateAllForPeriod(
            LocalDate periodStart,
            LocalDate periodEnd,
            PayrollFrequency frequency
    ) {
        return calculateBatchForPeriod(periodStart, periodEnd, frequency).items();
    }

    PeriodCalculationBatch calculateBatchForPeriod(
            LocalDate periodStart,
            LocalDate periodEnd,
            PayrollFrequency frequency
    ) {
        List<EmployeePeriodCompensationSnapshot> compensations =
                compensationProvider.findCompensationsCoveringRange(periodStart, periodEnd);
        if (compensations.isEmpty()) {
            return new PeriodCalculationBatch(List.of(), List.of(), Map.of());
        }

        Map<UUID, EmployeeAttendancePeriodSummary> attendanceByEmployee =
                attendanceProvider.summarizeApprovedPeriodForAll(periodStart, periodEnd);

        List<SalaryAdvance> pendingAdvances = salaryAdvanceRepository.findPendingUpToDate(periodEnd);
        Map<UUID, List<SalaryAdvance>> advancesByEmployee = pendingAdvances.stream()
                .collect(Collectors.groupingBy(SalaryAdvance::getEmployeeId));

        List<PayrollItem> items = new ArrayList<>();
        Map<UUID, BigDecimal> appliedAdvanceAmounts = new LinkedHashMap<>();

        for (EmployeePeriodCompensationSnapshot snapshot : compensations) {
            EmployeeAttendancePeriodSummary attSummary = attendanceByEmployee.get(snapshot.employeeId());
            List<SalaryAdvanceInput> advanceInputs = advancesByEmployee
                    .getOrDefault(snapshot.employeeId(), List.of())
                    .stream()
                    .map(adv -> new SalaryAdvanceInput(
                            adv.getId().value(),
                            adv.getAdvanceDate(),
                            adv.getAmount(),
                            adv.getNotes()
                    ))
                    .toList();

            EmployeePayrollCalculationInput input = new EmployeePayrollCalculationInput(
                    snapshot.employeeId(),
                    snapshot.fullName(),
                    snapshot.dui(),
                    snapshot.nit(),
                    snapshot.isss(),
                    snapshot.nup(),
                    snapshot.pensionFundInstitution(),
                    snapshot.tranches().stream().map(PayrollCalculationAssembler::toTrancheInput).toList(),
                    toAttendanceInput(attSummary),
                    advanceInputs
            );
            EmployeePayrollCalculationResult result =
                    calculationEngine.calculateEmployeeItemWithAdvances(periodStart, periodEnd, frequency, input);
            items.add(result.item());
            appliedAdvanceAmounts.putAll(result.appliedAdvanceAmounts());
        }

        return new PeriodCalculationBatch(
                List.copyOf(items),
                pendingAdvances,
                Map.copyOf(appliedAdvanceAmounts)
        );
    }

    record PeriodCalculationBatch(
            List<PayrollItem> items,
            List<SalaryAdvance> candidateAdvances,
            Map<UUID, BigDecimal> appliedAdvanceAmounts
    ) {
    }

    PayrollRunDetails toDetails(PayrollRun run) {
        List<PayrollItemSummaryDetails> itemSummaries = run.getItems().stream()
                .map(item -> new PayrollItemSummaryDetails(
                        item.getId().value(),
                        item.getEmployeeId(),
                        item.getEmployeeFullName(),
                        item.getEmployeeDui(),
                        item.getContractType(),
                        item.getJobTitle(),
                        item.getReferenceBaseSalary(),
                        item.getCoveredDays(),
                        item.getGrossEarnings(),
                        item.getAttendanceDeductions(),
                        item.getIsssEmployee(),
                        item.getAfpEmployee(),
                        item.getIsrWithholding(),
                        item.getTotalDeductions(),
                        item.getNetPay(),
                        item.getEmployerContributions()
                ))
                .toList();

        return new PayrollRunDetails(
                run.getId().value(),
                run.getPeriodStart(),
                run.getPeriodEnd(),
                run.getFrequency(),
                run.getDescription(),
                run.getStatus(),
                run.getEmployeeCount(),
                run.getTotalGross(),
                run.getTotalDeductions(),
                run.getTotalNet(),
                run.getTotalEmployerContributions(),
                run.getLastCalculatedAt(),
                run.getFinalizedAt(),
                run.getFinalizedBy(),
                itemSummaries
        );
    }

    private static CompensationTrancheInput toTrancheInput(PayrollCompensationTranche tranche) {
        return new CompensationTrancheInput(
                tranche.employmentPeriodId(),
                tranche.trancheStart(),
                tranche.trancheEnd(),
                tranche.coveredDays(),
                tranche.jobTitle(),
                tranche.contractType(),
                tranche.baseSalary(),
                tranche.effectiveFrom()
        );
    }

    private static AttendanceSummaryInput toAttendanceInput(EmployeeAttendancePeriodSummary summary) {
        if (summary == null) {
            return AttendanceSummaryInput.empty();
        }
        return new AttendanceSummaryInput(
                summary.regularDaytimeOvertimeHours(),
                summary.regularNighttimeOvertimeHours(),
                summary.holidayOrdinaryDaytimeHours(),
                summary.holidayOrdinaryNighttimeHours(),
                summary.holidayDaytimeOvertimeHours(),
                summary.holidayNighttimeOvertimeHours(),
                summary.restDayOrdinaryDaytimeHours(),
                summary.restDayOrdinaryNighttimeHours(),
                summary.restDayDaytimeOvertimeHours(),
                summary.restDayNighttimeOvertimeHours(),
                summary.unjustifiedAbsenceDays(),
                summary.tardinessMinutes(),
                summary.paidLeaveHours(),
                summary.paidLeaveDays(),
                summary.unpaidLeaveHours(),
                summary.unpaidLeaveDays(),
                summary.medicalIncapacityDays(),
                summary.vacationDays()
        );
    }
}
