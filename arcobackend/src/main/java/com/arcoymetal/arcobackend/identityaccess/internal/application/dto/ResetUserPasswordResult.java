package com.arcoymetal.arcobackend.identityaccess.internal.application.dto;

import java.util.UUID;

public record ResetUserPasswordResult(
        UUID userId,
        String temporaryPassword,
        boolean mustChangePassword
) {
}
