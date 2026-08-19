package se.osman.banksystem;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menu-driven console front end for the {@link Bank}.
 */
public class BankApp {

    private final Bank bank;
    private final PinAuthenticator pins;
    private final StatementPrinter printer = new StatementPrinter();
    private final Scanner in;
    private final PrintStream out;

    public BankApp(Bank bank, PinAuthenticator pins, Scanner in, PrintStream out) {
        this.bank = bank;
        this.pins = pins;
        this.in = in;
        this.out = out;
    }

    private String prompt(String label) {
        out.print(label + ": ");
        return in.nextLine().trim();
    }

    private BigDecimal promptAmount(String label) {
        String text = prompt(label).replace(" ", "").replace(',', '.');
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a valid amount: " + text);
        }
    }

    private String promptAccount(String label) {
        return prompt(label).replace(" ", "").toUpperCase();
    }
}
