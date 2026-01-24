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

public class AdminAuditLogsHandler implements RouteHandler {
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        String search = context.getQueryParams().get("q");
        int page = parseInt(context.getQueryParams().get("page"), 1);
        int size = parseInt(context.getQueryParams().get("size"), 20);
        String format = context.getQueryParams().get("format");

        List<Map<String, Object>> logs = adminService.listAuditLogs(search, page, size);
        int total = adminService.countAuditLogs(search);

        if ("csv".equalsIgnoreCase(format)) {
            List<String> headers = Arrays.asList(
                    "id",
                    "actionType",
                    "actionDetails",
                    "ipAddress",
                    "actorName",
                    "actorEmail",
                    "createdAt"
            );
            String csv = CsvUtil.toCsv(logs, headers);
            HttpUtil.sendText(context.getExchange(), 200, "text/csv; charset=utf-8", csv);
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("page", page);
        payload.put("size", size);
        payload.put("total", total);
        payload.put("logs", logs);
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
