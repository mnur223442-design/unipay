package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.AuditLogDao;
import com.unipay.service.PaymentService;
import com.unipay.service.ServiceResult;
import com.unipay.util.AuditUtil;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class PaymentCreateHandler implements RouteHandler {
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final PaymentService paymentService = new PaymentService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT");
        Map<String, String> form = context.getFormParams();
        ServiceResult<Map<String, Object>> result = paymentService.createPayment(session, form);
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
        Object reference = payload.get("reference");
        if (reference != null) {
            AuditUtil.safeRecord(auditLogDao, session.getUserId(), "PAYMENT_CREATE",
                    "Payment created ref " + reference, context.getClientIp());
        }
        HttpUtil.sendJson(context.getExchange(), 201, payload);
    }
}
