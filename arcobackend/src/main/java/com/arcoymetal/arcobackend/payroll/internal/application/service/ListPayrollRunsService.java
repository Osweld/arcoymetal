package com.arcoymetal.arcobackend.payroll.internal.application.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.port.in.ListPayrollRunsUseCase;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunQueryRepository;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListPayrollRunsQuery;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListPayrollRunsService implements ListPayrollRunsUseCase {

    private final PayrollRunQueryRepository queryRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResult<PayrollRunSummaryDetails> list(ListPayrollRunsQuery query) {
        Objects.requireNonNull(query, "ListPayrollRunsQuery cannot be null");
        return queryRepository.search(query);
    }
}
