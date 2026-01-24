package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.LimitRequestService;
import com.unipay.service.ServiceResult;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class AdminLimitRequestDecisionHandler implements RouteHandler {
    private final LimitRequestService limitRequestService = new LimitRequestService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "ADMIN");
        Map<String, String> form = context.getFormParams();
        ServiceResult<Map<String, Object>> result = limitRequestService.decideRequest(session, form);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.putAll(result.getData());
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
