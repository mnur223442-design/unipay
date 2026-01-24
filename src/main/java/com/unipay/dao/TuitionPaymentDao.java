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

public class TuitionPaymentDao {
    public int createPayment(int studentId, BigDecimal amount, String reference, String method, String status)
            throws SQLException {
        String sql = "INSERT INTO tuition_payments (student_id, amount, reference_code, payment_method, status, paid_at) "
                + "VALUES (?, ?, ?, ?, ?, CASE WHEN ? = 'PAID' THEN NOW() ELSE NULL END)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, studentId);
            stmt.setBigDecimal(2, amount);
            stmt.setString(3, reference);
            stmt.setString(4, method);
            stmt.setString(5, status);
            stmt.setString(6, status);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create tuition payment");
    }

    public List<Map<String, Object>> listByStudentId(int studentId) throws SQLException {
        String sql = "SELECT id, amount, status, reference_code, payment_method, created_at, paid_at "
                + "FROM tuition_payments WHERE student_id = ? ORDER BY id DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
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
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    if (rs.getTimestamp("paid_at") != null) {
                        row.put("paidAt", rs.getTimestamp("paid_at").toString());
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> listByStudentCode(String studentCode) throws SQLException {
        String sql = "SELECT tp.id, tp.amount, tp.status, tp.reference_code, tp.payment_method, tp.created_at, "
                + "s.student_id, u.full_name "
                + "FROM tuition_payments tp "
                + "JOIN students s ON tp.student_id = s.id "
                + "JOIN users u ON s.user_id = u.id "
                + "WHERE s.student_id = ? ORDER BY tp.id DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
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
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("studentId", rs.getString("student_id"));
                    row.put("studentName", rs.getString("full_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
