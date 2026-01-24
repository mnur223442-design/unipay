package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.AuditLogDao;
import com.unipay.dao.RegistrationRequestDao;
import com.unipay.dao.UserDao;
import com.unipay.model.User;
import com.unipay.util.AuditUtil;
import com.unipay.util.AuthUtil;
import com.unipay.util.EmailService;
import com.unipay.util.HttpUtil;
import com.unipay.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class AdminRegistrationDecisionHandler implements RouteHandler {
    private final RegistrationRequestDao registrationRequestDao = new RegistrationRequestDao();
    private final UserDao userDao = new UserDao();
    private final EmailService emailService = new EmailService();
    private final AuditLogDao auditLogDao = new AuditLogDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireRole(context, "ADMIN");
        Map<String, String> form = context.getFormParams();
        int requestId = Integer.parseInt(ValidationUtil.require(form, "requestId"));
        String decision = ValidationUtil.require(form, "decision").toUpperCase();
        String adminNote = form.get("adminNote");
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            HttpUtil.sendError(context.getExchange(), 400, "Decision must be APPROVED or REJECTED");
            return;
        }

        Map<String, Object> request = registrationRequestDao.findById(requestId);
        if (request == null) {
            HttpUtil.sendError(context.getExchange(), 404, "Registration request not found");
            return;
        }
        if (!"PENDING".equalsIgnoreCase(String.valueOf(request.get("status")))) {
            HttpUtil.sendError(context.getExchange(), 409, "Request already processed");
            return;
        }

        int userId = (int) request.get("userId");
        boolean activate = "APPROVED".equals(decision);
        boolean updated = userDao.updateUserStatus(userId, activate);
        if (!updated) {
            HttpUtil.sendError(context.getExchange(), 404, "User not found");
            return;
        }

        registrationRequestDao.updateStatus(requestId, decision, adminNote, session.getUserId());
        notifyUser(userId, activate, adminNote);
        AuditUtil.safeRecord(auditLogDao, session.getUserId(), "ADMIN_REGISTRATION_DECISION",
                decision + " registration for user " + userId, context.getClientIp());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Registration request updated");
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }

    private void notifyUser(int userId, boolean approved, String adminNote) {
        try {
            User user = userDao.findById(userId);
            if (user == null) {
                return;
            }
            String subject = approved ? "UniPay registration approved" : "UniPay registration rejected";
            String body = "Hello " + user.getFullName() + ",\n\n"
                    + (approved
                    ? "Your UniPay account has been approved. You can now log in."
                    : "Your UniPay registration was rejected. Please contact support for help.")
                    + "\n";
            if (adminNote != null && !adminNote.trim().isEmpty()) {
                body += "\nAdmin note: " + adminNote.trim() + "\n";
            }
            emailService.sendEmail(user.getEmail(), subject, body);
        } catch (Exception ex) {
            System.out.println("Registration decision email failed: " + ex.getMessage());
        }
    }
}
