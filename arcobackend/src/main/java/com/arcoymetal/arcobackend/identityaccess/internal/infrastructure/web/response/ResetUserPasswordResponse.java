package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.response;

import java.util.UUID;

public record ResetUserPasswordResponse(
        UUID userId,
        String temporaryPassword,
        boolean mustChangePassword
) {
}
