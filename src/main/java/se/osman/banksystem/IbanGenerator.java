package se.osman.banksystem;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Generates Swedish-style IBANs: {@code SE} + two ISO 7064 (mod 97) check
 * digits + a three-digit bank code + a 17-digit account number whose last
 * digit is a Luhn check digit. Total length is 24 characters, just like a
 * real Swedish IBAN.
 */
public class IbanGenerator {

    public static final String COUNTRY_CODE = "SE";
    public static final int LENGTH = 24;
    private static final String BANK_CODE = "917";

    private final AtomicLong sequence;

    public IbanGenerator() {
        this(1);
    }

    public IbanGenerator(long firstSerial) {
        if (firstSerial < 0) {
            throw new IllegalArgumentException("Serial must not be negative");
        }
        this.sequence = new AtomicLong(firstSerial);
    }
}
