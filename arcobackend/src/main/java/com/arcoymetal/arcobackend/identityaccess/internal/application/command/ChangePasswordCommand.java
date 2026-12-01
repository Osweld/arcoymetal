package com.arcoymetal.arcobackend.identityaccess.internal.application.command;

import java.util.Objects;
import java.util.UUID;

public record ChangePasswordCommand(
        UUID userId,
        String currentPassword,
        String newPassword
) {
    public ChangePasswordCommand {
        Objects.requireNonNull(userId, "UserId cannot be null");
        Objects.requireNonNull(currentPassword, "Current password cannot be null");
        Objects.requireNonNull(newPassword, "New password cannot be null");
    }
}
