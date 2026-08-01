package se.osman.banksystem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base class for all account types. Keeps the balance and the full
 * transaction history; subclasses decide when a withdrawal is allowed.
 */
public abstract class Account {

    private final String number;
    private final Customer owner;
    private final List<Transaction> transactions = new ArrayList<>();
    private BigDecimal balance = BigDecimal.ZERO.setScale(2);
    private boolean frozen;

    protected Account(String number, Customer owner) {
        this.number = Objects.requireNonNull(number, "number");
        this.owner = Objects.requireNonNull(owner, "owner");
    }

    public String getNumber() {
        return number;
    }

    public Customer getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    /** Returns a read-only view of the transaction history, oldest first. */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** A short, human readable name of the account type, e.g. "Savings". */
    public abstract String getTypeName();
}
