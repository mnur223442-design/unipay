package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.MerchantDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class MerchantQrHandler implements RouteHandler {
    private final MerchantDao merchantDao = new MerchantDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "MERCHANT");
        Map<String, Object> merchant = merchantDao.findMerchantByUserId(session.getUserId());
        if (merchant == null) {
            HttpUtil.sendError(context.getExchange(), 404, "Merchant profile not found");
            return;
        }
        String qrData = "UNIPAY|MERCHANT|" + merchant.get("merchantId") + "|" + merchant.get("merchantName");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("qrData", qrData);
        payload.put("merchant", merchant);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
