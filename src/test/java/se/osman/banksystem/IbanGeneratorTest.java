package se.osman.banksystem;

import static se.osman.banksystem.Assert.assertEquals;
import static se.osman.banksystem.Assert.assertFalse;
import static se.osman.banksystem.Assert.assertTrue;

public class IbanGeneratorTest {

    static void generatedNumbersAreValidAndUnique() {
        IbanGenerator generator = new IbanGenerator();
        String first = generator.next();
        String second = generator.next();
        assertEquals(IbanGenerator.LENGTH, first.length());
        assertTrue(first.startsWith("SE"), "should start with SE");
        assertTrue(IbanGenerator.isValid(first), "first should be valid");
        assertTrue(IbanGenerator.isValid(IbanGenerator.format(second)), "formatted should be valid");
        assertFalse(first.equals(second), "numbers should be unique");
    }

    static void detectsTyposAndValidatesRealIban() {
        assertTrue(IbanGenerator.isValid("SE45 5000 0000 0583 9825 7466"), "published example IBAN");
        assertFalse(IbanGenerator.isValid("SE45 5000 0000 0583 9825 7467"), "changed last digit");
        assertFalse(IbanGenerator.isValid("SE45"), "too short");
    }

    static void run() {
        Assert.test("generated IBANs are valid", IbanGeneratorTest::generatedNumbersAreValidAndUnique);
        Assert.test("IBAN validation catches typos", IbanGeneratorTest::detectsTyposAndValidatesRealIban);
    }
}
