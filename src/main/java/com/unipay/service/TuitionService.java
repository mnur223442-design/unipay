package com.unipay.service;

import com.unipay.app.auth.Session;
import com.unipay.dao.StudentDao;
import com.unipay.dao.TuitionPaymentDao;
import com.unipay.dao.UserDao;
import com.unipay.dao.WalletDao;
import com.unipay.model.User;
import com.unipay.util.HashUtil;
import com.unipay.util.ReferenceUtil;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class TuitionService {
    private final StudentDao studentDao = new StudentDao();
    private final UserDao userDao = new UserDao();
    private final WalletDao walletDao = new WalletDao();
    private final TuitionPaymentDao tuitionPaymentDao = new TuitionPaymentDao();

    public ServiceResult<Map<String, Object>> verifyStudent(Session session, Map<String, String> form) throws Exception {
        if (!"STUDENT".equalsIgnoreCase(session.getRole())) {
            return ServiceResult.fail(403, "Only students can verify tuition details");
        }
        String studentCode = ValidationUtil.require(form, "studentId");
        Map<String, Object> profile = studentDao.findProfileByStudentCode(studentCode);
        if (profile == null) {
            return ServiceResult.fail(404, "Student record not found");
        }
        Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
        if (mappedId == null || mappedId != ((int) profile.get("id"))) {
            return ServiceResult.fail(403, "Forbidden: student id mismatch");
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("student", profile);
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> payTuition(Session session, Map<String, String> form) throws Exception {
        if (!"STUDENT".equalsIgnoreCase(session.getRole())) {
            return ServiceResult.fail(403, "Only students can pay tuition");
        }
        String studentCode = ValidationUtil.require(form, "studentId");
        BigDecimal amount = ValidationUtil.requirePositiveAmount(form, "amount");
        String password = ValidationUtil.require(form, "password");

        Map<String, Object> profile = studentDao.findProfileByStudentCode(studentCode);
        if (profile == null) {
            return ServiceResult.fail(404, "Student record not found");
        }
        Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
        if (mappedId == null || mappedId != ((int) profile.get("id"))) {
            return ServiceResult.fail(403, "Forbidden: student id mismatch");
        }

        int userId = (int) profile.get("userId");
        User user = userDao.findById(userId);
        if (user == null || !HashUtil.verifyPassword(password, user.getPasswordHash())) {
            return ServiceResult.fail(401, "Invalid password");
        }

        boolean debited = walletDao.debitWallet(userId, amount);
        if (!debited) {
            return ServiceResult.fail(400, "Insufficient wallet balance");
        }

        String reference = ReferenceUtil.generateReference("TUI");
        int paymentId = tuitionPaymentDao.createPayment((int) profile.get("id"), amount, reference, "WALLET", "PAID");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("paymentId", paymentId);
        payload.put("reference", reference);
        payload.put("message", "Tuition payment recorded");
        return ServiceResult.ok(payload);
    }
}
