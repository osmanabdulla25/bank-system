package se.osman.banksystem;

import java.math.BigDecimal;

/**
 * Thrown when a withdrawal or transfer would exceed the available funds.
 */
public class InsufficientFundsException extends Exception {

    private final String accountNumber;
    private final BigDecimal requested;
    private final BigDecimal available;

    public InsufficientFundsException(String accountNumber, BigDecimal requested, BigDecimal available) {
        super("Insufficient funds on " + accountNumber
                + ": requested " + requested.toPlainString()
                + ", available " + available.toPlainString());
        this.accountNumber = accountNumber;
        this.requested = requested;
        this.available = available;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getRequested() {
        return requested;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
