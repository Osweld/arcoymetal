package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.UpdateHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;

public interface UpdateHolidayUseCase {
    HolidayDetails update(UpdateHolidayCommand command);
}
