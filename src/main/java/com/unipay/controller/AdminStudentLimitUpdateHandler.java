package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.AuditLogDao;
import com.unipay.service.AdminService;
import com.unipay.util.AuditUtil;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class AdminStudentLimitUpdateHandler implements RouteHandler {
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "ADMIN");
        Map<String, String> form = context.getFormParams();
        int studentId = Integer.parseInt(ValidationUtil.require(form, "studentId"));
        BigDecimal dailyLimit = parseOptionalAmount(form.get("dailyLimit"));
        BigDecimal maxPerTransaction = parseOptionalAmount(form.get("maxPerTransaction"));
        BigDecimal monthlyLimit = parseOptionalAmount(form.get("monthlyLimit"));
        BigDecimal creditLimit = parseOptionalAmount(form.get("creditLimit"));
        boolean allowEmergencyOverride = parseOptionalBoolean(form.get("allowEmergencyOverride"));

        boolean updated = adminService.updateStudentLimits(
                studentId,
                dailyLimit,
                maxPerTransaction,
                monthlyLimit,
                creditLimit,
                allowEmergencyOverride
        );
        if (updated && maxPerTransaction != null) {
            adminService.updateMaxPerTransactionForAll(maxPerTransaction);
        }
        if (updated) {
            AuditUtil.safeRecord(auditLogDao, session.getUserId(), "ADMIN_STUDENT_LIMITS",
                    "Updated limits for student " + studentId, context.getClientIp());
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", updated);
        payload.put("message", updated ? "Student limits updated" : "Student not found");
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }

    private BigDecimal parseOptionalAmount(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            BigDecimal amount = new BigDecimal(value.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than 0");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid amount");
        }
    }

    private boolean parseOptionalBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }
}
