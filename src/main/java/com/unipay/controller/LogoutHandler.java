package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.app.auth.SessionManager;
import com.unipay.dao.AuditLogDao;
import com.unipay.util.AuditUtil;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class LogoutHandler implements RouteHandler {
    private final AuditLogDao auditLogDao = new AuditLogDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireSession(context);
        SessionManager.remove(session.getToken());
        AuditUtil.safeRecord(auditLogDao, session.getUserId(), "LOGOUT", "User logged out", context.getClientIp());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Logged out");
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
