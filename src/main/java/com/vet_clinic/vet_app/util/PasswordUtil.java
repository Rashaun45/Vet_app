package com.vet_clinic.vet_app.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Password helpers. A password is never stored: we store a random salt and the
 * SHA-256 hash of (salt + password). The same salt + password always gives the same hash,
 * so a login attempt can be checked without knowing the real password.
 * This is the same calculation as MySQL's SHA2(CONCAT(salt, password), 256).
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
        // utility class: no instances
    }

    /** A new random salt: 32 hex characters (fits the password_salt column). */
    public static String newSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    /** SHA-256 of (salt + password) as 64 hex characters (fits the password_hash column). */
    public static String hash(String salt, String password) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] digest = sha256.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // every Java installation has SHA-256, so this cannot really happen
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /** True when salt + password gives the stored hash. */
    public static boolean matches(String salt, String password, String storedHash) {
        byte[] expected = hash(salt, password).getBytes(StandardCharsets.UTF_8);
        byte[] actual = storedHash == null ? new byte[0] : storedHash.toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);   // constant-time comparison
    }
}