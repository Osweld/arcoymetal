package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.command.CreatePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;

public interface CreatePayrollRunUseCase {

    PayrollRunDetails create(CreatePayrollRunCommand command);
}
