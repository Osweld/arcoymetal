package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.GetPayrollItemDetailUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.query.GetPayrollItemDetailQuery;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.mapper.PayrollWebMapper;
import com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response.PayrollItemDetailResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payrolls")
@RequiredArgsConstructor
public class GetPayrollItemDetailController {

    private final GetPayrollItemDetailUseCase getPayrollItemDetailUseCase;
    private final PayrollWebMapper webMapper;

    @GetMapping("/{id}/items/{itemId}")
    public ResponseEntity<PayrollItemDetailResponse> getItemDetail(
            @PathVariable UUID id,
            @PathVariable UUID itemId
    ) {
        PayrollItemDetails details = getPayrollItemDetailUseCase.getItemDetail(
                new GetPayrollItemDetailQuery(id, itemId)
        );
        return ResponseEntity.ok(webMapper.toItemDetailResponse(details));
    }
}
