package com.unipay.controller;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.ReceiptService;
import com.unipay.service.ServiceResult;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MerchantReceiptCreateHandler implements RouteHandler {
    private final ReceiptService receiptService = new ReceiptService();
    private final Gson gson = new Gson();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "MERCHANT");
        int merchantId = Integer.parseInt(context.getPathParam("id"));
        String body = context.getBody();
        ReceiptCreatePayload payload;
        try {
            payload = gson.fromJson(body, ReceiptCreatePayload.class);
        } catch (JsonSyntaxException ex) {
            HttpUtil.sendError(context.getExchange(), 400, "Invalid JSON payload");
            return;
        }
        if (payload == null || payload.items == null) {
            HttpUtil.sendError(context.getExchange(), 400, "Missing receipt items");
            return;
        }

        ServiceResult<Map<String, Object>> result = receiptService.createReceipt(session, merchantId, payload.items);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.putAll(result.getData());
        HttpUtil.sendJson(context.getExchange(), 201, response);
    }

    private static class ReceiptCreatePayload {
        private List<ReceiptService.ReceiptItemInput> items;
    }
}
