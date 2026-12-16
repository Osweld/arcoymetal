package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollConceptCode;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineItem;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollLineType;

class PayrollCalculationEngineTest {

    private final PayrollCalculationEngine engine = PayrollCalculationEngine.elSalvadorDefault();

    @Test
    void shouldCalculateMonthlyFullTimePayrollWithIsssCapAfpAndIsr() {
        LocalDate start = LocalDate.of(2026, 3, 1);
        LocalDate end = LocalDate.of(2026, 3, 31);

        // Monthly salary $1,200.00 exceeds ISSS cap ($1,000.00)
        // ISSS = 1000 * 0.03 = 30.00
        // AFP  = 1200 * 0.0725 = 87.00
        // ISR base = 1200 - 30 - 87 = 1083.00 -> Tramo III: (1083.00 - 895.24) * 0.20 + 60.00 = 97.55
        // Total deductions = 30 + 87 + 97.55 = 214.55; Net = 985.45
        // Employer: ISSS 75.00 + AFP 105.00 = 180.00
        EmployeePayrollCalculationInput input = new EmployeePayrollCalculationInput(
                UUID.randomUUID(),
                "Carlos Ramírez",
                "01234567-8",
                "0614-010190-101-1",
                "123456789",
                "987654321012",
                "AFP_CONFIA",
                List.of(new CompensationTrancheInput(
                        UUID.randomUUID(),
                        start,
                        end,
                        31,
                        "Soldador Senior",
                        "FULL_TIME",
                        new BigDecimal("1200.00"),
                        LocalDate.of(2025, 1, 1)
                )),
                AttendanceSummaryInput.empty()
        );

        PayrollItem item = engine.calculateEmployeeItem(start, end, PayrollFrequency.MONTHLY, input);

        assertThat(item.getGrossEarnings()).isEqualByComparingTo("1200.00");
        assertThat(item.getIsssEmployee()).isEqualByComparingTo("30.00");
        assertThat(item.getAfpEmployee()).isEqualByComparingTo("87.00");
        assertThat(item.getIsrWithholding()).isEqualByComparingTo("97.55");
        assertThat(item.getTotalDeductions()).isEqualByComparingTo("214.55");
        assertThat(item.getNetPay()).isEqualByComparingTo("985.45");
        assertThat(item.getEmployerContributions()).isEqualByComparingTo("180.00");
        assertThat(item.getCoveredDays()).isEqualTo(31);
    }

    @Test
    void shouldProrateBiweeklySalaryAcrossTwoSalaryTranches() {
        LocalDate start = LocalDate.of(2026, 4, 1);
        LocalDate end = LocalDate.of(2026, 4, 15); // 15 days total

        // Days 1..5 (5 days) at $600/month -> nominal biweekly $300 * 5/15 = $100.00
        // Days 6..15 (10 days) at $900/month -> nominal biweekly $450 * 10/15 = $300.00
        // Total gross = $400.00
        UUID periodId = UUID.randomUUID();
        EmployeePayrollCalculationInput input = new EmployeePayrollCalculationInput(
                UUID.randomUUID(),
                "Ana López",
                "02345678-9",
                null,
                null,
                null,
                "AFP_CRECER",
                List.of(
                        new CompensationTrancheInput(
                                periodId,
                                LocalDate.of(2026, 4, 1),
                                LocalDate.of(2026, 4, 5),
                                5,
                                "Auxiliar",
                                "FULL_TIME",
                                new BigDecimal("600.00"),
                                LocalDate.of(2025, 1, 1)
                        ),
                        new CompensationTrancheInput(
                                periodId,
                                LocalDate.of(2026, 4, 6),
                                LocalDate.of(2026, 4, 15),
                                10,
                                "Técnico",
                                "FULL_TIME",
                                new BigDecimal("900.00"),
                                LocalDate.of(2026, 4, 6)
                        )
                ),
                AttendanceSummaryInput.empty()
        );

        PayrollItem item = engine.calculateEmployeeItem(start, end, PayrollFrequency.BIWEEKLY, input);

        assertThat(item.getGrossEarnings()).isEqualByComparingTo("400.00");
        assertThat(item.getCoveredDays()).isEqualTo(15);
        List<PayrollLineItem> baseLines = item.getLineItems().stream()
                .filter(l -> l.conceptCode() == PayrollConceptCode.BASE_SALARY)
                .toList();
        assertThat(baseLines).hasSize(2);
        assertThat(baseLines.get(0).amount()).isEqualByComparingTo("100.00");
        assertThat(baseLines.get(1).amount()).isEqualByComparingTo("300.00");
    }

