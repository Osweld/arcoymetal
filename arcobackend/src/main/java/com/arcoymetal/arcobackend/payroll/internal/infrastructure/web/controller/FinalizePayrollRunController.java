package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.command.FinalizePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.FinalizePayrollRunUseCase;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollRunDetailResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls")
@RequiredArgsConstructor
public class FinalizePayrollRunController {

    private final FinalizePayrollRunUseCase finalizePayrollRunUseCase;
    private final PayrollWebMapper webMapper;

    @PostMapping("/{id}/finalize")
    public ResponseEntity<PayrollRunDetailResponse> finalizeRun(@PathVariable UUID id) {
        UUID actorUserId = PayrollSecurityActorSupport.currentUserId();
        PayrollRunDetails details = finalizePayrollRunUseCase.finalizeRun(
                new FinalizePayrollRunCommand(id, actorUserId)
        );
        return ResponseEntity.ok(webMapper.toDetailResponse(details));
    }
}
