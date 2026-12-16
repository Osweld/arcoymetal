package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;

class ElSalvadorTaxTablesTest {

    private final ElSalvadorTaxTables taxTables = ElSalvadorTaxTables.elSalvadorDefault();

    @Test
    void shouldExemptMonthlyTaxableBaseUpTo550() {
        assertThat(taxTables.calculateIsr(new BigDecimal("0.00"), PayrollFrequency.MONTHLY))
                .isEqualByComparingTo("0.00");
        assertThat(taxTables.calculateIsr(new BigDecimal("550.00"), PayrollFrequency.MONTHLY))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void shouldApplyMonthlyBracketsAbove550() {
        // Tramo II: (650.00 - 550.00) * 0.10 + 17.67 = 27.67
        assertThat(taxTables.calculateIsr(new BigDecimal("650.00"), PayrollFrequency.MONTHLY))
                .isEqualByComparingTo("27.67");

        // Tramo III: (1200.00 - 895.24) * 0.20 + 60.00 = 304.76 * 0.20 + 60.00 = 120.95
        assertThat(taxTables.calculateIsr(new BigDecimal("1200.00"), PayrollFrequency.MONTHLY))
                .isEqualByComparingTo("120.95");

        // Tramo IV: (2500.00 - 2038.10) * 0.30 + 288.57 = 461.90 * 0.30 + 288.57 = 427.14
        assertThat(taxTables.calculateIsr(new BigDecimal("2500.00"), PayrollFrequency.MONTHLY))
                .isEqualByComparingTo("427.14");
    }

    @Test
    void shouldExemptBiweeklyTaxableBaseUpTo275() {
        assertThat(taxTables.calculateIsr(new BigDecimal("275.00"), PayrollFrequency.BIWEEKLY))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void shouldApplyBiweeklyBracketsAbove275() {
        // Tramo II: (375.00 - 275.00) * 0.10 + 8.83 = 18.83
        assertThat(taxTables.calculateIsr(new BigDecimal("375.00"), PayrollFrequency.BIWEEKLY))
                .isEqualByComparingTo("18.83");

        // Tramo III: (600.00 - 447.62) * 0.20 + 30.00 = 152.38 * 0.20 + 30.00 = 60.48
        assertThat(taxTables.calculateIsr(new BigDecimal("600.00"), PayrollFrequency.BIWEEKLY))
                .isEqualByComparingTo("60.48");

        // Tramo IV: (1500.00 - 1019.05) * 0.30 + 144.28 = 480.95 * 0.30 + 144.28 = 288.57
        assertThat(taxTables.calculateIsr(new BigDecimal("1500.00"), PayrollFrequency.BIWEEKLY))
                .isEqualByComparingTo("288.57");
    }
}
