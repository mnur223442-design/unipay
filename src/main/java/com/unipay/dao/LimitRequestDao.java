package com.unipay.dao;

import com.unipay.db.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LimitRequestDao {
    public int createRequest(int studentId, String requestType, String limitType, BigDecimal requestedValue,
                             BigDecimal paymentAmount, String paymentMethod, Integer merchantId, String purpose,
                             String reason) throws SQLException {
        String sql = "INSERT INTO limit_requests (student_id, request_type, limit_type, requested_value, "
                + "payment_amount, payment_method, merchant_id, purpose, reason) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, studentId);
            stmt.setString(2, requestType);
            stmt.setString(3, limitType);
            if (requestedValue == null) {
                stmt.setNull(4, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(4, requestedValue);
            }
            if (paymentAmount == null) {
                stmt.setNull(5, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(5, paymentAmount);
            }
            stmt.setString(6, paymentMethod);
            if (merchantId == null) {
                stmt.setNull(7, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(7, merchantId);
            }
            stmt.setString(8, purpose);
            stmt.setString(9, reason);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create limit request");
    }

    public List<Map<String, Object>> listRequestsByStudent(int studentId) throws SQLException {
        String sql = "SELECT lr.id, lr.request_type, lr.limit_type, lr.requested_value, lr.payment_amount, "
                + "lr.payment_method, lr.purpose, lr.reason, lr.status, lr.admin_note, lr.created_at, "
                + "m.merchant_name "
                + "FROM limit_requests lr "
                + "LEFT JOIN merchants m ON lr.merchant_id = m.id "
                + "WHERE lr.student_id = ? ORDER BY lr.id DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("requestType", rs.getString("request_type"));
                    row.put("limitType", rs.getString("limit_type"));
                    row.put("requestedValue", rs.getBigDecimal("requested_value"));
                    row.put("paymentAmount", rs.getBigDecimal("payment_amount"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("purpose", rs.getString("purpose"));
                    row.put("reason", rs.getString("reason"));
                    row.put("status", rs.getString("status"));
                    row.put("adminNote", rs.getString("admin_note"));
                    row.put("merchantName", rs.getString("merchant_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> listRequests(String status, String type, String search, int page, int size)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT lr.id, lr.request_type, lr.limit_type, lr.requested_value, ");
        sql.append("lr.payment_amount, lr.payment_method, lr.purpose, lr.reason, lr.status, lr.admin_note, ");
        sql.append("lr.created_at, s.student_id, u.full_name, m.merchant_name ");
        sql.append("FROM limit_requests lr ");
        sql.append("JOIN students s ON lr.student_id = s.id ");
        sql.append("JOIN users u ON s.user_id = u.id ");
        sql.append("LEFT JOIN merchants m ON lr.merchant_id = m.id ");
        sql.append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND lr.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (type != null && !type.trim().isEmpty()) {
            sql.append(" AND lr.request_type = ?");
            params.add(type.trim().toUpperCase());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (s.student_id LIKE ? OR u.full_name LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY lr.id DESC");
        sql.append(" LIMIT ? OFFSET ?");
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int offset = (safePage - 1) * safeSize;
        params.add(safeSize);
        params.add(offset);
        List<Map<String, Object>> rows = new ArrayList<>();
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
                    row.put("requestType", rs.getString("request_type"));
                    row.put("limitType", rs.getString("limit_type"));
                    row.put("requestedValue", rs.getBigDecimal("requested_value"));
                    row.put("paymentAmount", rs.getBigDecimal("payment_amount"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("purpose", rs.getString("purpose"));
                    row.put("reason", rs.getString("reason"));
                    row.put("status", rs.getString("status"));
                    row.put("adminNote", rs.getString("admin_note"));
                    row.put("studentId", rs.getString("student_id"));
                    row.put("studentName", rs.getString("full_name"));
                    row.put("merchantName", rs.getString("merchant_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public int countRequests(String status, String type, String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS total FROM limit_requests lr ");
        sql.append("JOIN students s ON lr.student_id = s.id ");
        sql.append("JOIN users u ON s.user_id = u.id ");
        sql.append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND lr.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (type != null && !type.trim().isEmpty()) {
            sql.append(" AND lr.request_type = ?");
            params.add(type.trim().toUpperCase());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (s.student_id LIKE ? OR u.full_name LIKE ?)");
            String like = "%" + search.trim() + "%";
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

    public Map<String, Object> findById(int requestId) throws SQLException {
        String sql = "SELECT lr.id, lr.student_id, lr.request_type, lr.limit_type, lr.requested_value, "
                + "lr.payment_amount, lr.payment_method, lr.merchant_id, lr.purpose, lr.reason, lr.status "
                + "FROM limit_requests lr WHERE lr.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("studentId", rs.getInt("student_id"));
                row.put("requestType", rs.getString("request_type"));
                row.put("limitType", rs.getString("limit_type"));
                row.put("requestedValue", rs.getBigDecimal("requested_value"));
                row.put("paymentAmount", rs.getBigDecimal("payment_amount"));
                row.put("paymentMethod", rs.getString("payment_method"));
                row.put("merchantId", rs.getInt("merchant_id"));
                row.put("purpose", rs.getString("purpose"));
                row.put("reason", rs.getString("reason"));
                row.put("status", rs.getString("status"));
                return row;
            }
        }
    }

    public boolean updateStatus(int requestId, String status, String adminNote, int resolvedBy) throws SQLException {
        String sql = "UPDATE limit_requests SET status = ?, admin_note = ?, resolved_by = ?, resolved_at = NOW() "
                + "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setString(2, adminNote);
            stmt.setInt(3, resolvedBy);
            stmt.setInt(4, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    public Map<String, Object> findLatestApprovedOverpay(int studentId, String limitType, int merchantId)
            throws SQLException {
        String sql = "SELECT id, reason FROM limit_requests "
                + "WHERE student_id = ? AND merchant_id = ? AND request_type = 'OVERPAY' AND status = 'APPROVED' "
                + "AND (limit_type = ? OR limit_type IS NULL) "
                + "ORDER BY resolved_at DESC, id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, merchantId);
            stmt.setString(3, limitType);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("reason", rs.getString("reason"));
                return row;
            }
        }
    }
}
