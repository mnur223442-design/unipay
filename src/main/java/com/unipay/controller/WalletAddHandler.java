package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.AuditLogDao;
import com.unipay.service.ServiceResult;
import com.unipay.service.WalletService;
import com.unipay.util.AuditUtil;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class WalletAddHandler implements RouteHandler {
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final WalletService walletService = new WalletService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT");
        Map<String, String> form = context.getFormParams();
        ServiceResult<Map<String, Object>> result = walletService.addMoney(session, form);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        Map<String, Object> data = result.getData();
        Object reference = data != null ? data.get("reference") : null;
        Object provider = form.get("provider");
        AuditUtil.safeRecord(auditLogDao, session.getUserId(), "WALLET_TOPUP",
                "Wallet topup " + reference + " via " + provider, context.getClientIp());

        Map<String, Object> payload = new LinkedHashMap<>();
        if (data != null) {
            payload.putAll(data);
        }
        HttpUtil.sendJson(context.getExchange(), 201, payload);
    }
}
