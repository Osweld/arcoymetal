package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.command.CreateSalaryAdvanceCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.CreateSalaryAdvanceUseCase;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.request.CreateSalaryAdvanceRequest;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.SalaryAdvanceResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls/advances")
@RequiredArgsConstructor
public class CreateSalaryAdvanceController {

    private final CreateSalaryAdvanceUseCase createSalaryAdvanceUseCase;
    private final PayrollWebMapper webMapper;

    @PostMapping
    public ResponseEntity<SalaryAdvanceResponse> create(@Valid @RequestBody CreateSalaryAdvanceRequest request) {
        SalaryAdvanceDetails details = createSalaryAdvanceUseCase.create(new CreateSalaryAdvanceCommand(
                request.employeeId(),
                request.advanceDate(),
                request.amount(),
                request.notes()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toSalaryAdvanceResponse(details));
    }
}
