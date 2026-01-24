package com.unipay.app.auth;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long DEFAULT_TTL_MS = 1000L * 60 * 60 * 8; // 8 hours

    private SessionManager() {
    }

    public static Session createSession(int userId, String role) {
        String token = generateToken();
        long expiresAt = System.currentTimeMillis() + DEFAULT_TTL_MS;
        Session session = new Session(token, userId, role, expiresAt);
        SESSIONS.put(token, session);
        return session;
    }

    public static Session validate(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        Session session = SESSIONS.get(token);
        if (session == null) {
            return null;
        }
        if (session.getExpiresAt() < System.currentTimeMillis()) {
            SESSIONS.remove(token);
            return null;
        }
        return session;
    }

    public static void remove(String token) {
        if (token != null) {
            SESSIONS.remove(token);
        }
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
