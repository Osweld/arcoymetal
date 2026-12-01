package com.arcoymetal.arcobackend.identityaccess.internal.application.port.in;

import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.ResetUserPasswordResult;

public interface RecoverAdministratorUseCase {

    ResetUserPasswordResult recoverAdministratorByEmail(String email);

}
