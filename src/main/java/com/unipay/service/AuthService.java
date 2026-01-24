package com.unipay.service;

import com.unipay.app.auth.Session;
import com.unipay.app.auth.SessionManager;
import com.unipay.dao.AuditLogDao;
import com.unipay.dao.EmailVerificationDao;
import com.unipay.dao.MerchantDao;
import com.unipay.dao.RegistrationRequestDao;
import com.unipay.dao.StudentDao;
import com.unipay.dao.UserDao;
import com.unipay.dao.WalletDao;
import com.unipay.db.DBConfig;
import com.unipay.db.DBConnection;
import com.unipay.model.EmailVerificationToken;
import com.unipay.model.Merchant;
import com.unipay.model.Student;
import com.unipay.model.User;
import com.unipay.util.AuditUtil;
import com.unipay.util.DbUtil;
import com.unipay.util.EmailService;
import com.unipay.util.HashUtil;
import com.unipay.util.TokenUtil;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Service layer encapsulates authentication workflows and keeps controllers thin.
public class AuthService {
    private final UserDao userDao = new UserDao();
    private final StudentDao studentDao = new StudentDao();
    private final MerchantDao merchantDao = new MerchantDao();
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final EmailVerificationDao emailVerificationDao = new EmailVerificationDao();
    private final RegistrationRequestDao registrationRequestDao = new RegistrationRequestDao();
    private final EmailService emailService = new EmailService();
    private final WalletDao walletDao = new WalletDao();

