package com.unipay.util;

import com.unipay.dao.AuditLogDao;

public class AuditUtil {
    private AuditUtil() {
    }

    public static void safeRecord(AuditLogDao auditLogDao, int userId, String actionType, String details, String ip) {
        try {
            auditLogDao.record(userId, actionType, details, ip);
        } catch (Exception ex) {
            // Avoid failing main flow if audit logging fails.
        }
    }
}
