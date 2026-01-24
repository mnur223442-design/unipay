package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.ReceiptService;
import com.unipay.service.ServiceResult;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class ReceiptPayHandler implements RouteHandler {
    private final ReceiptService receiptService = new ReceiptService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "STUDENT");
        String code = context.getPathParam("code");
        Map<String, String> form = context.getFormParams();
        ServiceResult<Map<String, Object>> result = receiptService.payReceipt(session, code, form);
        if (!result.isSuccess()) {
            if (result.getData() != null) {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("success", false);
                payload.put("message", result.getMessage());
                payload.putAll(result.getData());
                HttpUtil.sendJson(context.getExchange(), result.getStatusCode(), payload);
                return;
            }
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.putAll(result.getData());
        HttpUtil.sendJson(context.getExchange(), 201, payload);
    }
}
