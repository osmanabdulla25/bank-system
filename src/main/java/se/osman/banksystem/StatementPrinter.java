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
}
