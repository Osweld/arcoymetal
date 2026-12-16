package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.command.CancelSalaryAdvanceCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.CancelSalaryAdvanceUseCase;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.request.CancelSalaryAdvanceRequest;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.SalaryAdvanceResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls/advances")
@RequiredArgsConstructor
public class CancelSalaryAdvanceController {

    private final CancelSalaryAdvanceUseCase cancelSalaryAdvanceUseCase;
    private final PayrollWebMapper webMapper;

    @PostMapping("/{advanceId}/cancel")
    public ResponseEntity<SalaryAdvanceResponse> cancel(
            @PathVariable UUID advanceId,
            @Valid @RequestBody(required = false) CancelSalaryAdvanceRequest request
    ) {
        UUID actorUserId = PayrollSecurityActorSupport.currentUserId();
        String reason = request != null ? request.reason() : null;
        SalaryAdvanceDetails details = cancelSalaryAdvanceUseCase.cancel(
                new CancelSalaryAdvanceCommand(advanceId, actorUserId, reason)
        );
        return ResponseEntity.ok(webMapper.toSalaryAdvanceResponse(details));
    }
}
