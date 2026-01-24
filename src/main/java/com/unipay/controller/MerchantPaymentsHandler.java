package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.MerchantDao;
import com.unipay.service.PaymentService;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpException;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MerchantPaymentsHandler implements RouteHandler {
    private final PaymentService paymentService = new PaymentService();
    private final MerchantDao merchantDao = new MerchantDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "MERCHANT");
        String idValue = context.getPathParam("id");
        int merchantId = Integer.parseInt(idValue);
        if ("MERCHANT".equalsIgnoreCase(session.getRole())) {
            Integer mappedId = merchantDao.findMerchantIdByUserId(session.getUserId());
            if (mappedId == null || mappedId != merchantId) {
                throw new HttpException(403, "Forbidden: merchant id mismatch");
            }
        }
        List<Map<String, Object>> payments = paymentService.listByMerchant(merchantId);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("payments", payments);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
