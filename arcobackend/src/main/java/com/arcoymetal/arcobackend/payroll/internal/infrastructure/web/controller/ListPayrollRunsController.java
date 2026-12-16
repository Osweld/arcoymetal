package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.ListPayrollRunsUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListPayrollRunsQuery;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PagedPayrollRunsResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls")
@RequiredArgsConstructor
public class ListPayrollRunsController {

    private final ListPayrollRunsUseCase listPayrollRunsUseCase;
    private final PayrollWebMapper webMapper;

    @GetMapping
    public ResponseEntity<PagedPayrollRunsResponse> list(
            @RequestParam(required = false) PayrollStatus status,
            @RequestParam(required = false) PayrollFrequency frequency,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResult<PayrollRunSummaryDetails> result = listPayrollRunsUseCase.list(
                new ListPayrollRunsQuery(status, frequency, year, page, size)
        );
        return ResponseEntity.ok(webMapper.toPagedResponse(result));
    }
}
