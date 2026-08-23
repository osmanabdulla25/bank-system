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

    private void registerCustomer() {
        String name = prompt("Full name");
        String personalNumber = prompt("Personal number (YYMMDD-NNNN)");
        Customer customer = bank.registerCustomer(name, personalNumber);
        out.println("Registered " + customer);
    }

    private void openAccount() {
        String customerId = prompt("Customer id");
        String type = prompt("Account type (1 = savings, 2 = checking)");
        Account account = switch (type) {
            case "1" -> bank.openSavingsAccount(customerId);
            case "2" -> bank.openCheckingAccount(customerId, promptAmount("Overdraft limit"));
            default -> throw new IllegalArgumentException("Unknown account type: " + type);
        };
        while (true) {
            try {
                pins.setPin(account.getNumber(), prompt("Choose a 4-digit PIN"));
                break;
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
        out.println("Opened " + account.getTypeName() + " account " + IbanGenerator.format(account.getNumber()));
    }

    private boolean authenticate(String accountNumber) {
        try {
            if (pins.authenticate(accountNumber, prompt("PIN"))) {
                return true;
            }
            out.println("Wrong PIN. Attempts left: " + pins.remainingAttempts(accountNumber));
        } catch (IllegalStateException e) {
            out.println(e.getMessage());
        }
        return false;
    }

    private void deposit() {
        String number = promptAccount("Account number");
        bank.deposit(number, promptAmount("Amount"));
        out.println("New balance: " + StatementPrinter.formatMoney(bank.findAccount(number).getBalance()));
    }

    private void withdraw() throws InsufficientFundsException {
        String number = bank.findAccount(promptAccount("Account number")).getNumber();
        if (!authenticate(number)) {
            return;
        }
        bank.withdraw(number, promptAmount("Amount"));
        out.println("New balance: " + StatementPrinter.formatMoney(bank.findAccount(number).getBalance()));
    }

    private void transfer() throws InsufficientFundsException {
        String from = bank.findAccount(promptAccount("From account")).getNumber();
        if (!authenticate(from)) {
            return;
        }
        String to = promptAccount("To account");
        BigDecimal amount = promptAmount("Amount");
        bank.transfer(from, to, amount);
        out.println("Transferred " + StatementPrinter.formatMoney(amount) + " to " + IbanGenerator.format(to));
    }

    private void showStatement() {
        Account account = bank.findAccount(promptAccount("Account number"));
        if (authenticate(account.getNumber())) {
            out.print(printer.print(account));
        }
    }

    private void listAccounts() {
        Customer customer = bank.findCustomer(prompt("Customer id"));
        List<Account> accounts = bank.accountsFor(customer.getId());
        if (accounts.isEmpty()) {
            out.println(customer.getName() + " has no accounts.");
        }
        for (Account account : accounts) {
            out.printf("  %-9s %s  %s%n", account.getTypeName(),
                    IbanGenerator.format(account.getNumber()),
                    StatementPrinter.formatMoney(account.getBalance()));
        }
    }

    private void printMenu() {
        out.println();
        out.println("=== " + bank.getName() + " ===");
        out.println("1. Register customer");
        out.println("2. Open account");
        out.println("3. Deposit");
        out.println("4. Withdraw");
        out.println("5. Transfer");
        out.println("6. Show statement");
        out.println("7. List customer accounts");
        out.println("8. Apply monthly interest");
        out.println("0. Exit");
    }

    /** Runs the menu loop until the user exits or input ends. */
    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            out.print("> ");
            if (!in.hasNextLine()) {
                break;
            }
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> registerCustomer();
                    case "2" -> openAccount();
                    case "3" -> deposit();
                    case "4" -> withdraw();
                    case "5" -> transfer();
                    case "6" -> showStatement();
                    case "7" -> listAccounts();
                    case "8" -> out.println("Interest paid: "
                            + StatementPrinter.formatMoney(bank.applyMonthlyInterest()));
                    case "0" -> running = false;
                    default -> out.println("Unknown option: " + choice);
                }
            } catch (NoSuchElementException e) {
                running = false;
            } catch (InsufficientFundsException | RuntimeException e) {
                out.println("Error: " + e.getMessage());
            }
        }
        out.println("Goodbye!");
    }

    public static void main(String[] args) {
        BankApp app = new BankApp(new Bank("Osman Bank"), new PinAuthenticator(),
                new Scanner(System.in), System.out);
        app.run();
    }
}
