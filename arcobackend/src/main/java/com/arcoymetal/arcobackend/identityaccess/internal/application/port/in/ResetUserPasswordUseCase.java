package com.arcoymetal.arcobackend.identityaccess.internal.application.port.in;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.ResetUserPasswordCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.ResetUserPasswordResult;

public interface ResetUserPasswordUseCase {

    ResetUserPasswordResult resetPassword(ResetUserPasswordCommand command);

}
