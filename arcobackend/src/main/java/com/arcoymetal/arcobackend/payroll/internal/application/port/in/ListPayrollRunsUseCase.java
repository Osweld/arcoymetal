package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunSummaryDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListPayrollRunsQuery;

public interface ListPayrollRunsUseCase {

    PageResult<PayrollRunSummaryDetails> list(ListPayrollRunsQuery query);
}
