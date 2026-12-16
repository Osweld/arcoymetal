package com.arcoymetal.arcobackend.payroll.internal.domain.run;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollAlreadyFinalizedException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollCannotBeFinalizedException;

class PayrollRunTest {

    @Test
    void shouldCreateDraftRecalculateIdempotentlyAndFinalize() {
        Instant t1 = Instant.parse("2026-07-01T08:00:00Z");
        Instant t2 = Instant.parse("2026-07-10T08:00:00Z");
        Instant t3 = Instant.parse("2026-07-15T18:00:00Z");
        UUID adminId = UUID.randomUUID();

        PayrollItem item1 = sampleItem(UUID.randomUUID(), "500.00", "51.25", "448.75", "81.25");
        PayrollRun run = PayrollRun.createDraft(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 15),
                PayrollFrequency.BIWEEKLY,
                "Primera quincena julio 2026",
                List.of(item1),
                t1
        );

        assertThat(run.isDraft()).isTrue();
        assertThat(run.getEmployeeCount()).isEqualTo(1);
        assertThat(run.getTotalNet()).isEqualByComparingTo("448.75");

        PayrollItem item2 = sampleItem(UUID.randomUUID(), "600.00", "61.50", "538.50", "97.50");
        run.replaceCalculatedItems(List.of(item1, item2), t2);

        assertThat(run.getEmployeeCount()).isEqualTo(2);
        assertThat(run.getTotalGross()).isEqualByComparingTo("1100.00");
        assertThat(run.getTotalDeductions()).isEqualByComparingTo("112.75");
        assertThat(run.getTotalNet()).isEqualByComparingTo("987.25");
        assertThat(run.getLastCalculatedAt()).isEqualTo(t2);

        run.finalizeRun(adminId, t3);

        assertThat(run.isFinalized()).isTrue();
        assertThat(run.getFinalizedBy()).isEqualTo(adminId);
        assertThat(run.getFinalizedAt()).isEqualTo(t3);

        assertThatThrownBy(() -> run.replaceCalculatedItems(List.of(item1), t3))
                .isInstanceOf(PayrollAlreadyFinalizedException.class);
        assertThatThrownBy(() -> run.finalizeRun(adminId, t3))
                .isInstanceOf(PayrollAlreadyFinalizedException.class);
    }

    @Test
    void shouldRejectFinalizingEmptyPayrollRun() {
        Instant now = Instant.parse("2026-07-01T08:00:00Z");
        PayrollRun run = PayrollRun.createDraft(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 15),
                PayrollFrequency.BIWEEKLY,
                "Quincena vacía",
                List.of(),
                now
        );

        assertThatThrownBy(() -> run.finalizeRun(UUID.randomUUID(), now))
                .isInstanceOf(PayrollCannotBeFinalizedException.class);
    }

    @Test
    void shouldRejectDuplicateEmployeeInSamePayrollRun() {
        UUID empId = UUID.randomUUID();
        PayrollItem a = sampleItem(empId, "500.00", "50.00", "450.00", "80.00");
        PayrollItem b = sampleItem(empId, "500.00", "50.00", "450.00", "80.00");

        assertThatThrownBy(() -> PayrollRun.createDraft(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 15),
                PayrollFrequency.BIWEEKLY,
                "Duplicada",
                List.of(a, b),
                Instant.now()
        )).isInstanceOf(IllegalArgumentException.class);
    }

    private PayrollItem sampleItem(
            UUID employeeId,
            String gross,
            String deductions,
            String net,
            String employer
    ) {
        return PayrollItem.create(
                employeeId,
                "Empleado Prueba",
                "01234567-8",
                null,
                null,
                null,
                "AFP_CONFIA",
                "FULL_TIME",
                "Operario",
                new BigDecimal("1000.00"),
                15,
                new BigDecimal(gross),
                new BigDecimal("0.00"),
                new BigDecimal("15.00"),
                new BigDecimal("36.25"),
                new BigDecimal("0.00"),
                new BigDecimal(deductions),
                new BigDecimal(net),
                new BigDecimal(employer),
                List.of()
        );
    }
}
