package se.osman.banksystem;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

/**
 * Stores salted SHA-256 hashes of account PINs and locks an account after
 * three failed attempts in a row. PINs are never stored in clear text.
 */
public class PinAuthenticator {

    public static final int MAX_ATTEMPTS = 3;

    private final Map<String, Credential> credentials = new HashMap<>();
    private final SecureRandom random = new SecureRandom();

    private static final class Credential {
        private final byte[] salt;
        private final String hash;
        private int failedAttempts;

        private Credential(byte[] salt, String hash) {
            this.salt = salt;
            this.hash = hash;
        }
    }

    /**
     * Sets (or replaces) the PIN for an account and resets any lockout.
     *
     * @throws IllegalArgumentException if the PIN is not exactly four digits
     */
    public void setPin(String accountNumber, String pin) {
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be exactly four digits");
        }
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        credentials.put(accountNumber, new Credential(salt, hash(salt, pin)));
    }

    private static String hash(byte[] salt, String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return HexFormat.of().formatHex(digest.digest(pin.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /**
     * Checks a PIN. A correct PIN resets the failure counter.
     *
     * @return {@code true} if the PIN was correct
     * @throws IllegalStateException if the account is locked or has no PIN
     */
    public boolean authenticate(String accountNumber, String pin) {
        Credential credential = credentials.get(accountNumber);
        if (credential == null) {
            throw new IllegalStateException("No PIN set for " + accountNumber);
        }
        if (credential.failedAttempts >= MAX_ATTEMPTS) {
            throw new IllegalStateException("Account " + accountNumber + " is locked");
        }
        String candidate = hash(credential.salt, pin == null ? "" : pin);
        boolean ok = MessageDigest.isEqual(
                candidate.getBytes(StandardCharsets.UTF_8),
                credential.hash.getBytes(StandardCharsets.UTF_8));
        credential.failedAttempts = ok ? 0 : credential.failedAttempts + 1;
        return ok;
    }

    public boolean isLocked(String accountNumber) {
        Credential credential = credentials.get(accountNumber);
        return credential != null && credential.failedAttempts >= MAX_ATTEMPTS;
    }

    public int remainingAttempts(String accountNumber) {
        Credential credential = credentials.get(accountNumber);
        return credential == null ? 0 : Math.max(0, MAX_ATTEMPTS - credential.failedAttempts);
    }

    /** Lifts a lockout, e.g. after the customer has identified at the branch office. */
    public void unlock(String accountNumber) {
        Credential credential = credentials.get(accountNumber);
        if (credential != null) {
            credential.failedAttempts = 0;
        }
    }
}
