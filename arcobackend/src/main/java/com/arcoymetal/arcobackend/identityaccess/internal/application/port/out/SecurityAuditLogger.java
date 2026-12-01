package com.arcoymetal.arcobackend.identityaccess.internal.application.port.out;

import java.util.UUID;

public interface SecurityAuditLogger {

    void logInfo(String event, UUID actorUserId, UUID targetUserId, String detail);

    void logWarn(String event, UUID actorUserId, UUID targetUserId, String detail);
}
