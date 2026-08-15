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
}
