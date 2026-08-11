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

    /** Computes the two IBAN check digits for a Swedish BBAN. */
    static String checkDigits(String bban) {
        int remainder = mod97(bban + COUNTRY_CODE + "00");
        return String.format("%02d", 98 - remainder);
    }

    /** Returns {@code true} if the IBAN has the right shape and check digits. */
    public static boolean isValid(String iban) {
        if (iban == null) {
            return false;
        }
        String compact = iban.replace(" ", "").toUpperCase();
        if (compact.length() != LENGTH || !compact.startsWith(COUNTRY_CODE)
                || !compact.substring(2).chars().allMatch(Character::isDigit)) {
            return false;
        }
        return mod97(compact.substring(4) + compact.substring(0, 4)) == 1;
    }

    private static int mod97(String value) {
        StringBuilder numeric = new StringBuilder();
        for (char c : value.toCharArray()) {
            numeric.append(Character.isLetter(c) ? String.valueOf(c - 'A' + 10) : String.valueOf(c));
        }
        return new BigInteger(numeric.toString()).mod(BigInteger.valueOf(97)).intValue();
    }

    /** Generates the next unique account number. */
    public String next() {
        String serial = String.format("%016d", sequence.getAndIncrement());
        String accountNumber = serial + PersonalNumberValidator.luhnCheckDigit(serial);
        String bban = BANK_CODE + accountNumber;
        return COUNTRY_CODE + checkDigits(bban) + bban;
    }

    /** Formats an IBAN in groups of four for display, e.g. {@code SE45 9170 ...}. */
    public static String format(String iban) {
        String compact = iban.replace(" ", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < compact.length(); i += 4) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(compact, i, Math.min(i + 4, compact.length()));
        }
        return sb.toString();
    }
}
