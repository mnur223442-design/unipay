package com.unipay.dao;

import com.unipay.db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RegistrationRequestDao {
    public Integer createRequest(int userId, String role) throws SQLException {
        String sql = "INSERT INTO registration_requests (user_id, role) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setString(2, role);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return null;
    }

    public Map<String, Object> findByUserId(int userId) throws SQLException {
        String sql = "SELECT id, status, role FROM registration_requests WHERE user_id = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("status", rs.getString("status"));
                row.put("role", rs.getString("role"));
                return row;
            }
        }
    }

    public Map<String, Object> findById(int requestId) throws SQLException {
        String sql = "SELECT id, user_id, role, status FROM registration_requests WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("userId", rs.getInt("user_id"));
                row.put("role", rs.getString("role"));
                row.put("status", rs.getString("status"));
                return row;
            }
        }
    }

    public List<Map<String, Object>> listRequests(String status, String role, String search, int page, int size)
            throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT rr.id, rr.status, rr.role, rr.admin_note, rr.created_at, ");
        sql.append("u.id AS user_id, u.full_name, u.email, u.phone, u.address, u.email_verified, u.is_active, ");
        sql.append("s.student_id, s.department, s.level, s.father_name, s.guardian_phone, ");
        sql.append("m.merchant_name, m.merchant_type ");
        sql.append("FROM registration_requests rr ");
        sql.append("JOIN users u ON rr.user_id = u.id ");
        sql.append("LEFT JOIN students s ON u.id = s.user_id ");
        sql.append("LEFT JOIN merchants m ON u.id = m.user_id ");
        sql.append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND rr.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND rr.role = ?");
            params.add(role.trim().toUpperCase());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (u.full_name LIKE ? OR u.email LIKE ? OR s.student_id LIKE ? OR m.merchant_name LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY rr.id DESC");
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
                    row.put("status", rs.getString("status"));
                    row.put("role", rs.getString("role"));
                    row.put("adminNote", rs.getString("admin_note"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    row.put("userId", rs.getInt("user_id"));
                    row.put("fullName", rs.getString("full_name"));
                    row.put("email", rs.getString("email"));
                    row.put("phone", rs.getString("phone"));
                    row.put("address", rs.getString("address"));
                    row.put("emailVerified", rs.getBoolean("email_verified"));
                    row.put("isActive", rs.getBoolean("is_active"));
                    row.put("studentId", rs.getString("student_id"));
                    row.put("department", rs.getString("department"));
                    row.put("level", rs.getString("level"));
                    row.put("fatherName", rs.getString("father_name"));
                    row.put("guardianPhone", rs.getString("guardian_phone"));
                    row.put("merchantName", rs.getString("merchant_name"));
                    row.put("merchantType", rs.getString("merchant_type"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public int countRequests(String status, String role, String search) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) AS total ");
        sql.append("FROM registration_requests rr ");
        sql.append("JOIN users u ON rr.user_id = u.id ");
        sql.append("LEFT JOIN students s ON u.id = s.user_id ");
        sql.append("LEFT JOIN merchants m ON u.id = m.user_id ");
        sql.append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND rr.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND rr.role = ?");
            params.add(role.trim().toUpperCase());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (u.full_name LIKE ? OR u.email LIKE ? OR s.student_id LIKE ? OR m.merchant_name LIKE ?)");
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

    public boolean updateStatus(int requestId, String status, String adminNote, int resolvedBy) throws SQLException {
        String sql = "UPDATE registration_requests SET status = ?, admin_note = ?, resolved_by = ?, "
                + "resolved_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setString(2, adminNote);
            stmt.setInt(3, resolvedBy);
            stmt.setInt(4, requestId);
            return stmt.executeUpdate() > 0;
        }
    }
}
