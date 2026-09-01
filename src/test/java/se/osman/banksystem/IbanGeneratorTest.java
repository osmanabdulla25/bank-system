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
}
