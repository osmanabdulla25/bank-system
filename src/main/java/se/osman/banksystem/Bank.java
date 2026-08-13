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
}
