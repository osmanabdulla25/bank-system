package se.osman.banksystem;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

/**
 * A savings account that earns interest but cannot be overdrawn and
 * only allows a limited number of withdrawals per calendar month.
 */
public class SavingsAccount extends Account {

    public static final int DEFAULT_WITHDRAWALS_PER_MONTH = 3;

    private final BigDecimal annualInterestRate;
    private final int maxWithdrawalsPerMonth;

    public SavingsAccount(String number, Customer owner, BigDecimal annualInterestRate) {
        this(number, owner, annualInterestRate, DEFAULT_WITHDRAWALS_PER_MONTH);
    }

    public SavingsAccount(String number, Customer owner, BigDecimal annualInterestRate,
                          int maxWithdrawalsPerMonth) {
        super(number, owner);
        Objects.requireNonNull(annualInterestRate, "annualInterestRate");
        if (annualInterestRate.signum() < 0) {
            throw new IllegalArgumentException("Interest rate must not be negative");
        }
        if (maxWithdrawalsPerMonth < 1) {
            throw new IllegalArgumentException("At least one withdrawal per month must be allowed");
        }
        this.annualInterestRate = annualInterestRate;
        this.maxWithdrawalsPerMonth = maxWithdrawalsPerMonth;
    }

    @Override
    public String getTypeName() {
        return "Savings";
    }

    @Override
    protected void checkWithdrawal(BigDecimal amount) throws InsufficientFundsException {
        if (amount.compareTo(getBalance()) > 0) {
            throw new InsufficientFundsException(getNumber(), amount, getBalance());
        }
        if (withdrawalsThisMonth() >= maxWithdrawalsPerMonth) {
            throw new IllegalStateException("Monthly withdrawal limit of "
                    + maxWithdrawalsPerMonth + " reached for " + getNumber());
        }
    }

    /** Number of debit transactions booked during the current month. */
    public long withdrawalsThisMonth() {
        YearMonth now = YearMonth.now();
        return getTransactions().stream()
                .filter(t -> t.type().isDebit())
                .filter(t -> YearMonth.from(t.timestamp()).equals(now))
                .count();
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public int getMaxWithdrawalsPerMonth() {
        return maxWithdrawalsPerMonth;
    }

    /**
     * Books one month of interest on the current balance.
     *
     * @return the interest that was added (zero if nothing was added)
     */
    public BigDecimal applyMonthlyInterest() {
        BigDecimal interest = InterestCalculator.monthlyInterest(getBalance(), annualInterestRate);
        if (interest.signum() > 0) {
            credit(TransactionType.INTEREST, interest, "Monthly interest");
        }
        return interest;
    }
}
