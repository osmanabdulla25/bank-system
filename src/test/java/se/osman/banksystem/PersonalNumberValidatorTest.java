package se.osman.banksystem;

import static se.osman.banksystem.Assert.assertEquals;
import static se.osman.banksystem.Assert.assertFalse;
import static se.osman.banksystem.Assert.assertTrue;

public class PersonalNumberValidatorTest {

    static void acceptsValidNumbersInAllFormats() {
        assertTrue(PersonalNumberValidator.isValid("811228-9874"), "short with dash");
        assertTrue(PersonalNumberValidator.isValid("8112289874"), "short without dash");
        assertTrue(PersonalNumberValidator.isValid("19811228-9874"), "long with dash");
        assertTrue(PersonalNumberValidator.isValid("196408233234"), "long without dash");
    }

    static void rejectsWrongCheckDigitAndBadDates() {
        assertFalse(PersonalNumberValidator.isValid("811228-9875"), "wrong check digit");
        assertFalse(PersonalNumberValidator.isValid("811328-9874"), "month 13");
        assertFalse(PersonalNumberValidator.isValid("abc"), "garbage");
        assertFalse(PersonalNumberValidator.isValid(null), "null");
    }

    static void luhnCheckDigitMatchesKnownValue() {
        assertEquals(4, PersonalNumberValidator.luhnCheckDigit("811228987"));
        assertEquals(4, PersonalNumberValidator.luhnCheckDigit("640823323"));
    }

    static void run() {
        Assert.test("accepts valid personal numbers", PersonalNumberValidatorTest::acceptsValidNumbersInAllFormats);
        Assert.test("rejects invalid personal numbers", PersonalNumberValidatorTest::rejectsWrongCheckDigitAndBadDates);
        Assert.test("Luhn check digit", PersonalNumberValidatorTest::luhnCheckDigitMatchesKnownValue);
    }
}
