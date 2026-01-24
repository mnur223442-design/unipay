package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.service.AdminService;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminStudentLimitsHandler implements RouteHandler {
    private final AdminService adminService = new AdminService();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        List<Map<String, Object>> students = adminService.listStudentLimits();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("students", students);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
