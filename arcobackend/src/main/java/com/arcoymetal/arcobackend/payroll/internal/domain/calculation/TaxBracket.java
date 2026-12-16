package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record TaxBracket(
        BigDecimal lowerBoundExclusive,
        BigDecimal upperBoundInclusive,
        BigDecimal rate,
        BigDecimal fixedFee
) {

    public TaxBracket {
        Objects.requireNonNull(lowerBoundExclusive, "lowerBoundExclusive cannot be null");
        Objects.requireNonNull(rate, "rate cannot be null");
        Objects.requireNonNull(fixedFee, "fixedFee cannot be null");
        if (lowerBoundExclusive.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("lowerBoundExclusive cannot be negative");
        }
        if (upperBoundInclusive != null && upperBoundInclusive.compareTo(lowerBoundExclusive) <= 0) {
            throw new IllegalArgumentException("upperBoundInclusive must be greater than lowerBoundExclusive");
        }
        if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("rate must be between 0 and 1");
        }
        if (fixedFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("fixedFee cannot be negative");
        }
    }

    public boolean matches(BigDecimal taxableBase) {
        boolean aboveLower = taxableBase.compareTo(lowerBoundExclusive) > 0;
        boolean withinUpper = upperBoundInclusive == null || taxableBase.compareTo(upperBoundInclusive) <= 0;
        return aboveLower && withinUpper;
    }

    public BigDecimal computeTax(BigDecimal taxableBase) {
        if (rate.compareTo(BigDecimal.ZERO) == 0 && fixedFee.compareTo(BigDecimal.ZERO) == 0) {
            return new BigDecimal("0.00");
        }
        BigDecimal excess = taxableBase.subtract(lowerBoundExclusive);
        if (excess.compareTo(BigDecimal.ZERO) < 0) {
            excess = BigDecimal.ZERO;
        }
        return excess.multiply(rate)
                .add(fixedFee)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
