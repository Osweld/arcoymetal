package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.payroll.internal.application.command.CreatePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollLineItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.request.CreatePayrollRunRequest;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PagedPayrollRunsResponse;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PagedSalaryAdvancesResponse;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollItemDetailResponse;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollItemSummaryResponse;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollLineItemResponse;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollRunDetailResponse;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollRunSummaryResponse;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.SalaryAdvanceResponse;

@Component
public class PayrollWebMapper {

    public CreatePayrollRunCommand toCommand(CreatePayrollRunRequest request) {
        return new CreatePayrollRunCommand(
                request.periodStart(),
                request.periodEnd(),
                request.frequency(),
                request.description()
        );
    }

    public PagedPayrollRunsResponse toPagedResponse(PageResult<PayrollRunSummaryDetails> page) {
        List<PayrollRunSummaryResponse> content = page.content().stream()
                .map(this::toSummaryResponse)
                .toList();
        return new PagedPayrollRunsResponse(
                content,
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    public PayrollRunSummaryResponse toSummaryResponse(PayrollRunSummaryDetails details) {
        return new PayrollRunSummaryResponse(
                details.id(),
                details.periodStart(),
                details.periodEnd(),
                details.frequency().name(),
                details.description(),
                details.status().name(),
                details.employeeCount(),
                details.totalGross(),
                details.totalDeductions(),
                details.totalNet(),
                details.totalEmployerContributions(),
                details.lastCalculatedAt(),
                details.finalizedAt(),
                details.finalizedBy()
        );
    }

    public PayrollRunDetailResponse toDetailResponse(PayrollRunDetails details) {
        List<PayrollItemSummaryResponse> items = details.items().stream()
                .map(this::toItemSummaryResponse)
                .toList();
        return new PayrollRunDetailResponse(
                details.id(),
                details.periodStart(),
                details.periodEnd(),
                details.frequency().name(),
                details.description(),
                details.status().name(),
                details.employeeCount(),
                details.totalGross(),
                details.totalDeductions(),
                details.totalNet(),
                details.totalEmployerContributions(),
                details.lastCalculatedAt(),
                details.finalizedAt(),
                details.finalizedBy(),
                items
        );
    }

    public PayrollItemSummaryResponse toItemSummaryResponse(PayrollItemSummaryDetails item) {
        return new PayrollItemSummaryResponse(
                item.id(),
                item.employeeId(),
                item.employeeFullName(),
                item.employeeDui(),
                item.contractType(),
                item.jobTitle(),
                item.referenceBaseSalary(),
                item.coveredDays(),
                item.grossEarnings(),
                item.attendanceDeductions(),
                item.isssEmployee(),
                item.afpEmployee(),
                item.isrWithholding(),
                item.totalDeductions(),
                item.netPay(),
                item.employerContributions()
        );
    }

    public PayrollItemDetailResponse toItemDetailResponse(PayrollItemDetails item) {
        List<PayrollLineItemResponse> lines = item.lineItems().stream()
                .map(this::toLineItemResponse)
                .toList();
        return new PayrollItemDetailResponse(
                item.id(),
                item.payrollRunId(),
                item.employeeId(),
                item.employeeFullName(),
                item.employeeDui(),
                item.employeeNit(),
                item.employeeIsss(),
                item.employeeNup(),
                item.pensionFundInstitution(),
                item.contractType(),
                item.jobTitle(),
                item.referenceBaseSalary(),
                item.coveredDays(),
                item.grossEarnings(),
                item.attendanceDeductions(),
                item.isssEmployee(),
                item.afpEmployee(),
                item.isrWithholding(),
                item.totalDeductions(),
                item.netPay(),
                item.employerContributions(),
                lines
        );
    }

    private PayrollLineItemResponse toLineItemResponse(PayrollLineItemDetails line) {
        return new PayrollLineItemResponse(
                line.id(),
                line.lineOrder(),
                line.lineType().name(),
                line.conceptCode().name(),
                line.description(),
                line.quantity(),
                line.unit().name(),
                line.amount()
        );
    }

    public SalaryAdvanceResponse toSalaryAdvanceResponse(SalaryAdvanceDetails details) {
        return new SalaryAdvanceResponse(
                details.id(),
                details.employeeId(),
                details.employeeFullName(),
                details.employeeDui(),
                details.advanceDate(),
                details.amount(),
                details.notes(),
                details.status().name(),
                details.appliedPayrollRunId(),
                details.appliedAmount(),
                details.appliedAt(),
                details.cancelledAt(),
                details.cancelledBy(),
                details.cancellationReason()
        );
    }

    public PagedSalaryAdvancesResponse toPagedSalaryAdvancesResponse(PageResult<SalaryAdvanceDetails> page) {
        List<SalaryAdvanceResponse> content = page.content().stream()
                .map(this::toSalaryAdvanceResponse)
                .toList();
        return new PagedSalaryAdvancesResponse(
                content,
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }
}
