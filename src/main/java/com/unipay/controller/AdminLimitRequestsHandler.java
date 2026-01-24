package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.dao.LimitRequestDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminLimitRequestsHandler implements RouteHandler {
    private final LimitRequestDao limitRequestDao = new LimitRequestDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        Map<String, String> query = context.getQueryParams();
        String status = query.get("status");
        String type = query.get("type");
        String search = query.get("q");
        int page = parseInt(query.get("page"), 1);
        int size = parseInt(query.get("size"), 20);

        List<Map<String, Object>> requests = limitRequestDao.listRequests(status, type, search, page, size);
        int total = limitRequestDao.countRequests(status, type, search);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("requests", requests);
        payload.put("total", total);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ex) {
            return fallback;
        }
    }
}