    @Test
    void shouldCalculateOvertimeHolidayRestDayVacationAndIncapacityRules() {
        LocalDate start = LocalDate.of(2026, 5, 1);
        LocalDate end = LocalDate.of(2026, 5, 15);

        // Base salary $480.00/month -> biweekly $240.00
        // dailyRate = 480 / 30 = $16.00; hourlyRate = 16 / 8 = $2.00
        AttendanceSummaryInput attendance = new AttendanceSummaryInput(
                new BigDecimal("2.00"),  // regularDaytimeOT: 2 * 2 * 2.00 = $8.00
                new BigDecimal("1.00"),  // regularNighttimeOT: 1 * 2 * 2.50 = $5.00
                new BigDecimal("4.00"),  // holidayOrdDay: 4 * 2 * 2.00 = $16.00
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("4.00"),  // restDayOrdDay: 4 * 2 * 1.50 = $12.00
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("1.00"),  // unjustifiedAbsence: 1 * 16.00 = $16.00
                new BigDecimal("30.00"), // tardiness: (30/60) * 2.00 = $1.00
                BigDecimal.ZERO,
                new BigDecimal("1.00"),  // paidLeaveDays: INFO $0.00
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("5.00"),  // medicalIncapacity: 3 days * 16 * 0.25 ($12.00) + 2 days * 16 ($32.00) = $44.00
                new BigDecimal("2.00")   // vacationDays: 2 * 16 * 0.30 = $9.60
        );

        EmployeePayrollCalculationInput input = new EmployeePayrollCalculationInput(
                UUID.randomUUID(),
                "José Hernández",
                "03456789-0",
                null,
                null,
                null,
                "AFP_CONFIA",
                List.of(new CompensationTrancheInput(
                        UUID.randomUUID(),
                        start,
                        end,
                        15,
                        "Operario",
                        "FULL_TIME",
                        new BigDecimal("480.00"),
                        LocalDate.of(2025, 1, 1)
                )),
                attendance
        );

        PayrollItem item = engine.calculateEmployeeItem(start, end, PayrollFrequency.BIWEEKLY, input);

        // Gross = 240.00 + 8.00 + 5.00 + 16.00 + 12.00 + 9.60 = 290.60
        assertThat(item.getGrossEarnings()).isEqualByComparingTo("290.60");
        // Attendance deductions = 16.00 + 1.00 + 12.00 + 32.00 = 61.00
        assertThat(item.getAttendanceDeductions()).isEqualByComparingTo("61.00");

        assertThat(item.getLineItems())
                .anySatisfy(line -> {
                    assertThat(line.conceptCode()).isEqualTo(PayrollConceptCode.MEDICAL_INCAPACITY_DAYS_1_3);
                    assertThat(line.amount()).isEqualByComparingTo("12.00");
                })
                .anySatisfy(line -> {
                    assertThat(line.conceptCode()).isEqualTo(PayrollConceptCode.MEDICAL_INCAPACITY_ISSS);
                    assertThat(line.amount()).isEqualByComparingTo("32.00");
                })
                .anySatisfy(line -> {
                    assertThat(line.conceptCode()).isEqualTo(PayrollConceptCode.PAID_LEAVE_INFO);
                    assertThat(line.lineType()).isEqualTo(PayrollLineType.INFO);
                    assertThat(line.amount()).isEqualByComparingTo("0.00");
                });
    }

    @Test
    void shouldApplyFlat10PercentIsrForContractorWithoutIsssOrAfp() {
        LocalDate start = LocalDate.of(2026, 6, 1);
        LocalDate end = LocalDate.of(2026, 6, 30);

        EmployeePayrollCalculationInput input = new EmployeePayrollCalculationInput(
                UUID.randomUUID(),
                "María Consultora",
                "04567890-1",
                "0614-020290-101-2",
                null,
                null,
                "ISP",
                List.of(new CompensationTrancheInput(
                        UUID.randomUUID(),
                        start,
                        end,
                        30,
                        "Ingeniera Estructural",
                        "CONTRACTOR",
                        new BigDecimal("1500.00"),
                        LocalDate.of(2026, 1, 1)
                )),
                AttendanceSummaryInput.empty()
        );

        PayrollItem item = engine.calculateEmployeeItem(start, end, PayrollFrequency.MONTHLY, input);

        assertThat(item.getGrossEarnings()).isEqualByComparingTo("1500.00");
        assertThat(item.getIsssEmployee()).isEqualByComparingTo("0.00");
        assertThat(item.getAfpEmployee()).isEqualByComparingTo("0.00");
        assertThat(item.getIsrWithholding()).isEqualByComparingTo("150.00");
        assertThat(item.getEmployerContributions()).isEqualByComparingTo("0.00");
        assertThat(item.getNetPay()).isEqualByComparingTo("1350.00");
    }

