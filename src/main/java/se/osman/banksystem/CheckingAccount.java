package se.osman.banksystem;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * An everyday account that may go below zero down to an agreed overdraft limit.
 */
public class CheckingAccount extends Account {

    private final BigDecimal overdraftLimit;

    public CheckingAccount(String number, Customer owner, BigDecimal overdraftLimit) {
        super(number, owner);
        Objects.requireNonNull(overdraftLimit, "overdraftLimit");
        if (overdraftLimit.signum() < 0) {
            throw new IllegalArgumentException("Overdraft limit must not be negative");
        }
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String getTypeName() {
        return "Checking";
    }

    @Override
    protected void checkWithdrawal(BigDecimal amount) throws InsufficientFundsException {
        if (amount.compareTo(availableFunds()) > 0) {
            throw new InsufficientFundsException(getNumber(), amount, availableFunds());
        }
    }

    /** Balance plus whatever is left of the overdraft. */
    public BigDecimal availableFunds() {
        return getBalance().add(overdraftLimit);
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    /** Returns {@code true} if the account currently uses its overdraft. */
    public boolean isOverdrawn() {
        return getBalance().signum() < 0;
    }
}
