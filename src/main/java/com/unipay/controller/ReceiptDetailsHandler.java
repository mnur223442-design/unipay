package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.MerchantDao;
import com.unipay.dao.StudentDao;
import com.unipay.service.ReceiptService;
import com.unipay.service.ServiceResult;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class ReceiptDetailsHandler implements RouteHandler {
    private final ReceiptService receiptService = new ReceiptService();
    private final StudentDao studentDao = new StudentDao();
    private final MerchantDao merchantDao = new MerchantDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT", "MERCHANT");
        String code = context.getPathParam("code");
        ServiceResult<Map<String, Object>> result = receiptService.getReceipt(code);
        if (!result.isSuccess()) {
            HttpUtil.sendError(context.getExchange(), result.getStatusCode(), result.getMessage());
            return;
        }
        Map<String, Object> data = result.getData();
        Map<String, Object> receipt = (Map<String, Object>) data.get("receipt");
        if ("STUDENT".equalsIgnoreCase(session.getRole())) {
            Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
            Integer receiptStudentId = (Integer) receipt.get("studentId");
            if (receiptStudentId != null && (mappedId == null || !receiptStudentId.equals(mappedId))) {
                HttpUtil.sendError(context.getExchange(), 403, "Forbidden: receipt not assigned to student");
                return;
            }
        }
        if ("MERCHANT".equalsIgnoreCase(session.getRole())) {
            Map<String, Object> merchant = merchantDao.findMerchantByUserId(session.getUserId());
            if (merchant == null || (int) receipt.get("merchantId") != (int) merchant.get("merchantId")) {
                HttpUtil.sendError(context.getExchange(), 403, "Forbidden: receipt not assigned to merchant");
                return;
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.putAll(data);
        HttpUtil.sendJson(context.getExchange(), 200, response);
    }
}