    public ServiceResult<Map<String, Object>> login(Map<String, String> form, String clientIp) throws Exception {
        String email = ValidationUtil.requireEmail(form, "email");
        String password = ValidationUtil.require(form, "password");

        User user = userDao.findByEmail(email);
        if (user == null) {
            return ServiceResult.fail(401, "Invalid email or password");
        }
        if (!user.isEmailVerified()) {
            return ServiceResult.fail(403, "Email not verified. Check your inbox.");
        }
        if (!user.isActive()) {
            Map<String, Object> request = registrationRequestDao.findByUserId(user.getId());
            if (request != null) {
                String status = String.valueOf(request.get("status"));
                if ("PENDING".equalsIgnoreCase(status)) {
                    return ServiceResult.fail(403, "Account pending admin approval.");
                }
                if ("REJECTED".equalsIgnoreCase(status)) {
                    return ServiceResult.fail(403, "Registration rejected. Contact admin.");
                }
            }
            return ServiceResult.fail(403, "User is inactive. Contact admin.");
        }
        if (!HashUtil.verifyPassword(password, user.getPasswordHash())) {
            return ServiceResult.fail(401, "Invalid email or password");
        }
        if (!HashUtil.isBcryptHash(user.getPasswordHash())) {
            userDao.updatePasswordHash(user.getId(), HashUtil.hashPassword(password));
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("userId", user.getId());
        payload.put("fullName", user.getFullName());
        payload.put("role", user.getRole());
        Session session = SessionManager.createSession(user.getId(), user.getRole());
        payload.put("token", session.getToken());
        payload.put("expiresAt", session.getExpiresAt());

        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            Integer studentId = studentDao.findStudentIdByUserId(user.getId());
            payload.put("studentId", studentId);
        } else if ("MERCHANT".equalsIgnoreCase(user.getRole())) {
            Integer merchantId = merchantDao.findMerchantIdByUserId(user.getId());
            payload.put("merchantId", merchantId);
        }

        AuditUtil.safeRecord(auditLogDao, user.getId(), "LOGIN", "Login successful", clientIp);
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> registerStudent(Map<String, String> form, String clientIp)
            throws Exception {
        String fullName = ValidationUtil.require(form, "fullName");
        String email = ValidationUtil.requireEmail(form, "email");
        String password = ValidationUtil.requirePassword(form, "password");
        String phone = ValidationUtil.requirePhone(form, "phone");
        String address = ValidationUtil.require(form, "address");
        String studentIdValue = ValidationUtil.require(form, "studentId");
        String department = ValidationUtil.require(form, "department");
        String level = ValidationUtil.require(form, "level");
        String fatherName = ValidationUtil.require(form, "fatherName");
        String guardianPhone = ValidationUtil.requirePhone(form, "guardianPhone");

        ValidationUtil.requireMaxLength(fullName, 100, "Full name");
        ValidationUtil.requireMaxLength(address, 200, "Address");
        ValidationUtil.requireMaxLength(studentIdValue, 30, "Student ID");
        ValidationUtil.requireMaxLength(department, 80, "Department");
        ValidationUtil.requireMaxLength(level, 20, "Level");
        ValidationUtil.requireMaxLength(fatherName, 100, "Father name");
        ValidationUtil.requireMaxLength(guardianPhone, 20, "Guardian phone");

        if (userDao.findByEmail(email) != null) {
            return ServiceResult.fail(409, "Email already registered");
        }

        boolean institutionalEmail = ValidationUtil.hasEmailDomain(email, "@bscse.uiu.ac.bd");

        Connection conn = null;
        String verificationCode = TokenUtil.generate6DigitCode();
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPasswordHash(HashUtil.hashPassword(password));
            user.setRole("STUDENT");
            user.setActive(false);
            user.setPhone(phone);
            user.setAddress(address);
            user.setEmailVerified(false);

            int userId = userDao.createUser(conn, user);
            Student student = new Student(userId, studentIdValue, department, level, fatherName, guardianPhone);
            int studentRecordId = studentDao.createStudent(conn, student);
            walletDao.ensureWallet(conn, userId);
                BigDecimal creditLimit = institutionalEmail
                    ? BigDecimal.valueOf(DBConfig.getPaymentCreditLimit())
                    : BigDecimal.ZERO;
                studentDao.updateCreditSettings(conn, studentRecordId, creditLimit, false, true);
            Timestamp expiresAt = Timestamp.from(Instant.now().plus(24, ChronoUnit.HOURS));
            emailVerificationDao.createVerification(conn, userId, verificationCode, expiresAt);

            conn.commit();

        String body = "Hello " + fullName + ",\n\n"
            + "Thank you for registering with UniPay. Please verify your email using the code below:\n\n"
            + "Verification code: " + verificationCode + "\n\n"
            + "This code is valid for 24 hours. Do not share it with anyone.\n\n"
            + "If you did not initiate this request, please ignore this email or contact support.";
            boolean emailSent = emailService.sendEmail(email, "Verify your UniPay account", body);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("userId", userId);
            payload.put("studentId", studentRecordId);
            payload.put("emailSent", emailSent);
            payload.put("institutionEmail", institutionalEmail);
            payload.put("afterpayEligible", institutionalEmail);
            payload.put("message", "Registration created. Please verify your email.");
            AuditUtil.safeRecord(auditLogDao, userId, "REGISTER_STUDENT", "Student registration completed", clientIp);
            return ServiceResult.ok(payload);
        } catch (Exception ex) {
            DbUtil.rollbackQuietly(conn);
            throw ex;
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }

    public ServiceResult<Map<String, Object>> registerMerchant(Map<String, String> form, String clientIp)
            throws Exception {
        String fullName = ValidationUtil.require(form, "fullName");
        String email = ValidationUtil.requireEmail(form, "email");
        String password = ValidationUtil.requirePassword(form, "password");
        String phone = ValidationUtil.requirePhone(form, "phone");
        String address = ValidationUtil.require(form, "address");
        String merchantName = ValidationUtil.require(form, "merchantName");
        String merchantType = ValidationUtil.require(form, "merchantType");

        ValidationUtil.requireMaxLength(fullName, 100, "Full name");
        ValidationUtil.requireMaxLength(address, 200, "Address");
        ValidationUtil.requireMaxLength(merchantName, 100, "Merchant name");
        ValidationUtil.requireMaxLength(merchantType, 50, "Merchant type");

        if (userDao.findByEmail(email) != null) {
            return ServiceResult.fail(409, "Email already registered");
        }

        Connection conn = null;
        String verificationCode = TokenUtil.generate6DigitCode();
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPasswordHash(HashUtil.hashPassword(password));
            user.setRole("MERCHANT");
            user.setActive(false);
            user.setPhone(phone);
            user.setAddress(address);
            user.setEmailVerified(false);

            int userId = userDao.createUser(conn, user);
            Merchant merchant = new Merchant(userId, merchantName, merchantType);
            int merchantRecordId = merchantDao.createMerchant(conn, merchant);
            Timestamp expiresAt = Timestamp.from(Instant.now().plus(24, ChronoUnit.HOURS));
            emailVerificationDao.createVerification(conn, userId, verificationCode, expiresAt);

            conn.commit();

        String body = "Hello " + fullName + ",\n\n"
            + "Thank you for registering your merchant profile with UniPay. Please verify your email using the code below:\n\n"
            + "Verification code: " + verificationCode + "\n\n"
            + "This code is valid for 24 hours. Do not share it with anyone.\n\n"
            + "If you did not initiate this request, please ignore this email or contact support.";
            boolean emailSent = emailService.sendEmail(email, "Verify your UniPay account", body);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", true);
            payload.put("userId", userId);
            payload.put("merchantId", merchantRecordId);
            payload.put("emailSent", emailSent);
            payload.put("message", "Registration created. Please verify your email.");
            AuditUtil.safeRecord(auditLogDao, userId, "REGISTER_MERCHANT", "Merchant registration completed", clientIp);
            return ServiceResult.ok(payload);
        } catch (Exception ex) {
            DbUtil.rollbackQuietly(conn);
            throw ex;
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }

    public ServiceResult<Map<String, Object>> verifyEmail(String token, String clientIp) {
        // Legacy endpoint kept to avoid breaking old links
        return ServiceResult.fail(410, "Email verification now uses 6-digit codes. Please enter the code sent to your email.");
    }

    public ServiceResult<Map<String, Object>> verifyCode(Map<String, String> form, String clientIp) throws Exception {
        String email = ValidationUtil.requireEmail(form, "email");
        String code = ValidationUtil.require(form, "code");
        if (!code.matches("\\d{6}")) {
            return ServiceResult.fail(400, "Verification code must be 6 digits");
        }

        User user = userDao.findByEmail(email);
        if (user == null) {
            return ServiceResult.fail(404, "User not found");
        }

        EmailVerificationToken record = emailVerificationDao.findByUserId(user.getId());
        if (record == null) {
            return ServiceResult.fail(404, "Verification record not found. Please resend the code.");
        }
        if (record.getVerifiedAt() != null) {
            return ServiceResult.fail(410, "Email already verified");
        }
        if (record.getExpiresAt() != null
                && record.getExpiresAt().before(new Timestamp(System.currentTimeMillis()))) {
            return ServiceResult.fail(410, "Verification code expired. Please resend.");
        }
        if (record.getAttempts() >= 5) {
            return ServiceResult.fail(429, "Too many failed attempts. Please resend the code.");
        }

        if (!record.getVerificationCode().equals(code.trim())) {
            emailVerificationDao.incrementAttempts(record.getId());
            return ServiceResult.fail(401, "Incorrect verification code");
        }

        emailVerificationDao.markUserVerified(user.getId());
        emailVerificationDao.markVerified(record.getId());
        AuditUtil.safeRecord(auditLogDao, user.getId(), "EMAIL_VERIFIED", "Email verified with code", clientIp);

        if (!user.isActive()) {
            Map<String, Object> existing = registrationRequestDao.findByUserId(user.getId());
            if (existing == null) {
                registrationRequestDao.createRequest(user.getId(), user.getRole());
                notifyAdmins(user);
            }
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Email verified. Your account request was sent to admin for approval.");
        return ServiceResult.ok(payload);
    }

    private void notifyAdmins(User user) {
        try {
            List<String> admins = userDao.listAdminEmails();
            if (admins.isEmpty()) {
                return;
            }
            String subject = "UniPay registration approval needed";
            String body = "A new " + user.getRole().toLowerCase() + " registration is pending approval.\n\n"
                    + "Name: " + user.getFullName() + "\n"
                    + "Email: " + user.getEmail() + "\n"
                    + "Role: " + user.getRole() + "\n\n"
                    + "Review requests in the admin dashboard.";
            for (String adminEmail : admins) {
                emailService.sendEmail(adminEmail, subject, body);
            }
        } catch (Exception ex) {
            System.out.println("Admin notification failed: " + ex.getMessage());
        }
    }

    public ServiceResult<Map<String, Object>> resendVerification(Map<String, String> form) throws Exception {
        String email = ValidationUtil.requireEmail(form, "email");
        User user = userDao.findByEmail(email);
        if (user == null) {
            return ServiceResult.fail(404, "User not found");
        }
        if (user.isEmailVerified()) {
            return ServiceResult.fail(400, "Email already verified");
        }

        String verificationCode = TokenUtil.generate6DigitCode();
        Timestamp expiresAt = Timestamp.from(Instant.now().plus(24, ChronoUnit.HOURS));
        emailVerificationDao.createVerification(user.getId(), verificationCode, expiresAt);

        String body = "Hello " + user.getFullName() + ",\n\n"
            + "We received a request to verify your UniPay account. Use the code below:\n\n"
            + "Verification code: " + verificationCode + "\n\n"
            + "This code is valid for 24 hours. Do not share it with anyone.\n\n"
            + "If you did not initiate this request, please ignore this email or contact support.";
        boolean emailSent = emailService.sendEmail(user.getEmail(), "Verify your UniPay account", body);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("emailSent", emailSent);
        payload.put("message", "Verification email sent.");
        return ServiceResult.ok(payload);
    }
}
