package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.StudentDao;
import com.unipay.service.PaymentService;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpException;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentPaymentsHandler implements RouteHandler {
    private final PaymentService paymentService = new PaymentService();
    private final StudentDao studentDao = new StudentDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT");
        String idValue = context.getPathParam("id");
        int studentId = Integer.parseInt(idValue);
        if ("STUDENT".equalsIgnoreCase(session.getRole())) {
            Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
            if (mappedId == null || mappedId != studentId) {
                throw new HttpException(403, "Forbidden: student id mismatch");
            }
        }
        List<Map<String, Object>> payments = paymentService.listByStudent(studentId);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("payments", payments);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
