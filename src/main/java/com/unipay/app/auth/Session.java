package com.unipay.app.auth;

public class Session {
    private final String token;
    private final int userId;
    private final String role;
    private final long expiresAt;

    public Session(String token, int userId, String role, long expiresAt) {
        this.token = token;
        this.userId = userId;
        this.role = role;
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public int getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    public long getExpiresAt() {
        return expiresAt;
    }
}
