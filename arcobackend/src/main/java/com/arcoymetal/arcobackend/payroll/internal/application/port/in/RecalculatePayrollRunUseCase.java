package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.command.RecalculatePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;

public interface RecalculatePayrollRunUseCase {

    PayrollRunDetails recalculate(RecalculatePayrollRunCommand command);
}
