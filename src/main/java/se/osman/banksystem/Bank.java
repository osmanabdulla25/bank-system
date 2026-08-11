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
}
