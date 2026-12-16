package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.CreatePayrollRunUseCase;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.request.CreatePayrollRunRequest;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollRunDetailResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls")
@RequiredArgsConstructor
public class CreatePayrollRunController {

    private final CreatePayrollRunUseCase createPayrollRunUseCase;
    private final PayrollWebMapper webMapper;

    @PostMapping
    public ResponseEntity<PayrollRunDetailResponse> create(@Valid @RequestBody CreatePayrollRunRequest request) {
        PayrollRunDetails details = createPayrollRunUseCase.create(webMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toDetailResponse(details));
    }
}
