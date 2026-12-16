package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.GetPayrollItemDetailUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunQueryRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.query.GetPayrollItemDetailQuery;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollItemNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetPayrollItemDetailService implements GetPayrollItemDetailUseCase {

    private final PayrollRunQueryRepository queryRepository;

    @Override
    @Transactional(readOnly = true)
    public PayrollItemDetails getItemDetail(GetPayrollItemDetailQuery query) {
        Objects.requireNonNull(query, "GetPayrollItemDetailQuery cannot be null");
        Objects.requireNonNull(query.payrollRunId(), "payrollRunId cannot be null");
        Objects.requireNonNull(query.payrollItemId(), "payrollItemId cannot be null");
        return queryRepository.findItemDetail(query.payrollRunId(), query.payrollItemId())
                .orElseThrow(() -> new PayrollItemNotFoundException(query.payrollRunId(), query.payrollItemId()));
    }
}
