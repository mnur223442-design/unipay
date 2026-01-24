package com.unipay.service;

import com.unipay.app.auth.Session;
import com.unipay.dao.LimitRequestDao;
import com.unipay.dao.PaymentDao;
import com.unipay.dao.StudentLimitDao;
import com.unipay.dao.StudentDao;
import com.unipay.dao.WalletDao;
import com.unipay.model.Payment;
import com.unipay.model.StudentLimit;
import com.unipay.util.EmailService;
import com.unipay.util.ReferenceUtil;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Service layer encapsulates payment rules (limits, wallet debit, emails).
public class PaymentService {
    private final PaymentDao paymentDao = new PaymentDao();
    private final StudentDao studentDao = new StudentDao();
    private final StudentLimitDao studentLimitDao = new StudentLimitDao();
    private final WalletDao walletDao = new WalletDao();
    private final EmailService emailService = new EmailService();
    private final LimitRequestDao limitRequestDao = new LimitRequestDao();

    public ServiceResult<Map<String, Object>> createPayment(Session session, Map<String, String> form)
            throws Exception {
        int studentId = Integer.parseInt(ValidationUtil.require(form, "studentId"));
        int merchantId = Integer.parseInt(ValidationUtil.require(form, "merchantId"));
        BigDecimal amount = ValidationUtil.requirePositiveAmount(form, "amount");
        String purpose = trimValue(form.get("purpose"));
        String paymentMethod = ValidationUtil.require(form, "paymentMethod").toUpperCase();
        boolean confirmOverride = parseOptionalBoolean(form.get("confirmOverride"));
        String overrideReason = null;

        if (purpose != null) {
            ValidationUtil.requireMaxLength(purpose, 120, "Purpose");
        }
        ValidationUtil.requireMaxLength(paymentMethod, 20, "Payment method");
        if (!"WALLET".equals(paymentMethod) && !"PAY_LATER".equals(paymentMethod)) {
            return ServiceResult.fail(400, "Payment method must be WALLET or PAY_LATER");
        }
        boolean limitOverrideUsed = false;
        if ("STUDENT".equalsIgnoreCase(session.getRole())) {
            Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
            if (mappedId == null || mappedId != studentId) {
                return ServiceResult.fail(403, "Forbidden: student id mismatch");
            }
            Map<String, Object> studentProfile = studentDao.findProfileById(studentId);
            if (studentProfile == null) {
                return ServiceResult.fail(404, "Student not found");
            }
            boolean institutionEmail = ValidationUtil.hasEmailDomain(String.valueOf(studentProfile.get("email")),
                    "@bscse.uiu.ac.bd");
            if ("PAY_LATER".equals(paymentMethod) && !institutionEmail) {
                return ServiceResult.fail(403, "Pay later is restricted to institution email accounts. "
                        + "Please use your campus email or pay with wallet.");
            }
            StudentLimit limits = studentLimitDao.findLimitsByStudentId(studentId);
            if (limits == null) {
                return ServiceResult.fail(400, "Student limits not found");
            }
            if ("PAY_LATER".equals(paymentMethod)
                    && (limits.getCreditLimit() == null || limits.getCreditLimit().compareTo(BigDecimal.ZERO) <= 0)) {
                return ServiceResult.fail(403, "Pay later is disabled for your account. "
                        + "Request afterpay approval from admin or use wallet.");
            }
            LimitCheckResult limitCheck = checkLimits(amount, paymentMethod, studentId, limits);
            if (limitCheck != null) {
                if ("PER_TXN".equals(limitCheck.type)) {
                    return ServiceResult.fail(400, limitCheck.message, buildLimitPayload(limitCheck, limits, "PER_TXN_BLOCKED"));
                }
                if ("CREDIT".equals(limitCheck.type)) {
                    return ServiceResult.fail(400, limitCheck.message, buildLimitPayload(limitCheck, limits, "CREDIT_EXCEEDED"));
                }
                if (!limits.isAllowEmergencyOverride()) {
                    return ServiceResult.fail(400, limitCheck.message, buildLimitPayload(limitCheck, limits, "OVERRIDE_DISABLED"));
                }
                if (limits.isOverrideLocked()) {
                    return ServiceResult.fail(400, "Overpay access is locked. Request admin approval.", buildLimitPayload(limitCheck, limits, "OVERRIDE_LOCKED"));
                }
                Map<String, Object> approved = limitRequestDao.findLatestApprovedOverpay(studentId, limitCheck.type);
                if (approved == null) {
                    return ServiceResult.fail(400, limitCheck.message, buildLimitPayload(limitCheck, limits, "REQUEST_REQUIRED"));
                }
                if (!confirmOverride) {
                    return ServiceResult.fail(400, limitCheck.message, buildLimitPayload(limitCheck, limits, "CONFIRM_REQUIRED"));
                }
                limitOverrideUsed = true;
                overrideReason = truncateValue(String.valueOf(approved.get("reason")), 120);
            }
            if ("WALLET".equals(paymentMethod)) {
                boolean debited = walletDao.debitWallet(session.getUserId(), amount);
                if (!debited) {
                    return ServiceResult.fail(400, "Insufficient wallet balance");
                }
            }
        }

        Payment payment = new Payment(
                studentId,
                merchantId,
                amount,
                "PENDING",
                ReferenceUtil.generateReference(),
                purpose,
                paymentMethod,
                limitOverrideUsed,
                limitOverrideUsed ? trimValue(overrideReason) : null
        );
        int paymentId = paymentDao.createPayment(payment);
        sendPaymentEmails(paymentId);
        if (limitOverrideUsed) {
            studentLimitDao.setOverrideLocked(studentId, true);
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("paymentId", paymentId);
        payload.put("reference", payment.getReferenceCode());
        payload.put("limitOverride", limitOverrideUsed);
        if (limitOverrideUsed) {
            payload.put("warning", "Overpay used. Next payment requires admin approval.");
        }
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> updatePaymentStatus(int paymentId, String status) throws Exception {
        boolean updated = paymentDao.updatePaymentStatus(paymentId, status);
        if (updated) {
            sendPaymentStatusEmail(paymentId);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("message", "Payment updated");
            return ServiceResult.ok(payload);
        }
        return ServiceResult.fail(404, "Payment not found");
    }

    public ServiceResult<Map<String, Object>> searchByReference(String reference, Session session) throws Exception {
        Map<String, Object> payment = paymentDao.findPaymentByReference(reference);
        if (payment == null) {
            return ServiceResult.fail(404, "Payment not found");
        }
        if (!"ADMIN".equalsIgnoreCase(session.getRole())) {
            int studentUserId = (int) payment.get("studentUserId");
            int merchantUserId = (int) payment.get("merchantUserId");
            if (session.getUserId() != studentUserId && session.getUserId() != merchantUserId) {
                return ServiceResult.fail(403, "Forbidden: not allowed to view this payment");
            }
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("payment", payment);
        return ServiceResult.ok(payload);
    }

    public List<Map<String, Object>> listByStudent(int studentId) throws Exception {
        return paymentDao.listPaymentsByStudent(studentId);
    }

    public List<Map<String, Object>> listByMerchant(int merchantId) throws Exception {
        return paymentDao.listPaymentsByMerchant(merchantId);
    }

    private void sendPaymentEmails(int paymentId) {
        try {
            Map<String, Object> info = paymentDao.getPaymentNotificationInfo(paymentId);
            if (info == null) {
                return;
            }
            String subject = "UniPay transaction created: " + info.get("reference");
            String body = "Transaction created.\n\n"
                    + "Transaction ID: " + info.get("reference") + "\n"
                    + "Status: " + info.get("status") + "\n"
                    + "Amount: " + info.get("amount") + "\n"
                    + "Method: " + info.get("paymentMethod") + "\n"
                    + "Purpose: " + (info.get("purpose") == null ? "-" : info.get("purpose")) + "\n"
                    + "Merchant: " + info.get("merchantName") + "\n"
                    + "Student ID: " + info.get("studentId") + "\n";

            if (Boolean.TRUE.equals(info.get("limitOverride"))) {
                body += "Limit override: YES\n";
                if (info.get("overrideReason") != null) {
                    body += "Override reason: " + info.get("overrideReason") + "\n";
                }
            }

            emailService.sendEmail(String.valueOf(info.get("studentEmail")), subject, body);
            emailService.sendEmail(String.valueOf(info.get("merchantEmail")), subject, body);
        } catch (Exception ex) {
            System.out.println("Payment email send failed: " + ex.getMessage());
        }
    }

    private void sendPaymentStatusEmail(int paymentId) {
        try {
            Map<String, Object> info = paymentDao.getPaymentNotificationInfo(paymentId);
            if (info == null) {
                return;
            }
            String subject = "UniPay transaction updated: " + info.get("reference");
            String body = "Transaction status updated.\n\n"
                    + "Transaction ID: " + info.get("reference") + "\n"
                    + "Status: " + info.get("status") + "\n"
                    + "Amount: " + info.get("amount") + "\n"
                    + "Method: " + info.get("paymentMethod") + "\n"
                    + "Purpose: " + (info.get("purpose") == null ? "-" : info.get("purpose")) + "\n"
                    + "Merchant: " + info.get("merchantName") + "\n"
                    + "Student ID: " + info.get("studentId") + "\n";

            if (Boolean.TRUE.equals(info.get("limitOverride"))) {
                body += "Limit override: YES\n";
                if (info.get("overrideReason") != null) {
                    body += "Override reason: " + info.get("overrideReason") + "\n";
                }
            }

            emailService.sendEmail(String.valueOf(info.get("studentEmail")), subject, body);
            emailService.sendEmail(String.valueOf(info.get("merchantEmail")), subject, body);
        } catch (Exception ex) {
            System.out.println("Payment status email send failed: " + ex.getMessage());
        }
    }

    private LimitCheckResult checkLimits(BigDecimal amount, String paymentMethod, int studentId, StudentLimit limits)
            throws Exception {
        if (amount.compareTo(limits.getMaxPerTransaction()) > 0) {
            return new LimitCheckResult("PER_TXN", "Amount exceeds per-transaction limit");
        }
        BigDecimal todayTotal = paymentDao.sumStudentPaymentsToday(studentId);
        if (todayTotal.add(amount).compareTo(limits.getDailyLimit()) > 0) {
            return new LimitCheckResult("DAILY", "Daily payment limit exceeded", todayTotal, null, null);
        }
        BigDecimal monthlyTotal = paymentDao.sumStudentPaymentsThisMonth(studentId);
        if (monthlyTotal.add(amount).compareTo(limits.getMonthlyLimit()) > 0) {
            return new LimitCheckResult("MONTHLY", "Monthly payment limit exceeded", todayTotal, monthlyTotal, null);
        }
        if ("PAY_LATER".equals(paymentMethod)) {
            BigDecimal outstanding = paymentDao.sumStudentPayLaterOutstanding(studentId);
            if (outstanding.add(amount).compareTo(limits.getCreditLimit()) > 0) {
                return new LimitCheckResult("CREDIT", "Pay later credit limit exceeded", todayTotal, monthlyTotal, outstanding);
            }
        }
        return null;
    }

    private String trimValue(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean parseOptionalBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }

    private String truncateValue(String value, int max) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() <= max) {
            return trimmed;
        }
        return trimmed.substring(0, max);
    }

    private Map<String, Object> buildLimitPayload(LimitCheckResult limitCheck, StudentLimit limits, String reasonCode)
            throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("code", "LIMIT_EXCEEDED");
        payload.put("limitType", limitCheck.type);
        payload.put("reasonCode", reasonCode);
        payload.put("limits", limits.toMap());
        Map<String, Object> usage = new LinkedHashMap<>();
        usage.put("dailyTotal", limitCheck.dailyTotal);
        usage.put("monthlyTotal", limitCheck.monthlyTotal);
        usage.put("payLaterOutstanding", limitCheck.payLaterOutstanding);
        payload.put("usage", usage);
        return payload;
    }

    private static class LimitCheckResult {
        private final String type;
        private final String message;
        private final BigDecimal dailyTotal;
        private final BigDecimal monthlyTotal;
        private final BigDecimal payLaterOutstanding;

        private LimitCheckResult(String type, String message) {
            this(type, message, null, null, null);
        }

        private LimitCheckResult(String type, String message, BigDecimal dailyTotal, BigDecimal monthlyTotal,
                                 BigDecimal payLaterOutstanding) {
            this.type = type;
            this.message = message;
            this.dailyTotal = dailyTotal;
            this.monthlyTotal = monthlyTotal;
            this.payLaterOutstanding = payLaterOutstanding;
        }
    }
}
