package com.arcoymetal.arcobackend.identityaccess.internal.application.port.in;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.ChangePasswordCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.AuthenticatedSession;

public interface ChangePasswordUseCase {

    AuthenticatedSession changePassword(ChangePasswordCommand command);

}
