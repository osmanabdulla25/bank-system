package se.osman.banksystem;

/**
 * The kinds of transactions that can be recorded on an account.
 */
public enum TransactionType {
    DEPOSIT(false),
    WITHDRAWAL(true),
    TRANSFER_IN(false),
    TRANSFER_OUT(true),
    INTEREST(false);

    private final boolean debit;

    TransactionType(boolean debit) {
        this.debit = debit;
    }

    /** Returns {@code true} if this type of transaction reduces the balance. */
    public boolean isDebit() {
        return debit;
    }
}
