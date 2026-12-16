package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListSalaryAdvancesQuery;

public interface ListSalaryAdvancesUseCase {

    PageResult<SalaryAdvanceDetails> list(ListSalaryAdvancesQuery query);
}
