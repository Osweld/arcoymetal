package com.arcoymetal.arcobackend.payroll.internal.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.payroll.internal.application.query.ListSalaryAdvancesQuery;
import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvance;

public interface SalaryAdvanceRepository {

    SalaryAdvance save(SalaryAdvance advance);

    void saveAll(List<SalaryAdvance> advances);

    Optional<SalaryAdvance> findById(UUID advanceId);

    List<SalaryAdvance> findPendingUpToDate(LocalDate upToDate);

    PageResult<SalaryAdvance> search(ListSalaryAdvancesQuery query);
}
