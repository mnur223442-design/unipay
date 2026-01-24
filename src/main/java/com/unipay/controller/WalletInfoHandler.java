package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.ServiceResult;
import com.unipay.service.WalletService;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.Map;

public class WalletInfoHandler implements RouteHandler {
    private final WalletService walletService = new WalletService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT");
        ServiceResult<Map<String, Object>> result = walletService.getWalletInfo(session);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        HttpUtil.sendJson(context.getExchange(), 200, result.getData());
    }
}
