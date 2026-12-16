package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.GetPayrollRunDetailUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.query.GetPayrollRunDetailQuery;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollRunDetailResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls")
@RequiredArgsConstructor
public class GetPayrollRunDetailController {

    private final GetPayrollRunDetailUseCase getPayrollRunDetailUseCase;
    private final PayrollWebMapper webMapper;

    @GetMapping("/{id}")
    public ResponseEntity<PayrollRunDetailResponse> getDetail(@PathVariable UUID id) {
        PayrollRunDetails details = getPayrollRunDetailUseCase.getDetail(new GetPayrollRunDetailQuery(id));
        return ResponseEntity.ok(webMapper.toDetailResponse(details));
    }
}
