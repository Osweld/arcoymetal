package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.GetPayrollRunDetailUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunQueryRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.query.GetPayrollRunDetailQuery;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollRunNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetPayrollRunDetailService implements GetPayrollRunDetailUseCase {

    private final PayrollRunQueryRepository queryRepository;

    @Override
    @Transactional(readOnly = true)
    public PayrollRunDetails getDetail(GetPayrollRunDetailQuery query) {
        Objects.requireNonNull(query, "GetPayrollRunDetailQuery cannot be null");
        Objects.requireNonNull(query.payrollRunId(), "payrollRunId cannot be null");
        return queryRepository.findDetailById(query.payrollRunId())
                .orElseThrow(() -> new PayrollRunNotFoundException(query.payrollRunId()));
    }
}
