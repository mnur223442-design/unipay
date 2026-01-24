package com.unipay.service;

import com.unipay.app.auth.Session;
import com.unipay.dao.PaymentDao;
import com.unipay.dao.StudentDao;
import com.unipay.dao.StudentLimitDao;
import com.unipay.dao.UserDao;
import com.unipay.dao.WalletDao;
import com.unipay.db.DBConnection;
import com.unipay.model.StudentLimit;
import com.unipay.util.EmailService;
import com.unipay.util.ReferenceUtil;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Service layer encapsulates wallet operations and related notifications.
public class WalletService {
    private final WalletDao walletDao = new WalletDao();
    private final StudentDao studentDao = new StudentDao();
    private final StudentLimitDao studentLimitDao = new StudentLimitDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final EmailService emailService = new EmailService();
    private final UserDao userDao = new UserDao();

    public ServiceResult<Map<String, Object>> getWalletInfo(Session session) throws Exception {
        Map<String, Object> wallet = walletDao.getWalletByUserId(session.getUserId());
        if (wallet == null) {
            try (java.sql.Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                walletDao.ensureWallet(conn, session.getUserId());
                conn.commit();
            }
            wallet = walletDao.getWalletByUserId(session.getUserId());
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("wallet", wallet);
        if ("STUDENT".equalsIgnoreCase(session.getRole())) {
            Integer studentId = studentDao.findStudentIdByUserId(session.getUserId());
            if (studentId != null) {
                StudentLimit limits = studentLimitDao.findLimitsByStudentId(studentId);
                if (limits != null) {
                    payload.put("limits", limits.toMap());
                }
                BigDecimal outstanding = paymentDao.sumStudentPayLaterOutstanding(studentId);
                payload.put("outstandingPayLater", outstanding);
            }
        }
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> addMoney(Session session, Map<String, String> form) throws Exception {
        BigDecimal amount = ValidationUtil.requirePositiveAmount(form, "amount");
        String provider = ValidationUtil.require(form, "provider").toUpperCase();

        if (!"BKASH".equals(provider) && !"NAGAD".equals(provider)
                && !"ROCKET".equals(provider) && !"UPAY".equals(provider)) {
            return ServiceResult.fail(400, "Provider must be BKASH, NAGAD, ROCKET, or UPAY");
        }

        String reference = ReferenceUtil.generateTopupReference();
        Map<String, Object> result = walletDao.addMoney(session.getUserId(), amount, provider, reference);
        sendTopupEmail(session.getUserId(), result);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("reference", reference);
        payload.put("wallet", result.get("wallet"));
        payload.put("message", "Wallet funded successfully.");
        return ServiceResult.ok(payload);
    }

    public List<Map<String, Object>> listTransactions(int userId, int limit) throws Exception {
        return walletDao.listTransactions(userId, limit);
    }

    private void sendTopupEmail(int userId, Map<String, Object> result) {
        try {
            Object walletObj = result.get("wallet");
            Object balanceValue = "";
            if (walletObj instanceof Map) {
                Map<?, ?> wallet = (Map<?, ?>) walletObj;
                balanceValue = wallet.get("balance");
            }
            String subject = "UniPay top-up transaction: " + result.get("reference");
            String body = "Wallet top-up successful.\n\n"
                    + "Transaction ID: " + result.get("reference") + "\n"
                    + "Provider: " + result.get("provider") + "\n"
                    + "Amount: " + result.get("amount") + "\n"
                    + "New balance: " + balanceValue + "\n";
            String email = userDao.findEmailById(userId);
            if (email != null) {
                emailService.sendEmail(email, subject, body);
            }
        } catch (Exception ex) {
            System.out.println("Topup email send failed: " + ex.getMessage());
        }
    }
}
