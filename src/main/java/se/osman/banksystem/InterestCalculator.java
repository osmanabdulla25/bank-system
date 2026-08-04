package se.osman.banksystem;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Interest calculations with monthly compounding. Rates are given as
 * annual fractions, so 3.5 % is passed as {@code 0.035}.
 */
public final class InterestCalculator {

    private static final MathContext PRECISION = MathContext.DECIMAL64;
    private static final BigDecimal MONTHS_PER_YEAR = BigDecimal.valueOf(12);

    private InterestCalculator() {
    }
}