    @Test
    void shouldApplyZeroStatutoryDeductionsForInternByDefault() {
        LocalDate start = LocalDate.of(2026, 6, 1);
        LocalDate end = LocalDate.of(2026, 6, 15);

        EmployeePayrollCalculationInput input = new EmployeePayrollCalculationInput(
                UUID.randomUUID(),
                "Luis Pasante",
                "05678901-2",
                null,
                null,
                null,
                "AFP_CONFIA",
                List.of(new CompensationTrancheInput(
                        UUID.randomUUID(),
                        start,
                        end,
                        15,
                        "Pasante de Taller",
                        "INTERN",
                        new BigDecimal("365.00"),
                        LocalDate.of(2026, 6, 1)
                )),
                AttendanceSummaryInput.empty()
        );

        PayrollItem item = engine.calculateEmployeeItem(start, end, PayrollFrequency.BIWEEKLY, input);

        assertThat(item.getGrossEarnings()).isEqualByComparingTo("182.50");
        assertThat(item.getIsssEmployee()).isEqualByComparingTo("0.00");
        assertThat(item.getAfpEmployee()).isEqualByComparingTo("0.00");
        assertThat(item.getIsrWithholding()).isEqualByComparingTo("0.00");
        assertThat(item.getNetPay()).isEqualByComparingTo("182.50");
    }

    @Test
    void shouldDiscountSalaryAdvanceAfterStatutoryDeductionsAndCapAtAvailableNet() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 15);
        UUID adv1 = UUID.randomUUID();
        UUID adv2 = UUID.randomUUID();

        // Biweekly gross = $300.00; ISSS = $9.00; AFP = $21.75; ISR base = $269.25 (<= $275 exempt -> ISR $0.00)
        // Net before advances = $269.25
        // Advance 1 = $100.00 -> discounted $100.00 (remaining $169.25)
        // Advance 2 = $250.00 -> capped to $169.25 (netPay = $0.00, never negative)
        EmployeePayrollCalculationInput input = new EmployeePayrollCalculationInput(
                UUID.randomUUID(),
                "Pedro Aguilar",
                "06789012-3",
                null,
                null,
                null,
                "AFP_CONFIA",
                List.of(new CompensationTrancheInput(
                        UUID.randomUUID(),
                        start,
                        end,
                        15,
                        "Soldador",
                        "FULL_TIME",
                        new BigDecimal("600.00"),
                        LocalDate.of(2025, 1, 1)
                )),
                AttendanceSummaryInput.empty(),
                List.of(
                        new SalaryAdvanceInput(adv1, LocalDate.of(2026, 12, 3), new BigDecimal("100.00"), "Anticipo 1"),
                        new SalaryAdvanceInput(adv2, LocalDate.of(2026, 12, 10), new BigDecimal("250.00"), "Anticipo 2")
                )
        );

        EmployeePayrollCalculationResult result =
                engine.calculateEmployeeItemWithAdvances(start, end, PayrollFrequency.BIWEEKLY, input);
        PayrollItem item = result.item();

        // Gross and statutory deductions untouched by advances
        assertThat(item.getGrossEarnings()).isEqualByComparingTo("300.00");
        assertThat(item.getIsssEmployee()).isEqualByComparingTo("9.00");
        assertThat(item.getAfpEmployee()).isEqualByComparingTo("21.75");
        assertThat(item.getIsrWithholding()).isEqualByComparingTo("0.00");

        // Total deductions = 9.00 + 21.75 + 100.00 + 169.25 = 300.00; Net = 0.00
        assertThat(item.getTotalDeductions()).isEqualByComparingTo("300.00");
        assertThat(item.getNetPay()).isEqualByComparingTo("0.00");
        assertThat(result.appliedAdvanceAmounts().get(adv1)).isEqualByComparingTo("100.00");
        assertThat(result.appliedAdvanceAmounts().get(adv2)).isEqualByComparingTo("169.25");
        assertThat(item.getLineItems())
                .anySatisfy(line -> {
                    assertThat(line.conceptCode()).isEqualTo(PayrollConceptCode.SALARY_ADVANCE);
                    assertThat(line.amount()).isEqualByComparingTo("169.25");
                    assertThat(line.description()).contains("parcial");
                });
    }
}
