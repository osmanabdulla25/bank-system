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

    /**
     * Deposits money into the account.
     *
     * @throws IllegalArgumentException if the amount is not positive
     */
    public void deposit(BigDecimal amount) {
        credit(TransactionType.DEPOSIT, amount, "Deposit");
    }

    void credit(TransactionType type, BigDecimal amount, String description) {
        ensureActive();
        BigDecimal value = normalize(amount);
        balance = balance.add(value);
        transactions.add(new Transaction(type, value, LocalDateTime.now(), description, balance));
    }

    /** Validates that an amount is positive and rounds it to whole öre. */
    protected static BigDecimal normalize(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        return amount.setScale(2, RoundingMode.HALF_EVEN);
    }

    private void ensureActive() {
        if (frozen) {
            throw new IllegalStateException("Account " + number + " is frozen");
        }
    }

    /**
     * Checks whether the given amount may be withdrawn right now.
     *
     * @throws InsufficientFundsException if the account cannot cover the amount
     */
    protected abstract void checkWithdrawal(BigDecimal amount) throws InsufficientFundsException;

    /**
     * Withdraws money from the account.
     *
     * @throws InsufficientFundsException if the account cannot cover the amount
     */
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        debit(TransactionType.WITHDRAWAL, amount, "Withdrawal");
    }

    void debit(TransactionType type, BigDecimal amount, String description)
            throws InsufficientFundsException {
        ensureActive();
        BigDecimal value = normalize(amount);
        checkWithdrawal(value);
        balance = balance.subtract(value);
        transactions.add(new Transaction(type, value, LocalDateTime.now(), description, balance));
    }

    /**
     * Undoes the most recent transaction. Used by {@link Bank} to roll back a
     * half-finished transfer, so the history looks as if it never happened.
     */
    void revertLast() {
        if (transactions.isEmpty()) {
            throw new IllegalStateException("Nothing to revert on " + number);
        }
        Transaction last = transactions.remove(transactions.size() - 1);
        balance = last.type().isDebit()
                ? balance.add(last.amount())
                : balance.subtract(last.amount());
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void freeze() {
        frozen = true;
    }

    public void unfreeze() {
        frozen = false;
    }

    @Override
    public String toString() {
        return getTypeName() + " " + number + " (" + owner.getName() + "): " + balance.toPlainString();
    }
}
