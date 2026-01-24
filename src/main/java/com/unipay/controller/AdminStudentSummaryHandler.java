package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.dao.LimitRequestDao;
import com.unipay.dao.PaymentDao;
import com.unipay.dao.StudentDao;
import com.unipay.dao.StudentLimitDao;
import com.unipay.dao.TuitionPaymentDao;
import com.unipay.dao.WalletDao;
import com.unipay.model.StudentLimit;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminStudentSummaryHandler implements RouteHandler {
    private final StudentDao studentDao = new StudentDao();
    private final StudentLimitDao studentLimitDao = new StudentLimitDao();
    private final WalletDao walletDao = new WalletDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final TuitionPaymentDao tuitionPaymentDao = new TuitionPaymentDao();
    private final LimitRequestDao limitRequestDao = new LimitRequestDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireRole(context, "ADMIN");
        String studentCode = context.getPathParam("studentId");
        Map<String, Object> profile = studentDao.findProfileByStudentCode(studentCode);
        if (profile == null) {
            HttpUtil.sendError(context.getExchange(), 404, "Student not found");
            return;
        }
        int studentRecordId = (int) profile.get("id");
        StudentLimit limits = studentLimitDao.findLimitsByStudentId(studentRecordId);
        Map<String, Object> wallet = walletDao.getWalletByStudentId(studentRecordId);
        List<Map<String, Object>> payments = paymentDao.listPaymentsByStudentCode(studentCode);
        List<Map<String, Object>> tuitionPayments = tuitionPaymentDao.listByStudentCode(studentCode);
        List<Map<String, Object>> requests = limitRequestDao.listRequestsByStudent(studentRecordId);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("student", profile);
        payload.put("limits", limits != null ? limits.toMap() : null);
        payload.put("wallet", wallet);
        payload.put("payments", payments);
        payload.put("tuitionPayments", tuitionPayments);
        payload.put("limitRequests", requests);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
