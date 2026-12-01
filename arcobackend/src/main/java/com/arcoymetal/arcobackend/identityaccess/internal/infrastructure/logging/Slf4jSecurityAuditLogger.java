package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.logging;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;

@Component
public class Slf4jSecurityAuditLogger implements SecurityAuditLogger {

    private static final Logger SECURITY_AUDIT = LoggerFactory.getLogger("SECURITY_AUDIT");

    @Override
    public void logInfo(String event, UUID actorUserId, UUID targetUserId, String detail) {
        SECURITY_AUDIT.info(
                "event={} actorUserId={} targetUserId={} detail={}",
                event,
                actorUserId != null ? actorUserId : "SYSTEM",
                targetUserId != null ? targetUserId : "-",
                detail != null ? detail : "-"
        );
    }

    @Override
    public void logWarn(String event, UUID actorUserId, UUID targetUserId, String detail) {
        SECURITY_AUDIT.warn(
                "event={} actorUserId={} targetUserId={} detail={}",
                event,
                actorUserId != null ? actorUserId : "ANONYMOUS",
                targetUserId != null ? targetUserId : "-",
                detail != null ? detail : "-"
        );
    }
}
