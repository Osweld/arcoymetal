package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollItemDetails;
import com.arcoymetal.arcobackend.payroll.internal.application.query.GetPayrollItemDetailQuery;

public interface GetPayrollItemDetailUseCase {

    PayrollItemDetails getItemDetail(GetPayrollItemDetailQuery query);
}
