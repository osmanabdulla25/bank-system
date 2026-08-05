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

    /** Converts an annual nominal rate to the corresponding monthly rate. */
    public static BigDecimal monthlyRate(BigDecimal annualRate) {
        Objects.requireNonNull(annualRate, "annualRate");
        if (annualRate.signum() < 0) {
            throw new IllegalArgumentException("Interest rate must not be negative");
        }
        return annualRate.divide(MONTHS_PER_YEAR, PRECISION);
    }

    /**
     * Interest earned on a balance during one month, rounded to öre.
     * Negative balances earn no interest.
     */
    public static BigDecimal monthlyInterest(BigDecimal balance, BigDecimal annualRate) {
        if (balance.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return balance.multiply(monthlyRate(annualRate), PRECISION)
                .setScale(2, RoundingMode.HALF_EVEN);
    }

    /**
     * Future value of a principal after the given number of months,
     * compounded monthly: {@code P * (1 + r/12)^months}.
     */
    public static BigDecimal compound(BigDecimal principal, BigDecimal annualRate, int months) {
        if (months < 0) {
            throw new IllegalArgumentException("Months must not be negative");
        }
        BigDecimal factor = BigDecimal.ONE.add(monthlyRate(annualRate)).pow(months, PRECISION);
        return principal.multiply(factor, PRECISION).setScale(2, RoundingMode.HALF_EVEN);
    }
}
