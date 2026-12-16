package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;

/**
 * Parameterized progressive ISR withholding tables for El Salvador.
 * Default tables reflect the $550.00 monthly / $275.00 biweekly exempt threshold.
 */
public final class ElSalvadorTaxTables {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private final List<TaxBracket> monthlyBrackets;
    private final List<TaxBracket> biweeklyBrackets;

    public ElSalvadorTaxTables(List<TaxBracket> monthlyBrackets, List<TaxBracket> biweeklyBrackets) {
        Objects.requireNonNull(monthlyBrackets, "monthlyBrackets cannot be null");
        Objects.requireNonNull(biweeklyBrackets, "biweeklyBrackets cannot be null");
        if (monthlyBrackets.isEmpty() || biweeklyBrackets.isEmpty()) {
            throw new IllegalArgumentException("Tax tables cannot be empty");
        }
        this.monthlyBrackets = List.copyOf(monthlyBrackets);
        this.biweeklyBrackets = List.copyOf(biweeklyBrackets);
    }

    public static ElSalvadorTaxTables elSalvadorDefault() {
        List<TaxBracket> monthly = List.of(
                new TaxBracket(new BigDecimal("0.00"), new BigDecimal("550.00"), new BigDecimal("0.00"), new BigDecimal("0.00")),
                new TaxBracket(new BigDecimal("550.00"), new BigDecimal("895.24"), new BigDecimal("0.10"), new BigDecimal("17.67")),
                new TaxBracket(new BigDecimal("895.24"), new BigDecimal("2038.10"), new BigDecimal("0.20"), new BigDecimal("60.00")),
                new TaxBracket(new BigDecimal("2038.10"), null, new BigDecimal("0.30"), new BigDecimal("288.57"))
        );

        List<TaxBracket> biweekly = List.of(
                new TaxBracket(new BigDecimal("0.00"), new BigDecimal("275.00"), new BigDecimal("0.00"), new BigDecimal("0.00")),
                new TaxBracket(new BigDecimal("275.00"), new BigDecimal("447.62"), new BigDecimal("0.10"), new BigDecimal("8.83")),
                new TaxBracket(new BigDecimal("447.62"), new BigDecimal("1019.05"), new BigDecimal("0.20"), new BigDecimal("30.00")),
                new TaxBracket(new BigDecimal("1019.05"), null, new BigDecimal("0.30"), new BigDecimal("144.28"))
        );

        return new ElSalvadorTaxTables(monthly, biweekly);
    }

    public BigDecimal calculateIsr(BigDecimal taxableBase, PayrollFrequency frequency) {
        Objects.requireNonNull(taxableBase, "taxableBase cannot be null");
        Objects.requireNonNull(frequency, "frequency cannot be null");

        if (taxableBase.compareTo(BigDecimal.ZERO) <= 0) {
            return ZERO;
        }

        List<TaxBracket> brackets = frequency == PayrollFrequency.MONTHLY
                ? monthlyBrackets
                : biweeklyBrackets;

        for (TaxBracket bracket : brackets) {
            if (bracket.matches(taxableBase)) {
                return bracket.computeTax(taxableBase);
            }
        }
        return ZERO;
    }

    public List<TaxBracket> getMonthlyBrackets() {
        return monthlyBrackets;
    }

    public List<TaxBracket> getBiweeklyBrackets() {
        return biweeklyBrackets;
    }
}
