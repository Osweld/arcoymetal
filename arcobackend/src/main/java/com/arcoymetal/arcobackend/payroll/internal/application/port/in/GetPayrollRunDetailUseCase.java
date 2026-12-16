package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.query.GetPayrollRunDetailQuery;

public interface GetPayrollRunDetailUseCase {

    PayrollRunDetails getDetail(GetPayrollRunDetailQuery query);
}
