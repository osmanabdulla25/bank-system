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
}
