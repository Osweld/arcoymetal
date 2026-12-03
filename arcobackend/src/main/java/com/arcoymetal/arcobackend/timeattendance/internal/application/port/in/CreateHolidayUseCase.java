package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.CreateHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;

public interface CreateHolidayUseCase {
    HolidayDetails create(CreateHolidayCommand command);
}
