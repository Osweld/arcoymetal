package com.arcoymetal.arcobackend.identityaccess.internal.application.command;

import java.util.Objects;
import java.util.UUID;

public record ResetUserPasswordCommand(
        UUID targetUserId,
        UUID actorUserId
) {
    public ResetUserPasswordCommand {
        Objects.requireNonNull(targetUserId, "Target user ID cannot be null");
    }
}
