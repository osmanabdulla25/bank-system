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

    /**
     * Returns {@code true} if the given string is a well-formed personal
     * number with a valid date and a correct check digit.
     */
    public static boolean isValid(String personalNumber) {
        if (personalNumber == null) {
            return false;
        }
        Matcher m = FORMAT.matcher(personalNumber.trim());
        if (!m.matches()) {
            return false;
        }
        String yy = m.group(2);
        String mm = m.group(3);
        String dd = m.group(4);
        String serial = m.group(5);
        if (!isValidDate(m.group(1), yy, mm, dd)) {
            return false;
        }
        String payload = yy + mm + dd + serial.substring(0, 3);
        return luhnCheckDigit(payload) == Character.digit(serial.charAt(3), 10);
    }

    /**
     * Validates the personal number and returns it trimmed.
     *
     * @throws IllegalArgumentException if the number is not valid
     */
    public static String requireValid(String personalNumber) {
        if (!isValid(personalNumber)) {
            throw new IllegalArgumentException("Invalid personal number: " + personalNumber);
        }
        return personalNumber.trim();
    }

    private static boolean isValidDate(String century, String yy, String mm, String dd) {
        int day = Integer.parseInt(dd);
        if (day > 60) {
            day -= 60;
        }
        int year = century != null
                ? Integer.parseInt(century + yy)
                : 2000 + Integer.parseInt(yy);
        try {
            LocalDate.of(year, Integer.parseInt(mm), day);
            return true;
        } catch (DateTimeException e) {
            return false;
        }
    }
}
