package com.unipay.util;

import java.math.BigDecimal;
import java.util.Map;

public class ValidationUtil {
    private ValidationUtil() {
    }

    public static String require(Map<String, String> params, String key) {
        String value = params.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing field: " + key);
        }
        return value.trim();
    }

    public static String requireEmail(Map<String, String> params, String key) {
        String value = require(params, key);
        if (!value.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return value;
    }

    public static String requirePassword(Map<String, String> params, String key) {
        String value = require(params, key);
        if (value.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        return value;
    }

    public static String requirePhone(Map<String, String> params, String key) {
        String value = require(params, key);
        String digits = value.replaceAll("\\D", "");
        if (digits.length() < 7 || digits.length() > 15) {
            throw new IllegalArgumentException("Phone number must be 7 to 15 digits");
        }
        return value;
    }

    public static String requireMaxLength(String value, int max, String fieldName) {
        if (value.length() > max) {
            throw new IllegalArgumentException(fieldName + " is too long");
        }
        return value;
    }

    public static BigDecimal requirePositiveAmount(Map<String, String> params, String key) {
        String value = require(params, key);
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than 0");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Amount must be a valid number");
        }
    }

    public static boolean hasEmailDomain(String email, String domainSuffix) {
        if (email == null || domainSuffix == null) {
            return false;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedSuffix = domainSuffix.trim().toLowerCase();
        if (normalizedSuffix.isEmpty()) {
            return false;
        }
        if (!normalizedSuffix.startsWith("@")) {
            normalizedSuffix = "@" + normalizedSuffix;
        }
        return normalizedEmail.endsWith(normalizedSuffix);
    }
}
