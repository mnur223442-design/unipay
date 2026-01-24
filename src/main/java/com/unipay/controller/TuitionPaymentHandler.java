package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.AuditLogDao;
import com.unipay.service.ServiceResult;
import com.unipay.service.TuitionService;
import com.unipay.util.AuditUtil;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class TuitionPaymentHandler implements RouteHandler {
    private final TuitionService tuitionService = new TuitionService();
    private final AuditLogDao auditLogDao = new AuditLogDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "STUDENT");
        Map<String, String> form = context.getFormParams();
        ServiceResult<Map<String, Object>> result = tuitionService.payTuition(session, form);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.putAll(result.getData());
        Object reference = payload.get("reference");
        if (reference != null) {
            AuditUtil.safeRecord(auditLogDao, session.getUserId(), "TUITION_PAYMENT",
                    "Tuition payment ref " + reference, context.getClientIp());
        }
        HttpUtil.sendJson(context.getExchange(), 201, payload);
    }
}
