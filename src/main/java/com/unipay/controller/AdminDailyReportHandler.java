package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.service.AdminService;
import com.unipay.util.AuthUtil;
import com.unipay.util.CsvUtil;
import com.unipay.util.HttpException;
import com.unipay.util.HttpUtil;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminDailyReportHandler implements RouteHandler {
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        String from = normalizeDate(context.getQueryParams().get("from"));
        String to = normalizeDate(context.getQueryParams().get("to"));
        String format = context.getQueryParams().get("format");

        List<Map<String, Object>> report = adminService.listDailyTotals(from, to);

        if ("csv".equalsIgnoreCase(format)) {
            List<String> headers = Arrays.asList(
                    "day",
                    "paymentCount",
                    "totalAmount",
                    "paidAmount",
                    "pendingAmount",
                    "failedAmount"
            );
            String csv = CsvUtil.toCsv(report, headers);
            HttpUtil.sendText(context.getExchange(), 200, "text/csv; charset=utf-8", csv);
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("report", report);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }

    private String normalizeDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            LocalDate parsed = LocalDate.parse(value.trim());
            return parsed.toString();
        } catch (Exception ex) {
            throw new HttpException(400, "Invalid date format. Use YYYY-MM-DD");
        }
    }
}
