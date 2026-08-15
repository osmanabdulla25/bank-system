package se.osman.banksystem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The central service of the bank: registers customers, opens and closes
 * accounts and moves money between them. All public operations are
 * synchronized so a single {@code Bank} can be shared between threads.
 */
public class Bank {

    public static final BigDecimal DEFAULT_SAVINGS_RATE = new BigDecimal("0.025");

    private final String name;
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final IbanGenerator ibanGenerator;
    private int nextCustomerId = 1;

    public Bank(String name) {
        this(name, new IbanGenerator());
    }

    public Bank(String name, IbanGenerator ibanGenerator) {
        this.name = Objects.requireNonNull(name, "name");
        this.ibanGenerator = Objects.requireNonNull(ibanGenerator, "ibanGenerator");
    }

    public String getName() {
        return name;
    }

    /**
     * Registers a new customer after validating the personal number.
     *
     * @throws IllegalArgumentException if the personal number is invalid or already registered
     */
    public synchronized Customer registerCustomer(String customerName, String personalNumber) {
        String validated = PersonalNumberValidator.requireValid(personalNumber);
        boolean exists = customers.values().stream()
                .anyMatch(c -> c.getPersonalNumber().equals(validated));
        if (exists) {
            throw new IllegalArgumentException("A customer with personal number " + validated + " already exists");
        }
        Customer customer = new Customer(String.format("C%04d", nextCustomerId++), customerName, validated);
        customers.put(customer.getId(), customer);
        return customer;
    }

    public synchronized Customer findCustomer(String customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Unknown customer: " + customerId);
        }
        return customer;
    }

    public synchronized SavingsAccount openSavingsAccount(String customerId) {
        return openSavingsAccount(customerId, DEFAULT_SAVINGS_RATE);
    }

    public synchronized SavingsAccount openSavingsAccount(String customerId, BigDecimal annualRate) {
        SavingsAccount account = new SavingsAccount(ibanGenerator.next(), findCustomer(customerId), annualRate);
        accounts.put(account.getNumber(), account);
        return account;
    }

    public synchronized CheckingAccount openCheckingAccount(String customerId, BigDecimal overdraftLimit) {
        CheckingAccount account = new CheckingAccount(ibanGenerator.next(), findCustomer(customerId), overdraftLimit);
        accounts.put(account.getNumber(), account);
        return account;
    }

    /**
     * Looks up an open account. Spaces in the number are ignored so that
     * formatted IBANs can be used directly.
     *
     * @throws AccountNotFoundException if no such account is open
     */
    public synchronized Account findAccount(String accountNumber) {
        String key = accountNumber == null ? "" : accountNumber.replace(" ", "").toUpperCase();
        Account account = accounts.get(key);
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    public synchronized List<Account> accountsFor(String customerId) {
        List<Account> result = new ArrayList<>();
        for (Account account : accounts.values()) {
            if (account.getOwner().getId().equals(customerId)) {
                result.add(account);
            }
        }
        return result;
    }

    public synchronized void deposit(String accountNumber, BigDecimal amount) {
        findAccount(accountNumber).deposit(amount);
    }

    public synchronized void withdraw(String accountNumber, BigDecimal amount)
            throws InsufficientFundsException {
        findAccount(accountNumber).withdraw(amount);
    }

    /**
     * Moves money between two accounts. The operation is atomic: if the
     * deposit on the receiving side fails, the withdrawal is rolled back and
     * neither account is changed.
     *
     * @throws InsufficientFundsException if the source account cannot cover the amount
     * @throws AccountNotFoundException   if either account does not exist
     */
    public synchronized void transfer(String fromNumber, String toNumber, BigDecimal amount)
            throws InsufficientFundsException {
        Account from = findAccount(fromNumber);
        Account to = findAccount(toNumber);
        if (from == to) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        from.debit(TransactionType.TRANSFER_OUT, amount, "Transfer to " + to.getNumber());
        try {
            to.credit(TransactionType.TRANSFER_IN, amount, "Transfer from " + from.getNumber());
        } catch (RuntimeException e) {
            from.revertLast();
            throw e;
        }
    }

    /**
     * Closes an account. Only accounts with a zero balance can be closed.
     */
    public synchronized void closeAccount(String accountNumber) {
        Account account = findAccount(accountNumber);
        if (account.getBalance().signum() != 0) {
            throw new IllegalStateException("Balance must be zero before closing, is "
                    + account.getBalance().toPlainString());
        }
        accounts.remove(account.getNumber());
    }

    public synchronized void freezeAccount(String accountNumber) {
        findAccount(accountNumber).freeze();
    }

    /**
     * Books one month of interest on every savings account.
     *
     * @return the total interest paid out
     */
    public synchronized BigDecimal applyMonthlyInterest() {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Account account : accounts.values()) {
            if (account instanceof SavingsAccount savings && !savings.isFrozen()) {
                total = total.add(savings.applyMonthlyInterest());
            }
        }
        return total;
    }

    /** Sum of all balances in the bank. */
    public synchronized BigDecimal totalBalance() {
        return accounts.values().stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }
}
