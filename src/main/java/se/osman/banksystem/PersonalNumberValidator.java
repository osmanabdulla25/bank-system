package se.osman.banksystem;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validates Swedish personal identity numbers (personnummer).
 * <p>
 * Accepted formats are {@code YYMMDD-NNNN}, {@code YYMMDDNNNN},
 * {@code YYYYMMDD-NNNN} and {@code YYYYMMDDNNNN}. The last digit is a
 * Luhn check digit calculated over the ten-digit form. Coordination
 * numbers (samordningsnummer, day + 60) are accepted as well.
 */
public final class PersonalNumberValidator {

    private static final Pattern FORMAT =
            Pattern.compile("^(\\d{2})?(\\d{2})(\\d{2})(\\d{2})[-+]?(\\d{4})$");

    private PersonalNumberValidator() {
    }

    /**
     * Calculates the Luhn (mod 10) check digit for a string of digits.
     * The rightmost digit gets weight 2, the next weight 1, and so on.
     *
     * @param digits the payload, without check digit
     * @return the check digit 0-9
     */
    static int luhnCheckDigit(String digits) {
        int sum = 0;
        boolean doubleIt = true;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = Character.digit(digits.charAt(i), 10);
            if (digit < 0) {
                throw new IllegalArgumentException("Not a digit: " + digits.charAt(i));
            }
            if (doubleIt) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleIt = !doubleIt;
        }
        return (10 - sum % 10) % 10;
    }
}
