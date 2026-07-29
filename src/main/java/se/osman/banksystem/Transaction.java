package se.osman.banksystem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * An immutable entry in an account's history.
 *
 * @param type         what kind of transaction this is
 * @param amount       the (always positive) amount moved
 * @param timestamp    when the transaction was booked
 * @param description  a human readable description
 * @param balanceAfter the account balance after the transaction
 */
public record Transaction(TransactionType type,
                          BigDecimal amount,
                          LocalDateTime timestamp,
                          String description,
                          BigDecimal balanceAfter) {

    public Transaction {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(balanceAfter, "balanceAfter");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive");
        }
        description = description == null ? "" : description;
    }
}
