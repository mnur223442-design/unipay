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
import com.unipay.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class AdminPaymentStatusHandler implements RouteHandler {
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final PaymentService paymentService = new PaymentService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "ADMIN");
        Map<String, String> form = context.getFormParams();
        int paymentId = Integer.parseInt(ValidationUtil.require(form, "paymentId"));
        String status = ValidationUtil.require(form, "status").toUpperCase();

        if (!"PENDING".equals(status) && !"PAID".equals(status) && !"FAILED".equals(status)) {
            HttpUtil.sendError(context.getExchange(), 400, "Status must be PENDING, PAID, or FAILED");
            return;
        }

        ServiceResult<Map<String, Object>> result = paymentService.updatePaymentStatus(paymentId, status);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        if (result.getData() != null && Boolean.TRUE.equals(result.getData().get("success"))) {
            AuditUtil.safeRecord(auditLogDao, session.getUserId(), "ADMIN_PAYMENT_STATUS",
                    "Set payment " + paymentId + " status=" + status, context.getClientIp());
        }

        HttpUtil.sendJson(context.getExchange(), 200, result.getData());
    }
}
