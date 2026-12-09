package com.group9.project1;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * Stores passwords using PBKDF2 instead of plain text.
 *
 * A random salt is generated for every password. The stored value contains:
 * algorithm:iterations:salt:derived-key
 * PBKDF2 repeatedly hashes the password together with the salt, making
 * brute-force attacks much more expensive.
 */
public final class PasswordUtil {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private PasswordUtil() {
    }

    public static String hash(char[] password) {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] derivedKey = deriveKey(password, salt);
        Arrays.fill(password, '\0');

        return ALGORITHM + ":" + ITERATIONS + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(derivedKey);
    }

    public static boolean verify(char[] password, String storedHash) {
        try {
            String[] parts = storedHash.split(":", 4);
            if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedKey = Base64.getDecoder().decode(parts[3]);
            byte[] actualKey = deriveKey(password, salt, iterations);

            if (actualKey.length != expectedKey.length) {
                return false;
            }

            int difference = 0;
            for (int index = 0; index < actualKey.length; index++) {
                difference |= actualKey[index] ^ expectedKey[index];
            }
            return difference == 0;
        } catch (Exception exception) {
            return false;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static byte[] deriveKey(char[] password, byte[] salt) {
        return deriveKey(password, salt, ITERATIONS);
    }

    private static byte[] deriveKey(char[] password, byte[] salt, int iterations) {
        PBEKeySpec specification = new PBEKeySpec(password, salt, iterations, KEY_LENGTH);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(specification).getEncoded();
        } catch (Exception exception) {
            throw new IllegalStateException("Password hashing is not available", exception);
        } finally {
            specification.clearPassword();
        }
    }
}

