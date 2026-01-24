package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.db.DBConnection;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class HealthHandler implements RouteHandler {
    @Override
    public void handle(RequestContext context) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("status", "ok");
        try {
            DBConnection.getConnection().close();
            payload.put("database", "ok");
        } catch (Exception ex) {
            payload.put("database", "down");
            payload.put("dbMessage", ex.getMessage());
        }
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
