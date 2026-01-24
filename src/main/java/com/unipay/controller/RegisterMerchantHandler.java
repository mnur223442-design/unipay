package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.service.AuthService;
import com.unipay.service.ServiceResult;
import com.unipay.util.HttpUtil;

import java.util.Map;

public class RegisterMerchantHandler implements RouteHandler {
    private final AuthService authService = new AuthService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Map<String, String> form = context.getFormParams();
        ServiceResult<Map<String, Object>> result = authService.registerMerchant(form, context.getClientIp());
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        HttpUtil.sendJson(context.getExchange(), 201, result.getData());
    }
}
