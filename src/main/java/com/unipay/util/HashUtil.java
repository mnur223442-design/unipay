package com.unipay.util;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtil {
    private HashUtil() {
    }

    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    public static String hashPassword(String input) {
        return BCrypt.hashpw(input, BCrypt.gensalt(12));
    }

    public static boolean verifyPassword(String input, String storedHash) {
        if (storedHash == null) {
            return false;
        }
        if (isBcryptHash(storedHash)) {
            return BCrypt.checkpw(input, storedHash);
        }
        return sha256(input).equals(storedHash);
    }

    public static boolean isBcryptHash(String hash) {
        return hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$");
    }
}
