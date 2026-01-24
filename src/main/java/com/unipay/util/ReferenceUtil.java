package com.unipay.util;

import java.util.UUID;

public class ReferenceUtil {
    private ReferenceUtil() {
    }

    public static String generateReference() {
        String raw = UUID.randomUUID().toString().replace("-", "");
        return "UPY-" + raw.substring(0, 12).toUpperCase();
    }

    public static String generateReference(String prefix) {
        String safePrefix = prefix == null || prefix.trim().isEmpty() ? "UPY" : prefix.trim().toUpperCase();
        String raw = UUID.randomUUID().toString().replace("-", "");
        return safePrefix + "-" + raw.substring(0, 12).toUpperCase();
    }

    public static String generateTopupReference() {
        String raw = UUID.randomUUID().toString().replace("-", "");
        return "TOPUP-" + raw.substring(0, 10).toUpperCase();
    }
}
