package com.unipay.service;

import com.unipay.app.auth.Session;
import com.unipay.dao.LimitRequestDao;
import com.unipay.dao.StudentDao;
import com.unipay.dao.StudentLimitDao;
import com.unipay.model.StudentLimit;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class LimitRequestService {
    private final LimitRequestDao limitRequestDao = new LimitRequestDao();
    private final StudentDao studentDao = new StudentDao();
    private final StudentLimitDao studentLimitDao = new StudentLimitDao();

    public ServiceResult<Map<String, Object>> createRequest(Session session, int studentId, Map<String, String> form)
            throws Exception {
        if (!"STUDENT".equalsIgnoreCase(session.getRole())) {
            return ServiceResult.fail(403, "Only students can create requests");
        }
        Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
        if (mappedId == null || mappedId != studentId) {
            return ServiceResult.fail(403, "Forbidden: student id mismatch");
        }

        String requestType = ValidationUtil.require(form, "requestType").toUpperCase();
        String reason = ValidationUtil.require(form, "reason");
        ValidationUtil.requireMaxLength(reason, 255, "Reason");

        String limitType = null;
        BigDecimal requestedValue = null;
        BigDecimal paymentAmount = null;
        String paymentMethod = null;
        Integer merchantId = null;
        String purpose = null;

        if ("OVERPAY".equals(requestType)) {
            limitType = ValidationUtil.require(form, "limitType").toUpperCase();
            if (!"DAILY".equals(limitType) && !"MONTHLY".equals(limitType)) {
                return ServiceResult.fail(400, "Overpay requests only apply to DAILY or MONTHLY limits");
            }
            paymentAmount = ValidationUtil.requirePositiveAmount(form, "paymentAmount");
            paymentMethod = ValidationUtil.require(form, "paymentMethod").toUpperCase();
            String merchantIdValue = ValidationUtil.require(form, "merchantId");
            purpose = form.get("purpose");
            if (purpose != null && !purpose.trim().isEmpty()) {
                purpose = purpose.trim();
                ValidationUtil.requireMaxLength(purpose, 120, "Purpose");
            } else {
                purpose = null;
            }
            merchantId = Integer.parseInt(merchantIdValue);
            if (!"WALLET".equals(paymentMethod) && !"PAY_LATER".equals(paymentMethod)) {
                return ServiceResult.fail(400, "Payment method must be WALLET or PAY_LATER");
            }
        } else if ("INCREASE".equals(requestType)) {
            limitType = ValidationUtil.require(form, "limitType").toUpperCase();
            if (!"DAILY".equals(limitType) && !"MONTHLY".equals(limitType) && !"CREDIT".equals(limitType)) {
                return ServiceResult.fail(400, "Limit type must be DAILY, MONTHLY, or CREDIT");
            }
            requestedValue = ValidationUtil.requirePositiveAmount(form, "requestedValue");
        } else {
            return ServiceResult.fail(400, "Request type must be OVERPAY or INCREASE");
        }

        int requestId = limitRequestDao.createRequest(studentId, requestType, limitType, requestedValue,
                paymentAmount, paymentMethod, merchantId, purpose, reason);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("requestId", requestId);
        payload.put("message", "Request submitted. Admin review required.");
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> decideRequest(Session session, Map<String, String> form) throws Exception {
        if (!"ADMIN".equalsIgnoreCase(session.getRole())) {
            return ServiceResult.fail(403, "Admins only");
        }
        int requestId = Integer.parseInt(ValidationUtil.require(form, "requestId"));
        String decision = ValidationUtil.require(form, "decision").toUpperCase();
        String adminNote = form.get("adminNote");
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            return ServiceResult.fail(400, "Decision must be APPROVED or REJECTED");
        }
        Map<String, Object> request = limitRequestDao.findById(requestId);
        if (request == null) {
            return ServiceResult.fail(404, "Request not found");
        }

        if ("APPROVED".equals(decision)) {
            String requestType = String.valueOf(request.get("requestType"));
            int studentId = (int) request.get("studentId");
            if ("OVERPAY".equalsIgnoreCase(requestType)) {
                studentLimitDao.updateOverrideStatus(studentId, true, false);
            } else if ("INCREASE".equalsIgnoreCase(requestType)) {
                String limitType = String.valueOf(request.get("limitType"));
                BigDecimal requestedValue = (BigDecimal) request.get("requestedValue");
                StudentLimit current = studentLimitDao.findLimitsByStudentId(studentId);
                if (current == null) {
                    return ServiceResult.fail(400, "Student limits not found");
                }
                BigDecimal daily = current.getDailyLimit();
                BigDecimal maxPerTxn = current.getMaxPerTransaction();
                BigDecimal monthly = current.getMonthlyLimit();
                BigDecimal credit = current.getCreditLimit();
                if ("DAILY".equals(limitType)) {
                    daily = requestedValue;
                } else if ("MONTHLY".equals(limitType)) {
                    monthly = requestedValue;
                } else if ("PER_TXN".equals(limitType)) {
                    maxPerTxn = requestedValue;
                } else if ("CREDIT".equals(limitType)) {
                    credit = requestedValue;
                }
                studentLimitDao.updateLimits(studentId, daily, maxPerTxn, monthly, credit,
                        current.isAllowEmergencyOverride());
            }
        }

        boolean updated = limitRequestDao.updateStatus(requestId, decision, adminNote, session.getUserId());
        if (!updated) {
            return ServiceResult.fail(404, "Request not found");
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Request updated");
        return ServiceResult.ok(payload);
    }
}
