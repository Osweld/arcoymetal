package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.ListSalaryAdvancesUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListSalaryAdvancesQuery;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvanceStatus;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PagedSalaryAdvancesResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls/advances")
@RequiredArgsConstructor
public class ListSalaryAdvancesController {

    private final ListSalaryAdvancesUseCase listSalaryAdvancesUseCase;
    private final PayrollWebMapper webMapper;

    @GetMapping
    public ResponseEntity<PagedSalaryAdvancesResponse> list(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) SalaryAdvanceStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResult<SalaryAdvanceDetails> result = listSalaryAdvancesUseCase.list(
                new ListSalaryAdvancesQuery(employeeId, status, page, size)
        );
        return ResponseEntity.ok(webMapper.toPagedSalaryAdvancesResponse(result));
    }
}
