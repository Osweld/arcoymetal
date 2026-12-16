package com.arcoymetal.arcobackend.payroll.internal.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListPayrollRunsQuery;

public interface PayrollRunQueryRepository {

    PageResult<PayrollRunSummaryDetails> search(ListPayrollRunsQuery query);

    Optional<PayrollRunDetails> findDetailById(UUID payrollRunId);

    Optional<PayrollItemDetails> findItemDetail(UUID payrollRunId, UUID payrollItemId);
}
