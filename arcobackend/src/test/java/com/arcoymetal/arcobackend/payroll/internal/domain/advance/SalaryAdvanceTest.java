package com.arcoymetal.arcobackend.payroll.internal.domain.advance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.payroll.internal.domain.exception.InvalidSalaryAdvanceStateException;

class SalaryAdvanceTest {

    @Test
    void shouldCreateApplyAndRejectCancellingAppliedAdvance() {
        Instant now = Instant.parse("2026-12-03T12:00:00Z");
        UUID payrollRunId = UUID.randomUUID();
        SalaryAdvance advance = SalaryAdvance.create(
                UUID.randomUUID(),
                LocalDate.of(2026, 12, 5),
                new BigDecimal("100.00"),
                "Emergencia familiar"
        );

        assertThat(advance.getStatus()).isEqualTo(SalaryAdvanceStatus.PENDING);

        advance.markApplied(payrollRunId, new BigDecimal("100.00"), now);
        assertThat(advance.getStatus()).isEqualTo(SalaryAdvanceStatus.APPLIED);
        assertThat(advance.getAppliedPayrollRunId()).isEqualTo(payrollRunId);
        assertThat(advance.getAppliedAmount()).isEqualByComparingTo("100.00");

        assertThatThrownBy(() -> advance.cancel(UUID.randomUUID(), "Error", now))
                .isInstanceOf(InvalidSalaryAdvanceStateException.class);
    }

    @Test
    void shouldCancelPendingAdvanceAndRejectNonPositiveAmount() {
        Instant now = Instant.parse("2026-12-03T12:00:00Z");
        UUID adminId = UUID.randomUUID();
        SalaryAdvance advance = SalaryAdvance.create(
                UUID.randomUUID(),
                LocalDate.of(2026, 12, 5),
                new BigDecimal("50.00"),
                null
        );

        advance.cancel(adminId, "Duplicado", now);
        assertThat(advance.getStatus()).isEqualTo(SalaryAdvanceStatus.CANCELLED);
        assertThat(advance.getCancelledBy()).isEqualTo(adminId);

        assertThatThrownBy(() -> SalaryAdvance.create(
                UUID.randomUUID(),
                LocalDate.of(2026, 12, 5),
                new BigDecimal("0.00"),
                null
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
