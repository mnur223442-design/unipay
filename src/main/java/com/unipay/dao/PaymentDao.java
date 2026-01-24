package com.unipay.dao;

import com.unipay.db.DBConnection;
import com.unipay.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PaymentDao {
    public int createPayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (student_id, merchant_id, amount, status, reference_code, purpose, "
                + "payment_method, limit_override, override_reason) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, payment.getStudentId());
            stmt.setInt(2, payment.getMerchantId());
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setString(4, payment.getStatus());
            stmt.setString(5, payment.getReferenceCode());
            stmt.setString(6, payment.getPurpose());
            stmt.setString(7, payment.getPaymentMethod());
            stmt.setBoolean(8, payment.isLimitOverride());
            stmt.setString(9, payment.getOverrideReason());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Failed to get generated payment id");
            }
        }
    }

    public List<Map<String, Object>> listPaymentsByStudent(int studentId) throws SQLException {
        String sql = "SELECT p.id, p.amount, p.status, p.reference_code, p.created_at, "
                + "p.purpose, p.payment_method, p.limit_override, p.override_reason, m.merchant_name "
                + "FROM payments p JOIN merchants m ON p.merchant_id = m.id "
                + "WHERE p.student_id = ? ORDER BY p.id DESC";
        List<Map<String, Object>> payments = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("amount", rs.getBigDecimal("amount"));
                    row.put("status", rs.getString("status"));
                    row.put("reference", rs.getString("reference_code"));
                    row.put("purpose", rs.getString("purpose"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("limitOverride", rs.getBoolean("limit_override"));
                    row.put("overrideReason", rs.getString("override_reason"));
                    row.put("merchantName", rs.getString("merchant_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    payments.add(row);
                }
            }
        }
        return payments;
    }

    public List<Map<String, Object>> listPaymentsByStudentCode(String studentCode) throws SQLException {
        String sql = "SELECT p.id, p.amount, p.status, p.reference_code, p.created_at, "
                + "p.purpose, p.payment_method, p.limit_override, p.override_reason, m.merchant_name "
                + "FROM payments p "
                + "JOIN merchants m ON p.merchant_id = m.id "
                + "JOIN students s ON p.student_id = s.id "
                + "WHERE s.student_id = ? ORDER BY p.id DESC";
        List<Map<String, Object>> payments = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentCode);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("amount", rs.getBigDecimal("amount"));
                    row.put("status", rs.getString("status"));
                    row.put("reference", rs.getString("reference_code"));
                    row.put("purpose", rs.getString("purpose"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("limitOverride", rs.getBoolean("limit_override"));
                    row.put("overrideReason", rs.getString("override_reason"));
                    row.put("merchantName", rs.getString("merchant_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    payments.add(row);
                }
            }
        }
        return payments;
    }

    public List<Map<String, Object>> listPaymentsByMerchant(int merchantId) throws SQLException {
        String sql = "SELECT p.id, p.amount, p.status, p.reference_code, p.created_at, "
                + "p.purpose, p.payment_method, p.limit_override, p.override_reason, s.student_id, u.full_name "
                + "FROM payments p "
                + "JOIN students s ON p.student_id = s.id "
                + "JOIN users u ON s.user_id = u.id "
                + "WHERE p.merchant_id = ? ORDER BY p.id DESC";
        List<Map<String, Object>> payments = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, merchantId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("amount", rs.getBigDecimal("amount"));
                    row.put("status", rs.getString("status"));
                    row.put("reference", rs.getString("reference_code"));
                    row.put("purpose", rs.getString("purpose"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("limitOverride", rs.getBoolean("limit_override"));
                    row.put("overrideReason", rs.getString("override_reason"));
                    row.put("studentId", rs.getString("student_id"));
                    row.put("studentName", rs.getString("full_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    payments.add(row);
                }
            }
        }
        return payments;
    }

    public List<Map<String, Object>> listAllPayments() throws SQLException {
        return listAllPayments(null, null, null, 1, 20);
    }

    public List<Map<String, Object>> listAllPayments(String status, String method, String search, int page, int size)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT p.id, p.amount, p.status, p.reference_code, p.created_at, ");
        sql.append("p.purpose, p.payment_method, p.limit_override, p.override_reason, ");
        sql.append("s.student_id, u.full_name AS student_name, ");
        sql.append("m.merchant_name ");
        sql.append("FROM payments p ");
        sql.append("JOIN students s ON p.student_id = s.id ");
        sql.append("JOIN users u ON s.user_id = u.id ");
        sql.append("JOIN merchants m ON p.merchant_id = m.id ");
        sql.append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND p.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (method != null && !method.trim().isEmpty()) {
            sql.append(" AND p.payment_method = ?");
            params.add(method.trim().toUpperCase());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (p.reference_code LIKE ? OR u.full_name LIKE ? OR s.student_id LIKE ? OR m.merchant_name LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY p.id DESC");
        sql.append(" LIMIT ? OFFSET ?");
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int offset = (safePage - 1) * safeSize;
        params.add(safeSize);
        params.add(offset);
        List<Map<String, Object>> payments = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);
                int index = i + 1;
                if (value instanceof Integer) {
                    stmt.setInt(index, (Integer) value);
                } else {
                    stmt.setString(index, value.toString());
                }
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("amount", rs.getBigDecimal("amount"));
                    row.put("status", rs.getString("status"));
                    row.put("reference", rs.getString("reference_code"));
                    row.put("purpose", rs.getString("purpose"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("limitOverride", rs.getBoolean("limit_override"));
                    row.put("overrideReason", rs.getString("override_reason"));
                    row.put("studentId", rs.getString("student_id"));
                    row.put("studentName", rs.getString("student_name"));
                    row.put("merchantName", rs.getString("merchant_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    payments.add(row);
                }
            }
        }
        return payments;
    }

    public int countPayments(String status, String method, String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS total FROM payments p ");
        sql.append("JOIN students s ON p.student_id = s.id ");
        sql.append("JOIN users u ON s.user_id = u.id ");
        sql.append("JOIN merchants m ON p.merchant_id = m.id ");
        sql.append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND p.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (method != null && !method.trim().isEmpty()) {
            sql.append(" AND p.payment_method = ?");
            params.add(method.trim().toUpperCase());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (p.reference_code LIKE ? OR u.full_name LIKE ? OR s.student_id LIKE ? OR m.merchant_name LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setString(i + 1, params.get(i).toString());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    public boolean updatePaymentStatus(int paymentId, String status) throws SQLException {
        String sql = "UPDATE payments SET status = ?, paid_at = CASE WHEN ? = 'PAID' THEN NOW() ELSE NULL END "
                + "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setString(2, status);
            stmt.setInt(3, paymentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public Map<String, Object> getPaymentNotificationInfo(int paymentId) throws SQLException {
        String sql = "SELECT p.amount, p.status, p.reference_code, p.purpose, p.payment_method, "
                + "p.limit_override, p.override_reason, "
                + "s.student_id, su.full_name AS student_name, su.email AS student_email, "
                + "m.merchant_name, mu.full_name AS merchant_contact, mu.email AS merchant_email "
                + "FROM payments p "
                + "JOIN students s ON p.student_id = s.id "
                + "JOIN users su ON s.user_id = su.id "
                + "JOIN merchants m ON p.merchant_id = m.id "
                + "JOIN users mu ON m.user_id = mu.id "
                + "WHERE p.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, paymentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("amount", rs.getBigDecimal("amount"));
                row.put("status", rs.getString("status"));
                row.put("reference", rs.getString("reference_code"));
                row.put("purpose", rs.getString("purpose"));
                row.put("paymentMethod", rs.getString("payment_method"));
                row.put("limitOverride", rs.getBoolean("limit_override"));
                row.put("overrideReason", rs.getString("override_reason"));
                row.put("studentId", rs.getString("student_id"));
                row.put("studentName", rs.getString("student_name"));
                row.put("studentEmail", rs.getString("student_email"));
                row.put("merchantName", rs.getString("merchant_name"));
                row.put("merchantContact", rs.getString("merchant_contact"));
                row.put("merchantEmail", rs.getString("merchant_email"));
                return row;
            }
        }
    }

    public Map<String, Object> findPaymentByReference(String reference) throws SQLException {
        String sql = "SELECT p.id, p.amount, p.status, p.reference_code, p.created_at, "
                + "p.purpose, p.payment_method, p.limit_override, p.override_reason, "
                + "s.student_id, su.full_name AS student_name, su.id AS student_user_id, "
                + "m.id AS merchant_id, m.merchant_name, mu.full_name AS merchant_contact, mu.id AS merchant_user_id "
                + "FROM payments p "
                + "JOIN students s ON p.student_id = s.id "
                + "JOIN users su ON s.user_id = su.id "
                + "JOIN merchants m ON p.merchant_id = m.id "
                + "JOIN users mu ON m.user_id = mu.id "
                + "WHERE p.reference_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, reference);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("amount", rs.getBigDecimal("amount"));
                row.put("status", rs.getString("status"));
                row.put("reference", rs.getString("reference_code"));
                row.put("purpose", rs.getString("purpose"));
                row.put("paymentMethod", rs.getString("payment_method"));
                row.put("limitOverride", rs.getBoolean("limit_override"));
                row.put("overrideReason", rs.getString("override_reason"));
                row.put("studentId", rs.getString("student_id"));
                row.put("studentName", rs.getString("student_name"));
                row.put("studentUserId", rs.getInt("student_user_id"));
                row.put("merchantId", rs.getInt("merchant_id"));
                row.put("merchantName", rs.getString("merchant_name"));
                row.put("merchantContact", rs.getString("merchant_contact"));
                row.put("merchantUserId", rs.getInt("merchant_user_id"));
                row.put("createdAt", rs.getTimestamp("created_at").toString());
                return row;
            }
        }
    }

    public java.math.BigDecimal sumStudentPaymentsToday(int studentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total "
                + "FROM payments WHERE student_id = ? AND DATE(created_at) = CURDATE() AND status <> 'FAILED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }
        return java.math.BigDecimal.ZERO;
    }

    public java.math.BigDecimal sumStudentPaymentsThisMonth(int studentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total "
                + "FROM payments WHERE student_id = ? "
                + "AND YEAR(created_at) = YEAR(CURDATE()) "
                + "AND MONTH(created_at) = MONTH(CURDATE()) "
                + "AND status <> 'FAILED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }
        return java.math.BigDecimal.ZERO;
    }

    public java.math.BigDecimal sumStudentPayLaterOutstanding(int studentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total "
                + "FROM payments WHERE student_id = ? AND payment_method = 'PAY_LATER' AND status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }
        return java.math.BigDecimal.ZERO;
    }

    public List<Map<String, Object>> listDailyTotals(String from, String to) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DATE(p.created_at) AS day, ");
        sql.append("COUNT(*) AS payment_count, ");
        sql.append("SUM(p.amount) AS total_amount, ");
        sql.append("SUM(CASE WHEN p.status = 'PAID' THEN p.amount ELSE 0 END) AS paid_amount, ");
        sql.append("SUM(CASE WHEN p.status = 'PENDING' THEN p.amount ELSE 0 END) AS pending_amount, ");
        sql.append("SUM(CASE WHEN p.status = 'FAILED' THEN p.amount ELSE 0 END) AS failed_amount ");
        sql.append("FROM payments p WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (from != null && !from.trim().isEmpty()) {
            sql.append(" AND DATE(p.created_at) >= ?");
            params.add(from.trim());
        }
        if (to != null && !to.trim().isEmpty()) {
            sql.append(" AND DATE(p.created_at) <= ?");
            params.add(to.trim());
        }
        sql.append(" GROUP BY DATE(p.created_at) ORDER BY DATE(p.created_at) DESC");
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setString(i + 1, params.get(i).toString());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("day", rs.getDate("day").toString());
                    row.put("paymentCount", rs.getInt("payment_count"));
                    row.put("totalAmount", rs.getBigDecimal("total_amount"));
                    row.put("paidAmount", rs.getBigDecimal("paid_amount"));
                    row.put("pendingAmount", rs.getBigDecimal("pending_amount"));
                    row.put("failedAmount", rs.getBigDecimal("failed_amount"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
