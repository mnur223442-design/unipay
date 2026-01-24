package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.dao.MerchantDao;
import com.unipay.dao.PaymentDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminMerchantSummaryHandler implements RouteHandler {
    private final MerchantDao merchantDao = new MerchantDao();
    private final PaymentDao paymentDao = new PaymentDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        int merchantId = Integer.parseInt(context.getPathParam("merchantId"));
        Map<String, Object> merchant = merchantDao.findMerchantById(merchantId);
        if (merchant == null) {
            HttpUtil.sendError(context.getExchange(), 404, "Merchant not found");
            return;
        }
        List<Map<String, Object>> payments = paymentDao.listPaymentsByMerchant(merchantId);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("merchant", merchant);
        payload.put("payments", payments);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
