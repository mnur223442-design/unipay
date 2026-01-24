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

import java.util.LinkedHashMap;
import java.util.Map;

public class AdminUserStatusHandler implements RouteHandler {
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "ADMIN");
        Map<String, String> form = context.getFormParams();
        int userId = Integer.parseInt(ValidationUtil.require(form, "userId"));
        String activeValue = ValidationUtil.require(form, "isActive");
        boolean isActive = "1".equals(activeValue) || "true".equalsIgnoreCase(activeValue);

        boolean updated = adminService.updateUserStatus(userId, isActive);
        if (updated) {
            AuditUtil.safeRecord(auditLogDao, session.getUserId(), "ADMIN_USER_STATUS",
                    "Set user " + userId + " active=" + isActive, context.getClientIp());
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", updated);
        payload.put("message", updated ? "User updated" : "User not found");
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
