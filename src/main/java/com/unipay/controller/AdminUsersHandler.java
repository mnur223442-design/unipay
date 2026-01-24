package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.service.AdminService;
import com.unipay.util.AuthUtil;
import com.unipay.util.CsvUtil;
import com.unipay.util.HttpUtil;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminUsersHandler implements RouteHandler {
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        String role = context.getQueryParams().get("role");
        String activeValue = context.getQueryParams().get("active");
        Boolean isActive = null;
        if (activeValue != null && !activeValue.trim().isEmpty()) {
            isActive = "1".equals(activeValue) || "true".equalsIgnoreCase(activeValue);
        }
        String verifiedValue = context.getQueryParams().get("verified");
        Boolean isVerified = null;
        if (verifiedValue != null && !verifiedValue.trim().isEmpty()) {
            isVerified = "1".equals(verifiedValue) || "true".equalsIgnoreCase(verifiedValue);
        }
        String search = context.getQueryParams().get("q");
        int page = parseInt(context.getQueryParams().get("page"), 1);
        int size = parseInt(context.getQueryParams().get("size"), 20);
        String format = context.getQueryParams().get("format");

        List<Map<String, Object>> users = adminService.listUsers(role, isActive, isVerified, search, page, size);
        int total = adminService.countUsers(role, isActive, isVerified, search);

        if ("csv".equalsIgnoreCase(format)) {
            List<String> headers = Arrays.asList(
                    "id",
                    "fullName",
                    "email",
                    "role",
                    "isActive",
                    "emailVerified",
                    "phone",
                    "address",
                    "createdAt"
            );
            String csv = CsvUtil.toCsv(users, headers);
            HttpUtil.sendText(context.getExchange(), 200, "text/csv; charset=utf-8", csv);
            return;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("page", page);
        payload.put("size", size);
        payload.put("total", total);
        payload.put("users", users);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ex) {
            return fallback;
        }
    }
}
