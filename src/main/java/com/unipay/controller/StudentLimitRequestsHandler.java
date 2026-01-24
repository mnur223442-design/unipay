package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.LimitRequestDao;
import com.unipay.dao.StudentDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentLimitRequestsHandler implements RouteHandler {
    private final StudentDao studentDao = new StudentDao();
    private final LimitRequestDao limitRequestDao = new LimitRequestDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "STUDENT");
        int studentId = Integer.parseInt(context.getPathParam("id"));
        Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
        if (mappedId == null || mappedId != studentId) {
            HttpUtil.sendError(context.getExchange(), 403, "Forbidden: student id mismatch");
            return;
        }
        List<Map<String, Object>> requests = limitRequestDao.listRequestsByStudent(studentId);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("requests", requests);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
