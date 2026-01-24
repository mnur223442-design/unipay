package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.ReceiptService;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MerchantReceiptsHandler implements RouteHandler {
    private final ReceiptService receiptService = new ReceiptService();
    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "MERCHANT");
        int merchantId = Integer.parseInt(context.getPathParam("id"));
        List<Map<String, Object>> receipts = receiptService.listMerchantReceipts(session, merchantId);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("receipts", receipts);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
