package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.command.CancelSalaryAdvanceCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;

public interface CancelSalaryAdvanceUseCase {

    SalaryAdvanceDetails cancel(CancelSalaryAdvanceCommand command);
}
