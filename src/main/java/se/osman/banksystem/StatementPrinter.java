package se.osman.banksystem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Renders a plain-text account statement with all transactions.
 */
public class StatementPrinter {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String ROW_FORMAT = "%-16s  %-12s  %-30s  %14s  %14s%n";
    private static final int WIDTH = 92;

    /** Formats an amount like {@code 1,234.50 SEK}. */
    public static String formatMoney(BigDecimal amount) {
        return String.format(Locale.ROOT, "%,.2f SEK", amount);
    }

    private String header(Account account) {
        Customer owner = account.getOwner();
        return "=".repeat(WIDTH) + System.lineSeparator()
                + "ACCOUNT STATEMENT" + System.lineSeparator()
                + "Account:  " + account.getTypeName() + " " + IbanGenerator.format(account.getNumber())
                + System.lineSeparator()
                + "Owner:    " + owner.getName() + " (" + owner.getPersonalNumber() + ")"
                + System.lineSeparator()
                + "Date:     " + LocalDate.now() + System.lineSeparator()
                + "=".repeat(WIDTH) + System.lineSeparator();
    }

    /** Builds the complete statement for the given account. */
    public String print(Account account) {
        StringBuilder sb = new StringBuilder(header(account));
        sb.append(String.format(ROW_FORMAT, "Date", "Type", "Description", "Amount", "Balance"));
        sb.append("-".repeat(WIDTH)).append(System.lineSeparator());
        if (account.getTransactions().isEmpty()) {
            sb.append("No transactions yet.").append(System.lineSeparator());
        }
        for (Transaction t : account.getTransactions()) {
            BigDecimal signed = t.type().isDebit() ? t.amount().negate() : t.amount();
            sb.append(String.format(ROW_FORMAT,
                    t.timestamp().format(TIMESTAMP),
                    t.type(),
                    truncate(t.description(), 30),
                    formatMoney(signed),
                    formatMoney(t.balanceAfter())));
        }
        sb.append("-".repeat(WIDTH)).append(System.lineSeparator());
        sb.append("Closing balance: ").append(formatMoney(account.getBalance())).append(System.lineSeparator());
        return sb.toString();
    }

    private static String truncate(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
