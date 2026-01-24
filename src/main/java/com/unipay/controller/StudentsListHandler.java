package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.dao.StudentDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentsListHandler implements RouteHandler {
    private final StudentDao studentDao = new StudentDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireSession(context);
        List<Map<String, Object>> students = studentDao.listStudents();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("students", students);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
