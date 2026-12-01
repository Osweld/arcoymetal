package com.arcoymetal.arcobackend.identityaccess.internal.application.service;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.employee.api.EmploymentPeriodTerminatedEvent;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.SecurityAuditLogger;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.UserRepository;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.User;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.LastAdministratorCannotBeModifiedException;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.vo.Role;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SuspendUserOnEmployeeTerminationListener {

    private final UserRepository userRepository;
    private final SecurityAuditLogger securityAuditLogger;

    @EventListener
    public void onEmploymentPeriodTerminated(EmploymentPeriodTerminatedEvent event) {
        userRepository.findByEmployeeId(event.employeeId()).ifPresent(this::disableLinkedUser);
    }

    private void disableLinkedUser(User user) {
        if (user.isActiveAdministrator() && userRepository.countActiveByRole(Role.ADMINISTRATOR) <= 1) {
            throw new LastAdministratorCannotBeModifiedException(
                    "No se puede dar de baja al empleado porque su cuenta es el último administrador activo del sistema."
            );
        }

        user.disableAccount();
        userRepository.save(user);
        securityAuditLogger.logInfo(
                "USER_DISABLED_BY_TERMINATION",
                null,
                user.getUserId().value(),
                "Disabled automatically on employee termination employeeId=" + user.getEmployeeId().value()
        );
    }
}
