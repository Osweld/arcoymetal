package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.command.FinalizePayrollRunCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.PayrollRunDetails;

public interface FinalizePayrollRunUseCase {

    PayrollRunDetails finalizeRun(FinalizePayrollRunCommand command);
}
