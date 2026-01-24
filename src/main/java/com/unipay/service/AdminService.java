package com.unipay.service;

import com.unipay.dao.AuditLogDao;
import com.unipay.dao.PaymentDao;
import com.unipay.dao.StudentLimitDao;
import com.unipay.dao.UserDao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// Service layer groups admin-only operations for clarity and reuse.
public class AdminService {
    private final UserDao userDao = new UserDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final AuditLogDao auditLogDao = new AuditLogDao();
    private final StudentLimitDao studentLimitDao = new StudentLimitDao();

    public List<Map<String, Object>> listUsers(String role, Boolean active, Boolean verified, String search,
                                               int page, int size) throws Exception {
        return userDao.listUsers(role, active, verified, search, page, size);
    }

    public int countUsers(String role, Boolean active, Boolean verified, String search) throws Exception {
        return userDao.countUsers(role, active, verified, search);
    }

    public boolean updateUserStatus(int userId, boolean isActive) throws Exception {
        return userDao.updateUserStatus(userId, isActive);
    }

    public List<Map<String, Object>> listPayments(String status, String method, String search, int page, int size)
            throws Exception {
        return paymentDao.listAllPayments(status, method, search, page, size);
    }

    public int countPayments(String status, String method, String search) throws Exception {
        return paymentDao.countPayments(status, method, search);
    }

    public List<Map<String, Object>> listAuditLogs(String search, int page, int size) throws Exception {
        return auditLogDao.listLogs(search, page, size);
    }

    public int countAuditLogs(String search) throws Exception {
        return auditLogDao.countLogs(search);
    }

    public List<Map<String, Object>> listDailyTotals(String from, String to) throws Exception {
        return paymentDao.listDailyTotals(from, to);
    }

    public List<Map<String, Object>> listStudentLimits() throws Exception {
        return studentLimitDao.listStudentsWithLimits();
    }

    public boolean updateStudentLimits(int studentId, BigDecimal dailyLimit, BigDecimal maxPerTransaction,
                                       BigDecimal monthlyLimit, BigDecimal creditLimit,
                                       boolean allowEmergencyOverride) throws Exception {
        return studentLimitDao.updateLimits(studentId, dailyLimit, maxPerTransaction,
                monthlyLimit, creditLimit, allowEmergencyOverride);
    }

    public int updateMaxPerTransactionForAll(BigDecimal maxPerTransaction) throws Exception {
        return studentLimitDao.updateMaxPerTransactionForAll(maxPerTransaction);
    }
}
