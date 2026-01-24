package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.dao.RegistrationRequestDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminRegistrationRequestsHandler implements RouteHandler {
    private final RegistrationRequestDao registrationRequestDao = new RegistrationRequestDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        Map<String, String> query = context.getQueryParams();
        String status = query.get("status");
        String role = query.get("role");
        String search = query.get("q");
        int page = parseInt(query.get("page"), 1);
        int size = parseInt(query.get("size"), 20);

        List<Map<String, Object>> requests = registrationRequestDao.listRequests(status, role, search, page, size);
        int total = registrationRequestDao.countRequests(status, role, search);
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
