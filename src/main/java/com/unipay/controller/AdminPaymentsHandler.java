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

public class AdminPaymentsHandler implements RouteHandler {
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        String status = context.getQueryParams().get("status");
        String method = context.getQueryParams().get("method");
        String search = context.getQueryParams().get("q");
        int page = parseInt(context.getQueryParams().get("page"), 1);
        int size = parseInt(context.getQueryParams().get("size"), 20);
        String format = context.getQueryParams().get("format");

        List<Map<String, Object>> payments = adminService.listPayments(status, method, search, page, size);
        int total = adminService.countPayments(status, method, search);

        if ("csv".equalsIgnoreCase(format)) {
            List<String> headers = Arrays.asList(
                    "id",
                    "studentName",
                    "studentId",
                    "merchantName",
                    "amount",
                    "status",
                    "paymentMethod",
                    "purpose",
                    "limitOverride",
                    "overrideReason",
                    "reference",
                    "createdAt"
            );
            String csv = CsvUtil.toCsv(payments, headers);
            HttpUtil.sendText(context.getExchange(), 200, "text/csv; charset=utf-8", csv);
            return;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("page", page);
        payload.put("size", size);
        payload.put("total", total);
        payload.put("payments", payments);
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
