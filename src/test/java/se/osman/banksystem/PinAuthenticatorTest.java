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
}
