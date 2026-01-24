package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.PaymentService;
import com.unipay.service.ServiceResult;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;
import com.unipay.util.ValidationUtil;

import java.util.Map;

public class PaymentSearchHandler implements RouteHandler {
    private final PaymentService paymentService = new PaymentService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT", "MERCHANT");
        String reference = ValidationUtil.require(context.getQueryParams(), "reference");

        ServiceResult<Map<String, Object>> result = paymentService.searchByReference(reference, session);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        HttpUtil.sendJson(context.getExchange(), 200, result.getData());
    }
}
