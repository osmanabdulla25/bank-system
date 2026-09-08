package se.osman.banksystem;

import static se.osman.banksystem.Assert.assertEquals;
import static se.osman.banksystem.Assert.assertFalse;
import static se.osman.banksystem.Assert.assertThrows;
import static se.osman.banksystem.Assert.assertTrue;

public class PinAuthenticatorTest {

    static void correctPinAuthenticates() {
        PinAuthenticator pins = new PinAuthenticator();
        pins.setPin("SE01", "1234");
        assertTrue(pins.authenticate("SE01", "1234"), "correct PIN");
        assertFalse(pins.authenticate("SE01", "4321"), "wrong PIN");
        assertThrows(IllegalArgumentException.class, () -> pins.setPin("SE01", "12a4"));
    }

    static void locksAfterThreeFailures() {
        PinAuthenticator pins = new PinAuthenticator();
        pins.setPin("SE01", "1234");
        for (int i = 0; i < PinAuthenticator.MAX_ATTEMPTS; i++) {
            assertFalse(pins.authenticate("SE01", "0000"), "wrong PIN " + i);
        }
        assertTrue(pins.isLocked("SE01"), "should be locked");
        assertThrows(IllegalStateException.class, () -> pins.authenticate("SE01", "1234"));
    }
}
