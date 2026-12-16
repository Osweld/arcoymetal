package com.arcoymetal.arcobackend.payroll.internal.application.port.in;

import com.arcoymetal.arcobackend.payroll.internal.application.command.CreateSalaryAdvanceCommand;
import com.arcoymetal.arcobackend.payroll.internal.application.dto.SalaryAdvanceDetails;

public interface CreateSalaryAdvanceUseCase {

    SalaryAdvanceDetails create(CreateSalaryAdvanceCommand command);
}
