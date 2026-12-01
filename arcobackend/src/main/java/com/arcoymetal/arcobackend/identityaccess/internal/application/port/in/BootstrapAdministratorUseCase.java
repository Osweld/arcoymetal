package com.arcoymetal.arcobackend.identityaccess.internal.application.port.in;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.BootstrapAdministratorCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.BootstrapAdministratorResult;

public interface BootstrapAdministratorUseCase {

    BootstrapAdministratorResult bootstrapIfNoActiveAdministrator(BootstrapAdministratorCommand command);
}
