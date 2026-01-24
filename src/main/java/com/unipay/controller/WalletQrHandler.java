package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.StudentDao;
import com.unipay.dao.WalletDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class WalletQrHandler implements RouteHandler {
    private final WalletDao walletDao = new WalletDao();
    private final StudentDao studentDao = new StudentDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT");
        Map<String, Object> wallet = walletDao.getWalletByUserId(session.getUserId());
        Integer studentId = null;
        if ("STUDENT".equalsIgnoreCase(session.getRole())) {
            studentId = studentDao.findStudentIdByUserId(session.getUserId());
        }
        String payloadText = "UNIPAY|" + session.getUserId();
        if (studentId != null && wallet != null) {
            payloadText = "UNIPAY|STUDENT|" + studentId + "|WALLET|" + wallet.get("walletId");
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("qrData", payloadText);
        payload.put("wallet", wallet);
        payload.put("studentId", studentId);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
