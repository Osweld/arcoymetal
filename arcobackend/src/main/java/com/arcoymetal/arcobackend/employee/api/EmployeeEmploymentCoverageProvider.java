package com.arcoymetal.arcobackend.employee.api;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface EmployeeEmploymentCoverageProvider {

    boolean hasEmploymentCoverageAt(UUID employeeId, LocalDate date);

    Map<UUID, EmployeeBasicInfo> findBasicInfoByIds(Collection<UUID> employeeIds);
}
