package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.WalletService;
import com.unipay.util.AuthUtil;
import com.unipay.util.CsvUtil;
import com.unipay.util.HttpUtil;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WalletTransactionsHandler implements RouteHandler {
    private final WalletService walletService = new WalletService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT");
        int limit = parseInt(context.getQueryParams().get("limit"), 10);
        limit = Math.min(Math.max(limit, 1), 50);
        String format = context.getQueryParams().get("format");
        List<Map<String, Object>> rows = walletService.listTransactions(session.getUserId(), limit);

        if ("csv".equalsIgnoreCase(format)) {
            List<String> headers = Arrays.asList(
                    "id",
                    "provider",
                    "amount",
                    "status",
                    "reference",
                    "createdAt"
            );
            String csv = CsvUtil.toCsv(rows, headers);
            HttpUtil.sendText(context.getExchange(), 200, "text/csv; charset=utf-8", csv);
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("transactions", rows);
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
