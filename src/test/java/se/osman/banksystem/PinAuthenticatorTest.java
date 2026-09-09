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

    static void successResetsCounterAndUnlockWorks() {
        PinAuthenticator pins = new PinAuthenticator();
        pins.setPin("SE01", "1234");
        pins.authenticate("SE01", "0000");
        assertEquals(2, pins.remainingAttempts("SE01"));
        pins.authenticate("SE01", "1234");
        assertEquals(3, pins.remainingAttempts("SE01"));
        for (int i = 0; i < 3; i++) {
            pins.authenticate("SE01", "0000");
        }
        pins.unlock("SE01");
        assertTrue(pins.authenticate("SE01", "1234"), "unlocked account accepts PIN");
    }

    static void run() {
        Assert.test("correct PIN authenticates", PinAuthenticatorTest::correctPinAuthenticates);
        Assert.test("lockout after three failures", PinAuthenticatorTest::locksAfterThreeFailures);
        Assert.test("success resets counter, unlock", PinAuthenticatorTest::successResetsCounterAndUnlockWorks);
    }
}
