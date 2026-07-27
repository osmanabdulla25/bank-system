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
}
