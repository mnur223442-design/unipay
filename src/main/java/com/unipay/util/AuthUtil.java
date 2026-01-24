package com.unipay.util;

import com.unipay.app.RequestContext;
import com.unipay.app.auth.Session;
import com.unipay.app.auth.SessionManager;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AuthUtil {
    private AuthUtil() {
    }

    public static Session requireSession(RequestContext context) {
        Session session = getSession(context);
        if (session == null) {
            throw new HttpException(401, "Missing or invalid auth token");
        }
        return session;
    }

    public static Session requireRole(RequestContext context, String role) {
        Session session = requireSession(context);
        if (!role.equalsIgnoreCase(session.getRole())) {
            throw new HttpException(403, "Forbidden: requires role " + role);
        }
        return session;
    }

    public static Session requireAnyRole(RequestContext context, String... roles) {
        Session session = requireSession(context);
        Set<String> allowed = new HashSet<>();
        Arrays.stream(roles).forEach(role -> allowed.add(role.toUpperCase()));
        if (!allowed.contains(session.getRole().toUpperCase())) {
            throw new HttpException(403, "Forbidden: insufficient role");
        }
        return session;
    }

    public static Session getSession(RequestContext context) {
        String token = extractToken(context);
        return SessionManager.validate(token);
    }

    public static String extractToken(RequestContext context) {
        String header = context.getHeader("X-Auth-Token");
        if (header != null && !header.trim().isEmpty()) {
            return header.trim();
        }
        String auth = context.getHeader("Authorization");
        if (auth != null && auth.toLowerCase().startsWith("bearer ")) {
            return auth.substring(7).trim();
        }
        String queryToken = context.getQueryParams().get("token");
        if (queryToken != null && !queryToken.trim().isEmpty()) {
            return queryToken.trim();
        }
        return null;
    }
}
