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

public class ReceiptDao {
    public int createReceipt(int merchantId, BigDecimal totalAmount, String receiptCode) throws SQLException {
        String sql = "INSERT INTO receipts (merchant_id, receipt_code, total_amount) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, merchantId);
            stmt.setString(2, receiptCode);
            stmt.setBigDecimal(3, totalAmount);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create receipt");
    }

    public void addReceiptItem(int receiptId, Integer itemId, String itemCode, String itemName, int quantity,
                               BigDecimal unitPrice, BigDecimal lineTotal) throws SQLException {
        String sql = "INSERT INTO receipt_items (receipt_id, item_id, item_code, item_name, quantity, unit_price, line_total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, receiptId);
            if (itemId == null) {
                stmt.setNull(2, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(2, itemId);
            }
            stmt.setString(3, itemCode);
            stmt.setString(4, itemName);
            stmt.setInt(5, quantity);
            stmt.setBigDecimal(6, unitPrice);
            stmt.setBigDecimal(7, lineTotal);
            stmt.executeUpdate();
        }
    }

    public Map<String, Object> findReceiptByCode(String code) throws SQLException {
        String sql = "SELECT r.id, r.merchant_id, r.student_id, r.receipt_code, r.total_amount, r.status, "
                + "r.payment_method, r.payment_reference, r.created_at, r.paid_at, "
                + "m.merchant_name, m.merchant_type, "
                + "s.student_id AS student_code, u.full_name AS student_name, u.email AS student_email "
                + "FROM receipts r "
                + "JOIN merchants m ON r.merchant_id = m.id "
                + "LEFT JOIN students s ON r.student_id = s.id "
                + "LEFT JOIN users u ON s.user_id = u.id "
                + "WHERE r.receipt_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("merchantId", rs.getInt("merchant_id"));
                row.put("studentId", rs.getInt("student_id"));
                row.put("receiptCode", rs.getString("receipt_code"));
                row.put("totalAmount", rs.getBigDecimal("total_amount"));
                row.put("status", rs.getString("status"));
                row.put("paymentMethod", rs.getString("payment_method"));
                row.put("paymentReference", rs.getString("payment_reference"));
                row.put("createdAt", rs.getTimestamp("created_at").toString());
                row.put("paidAt", rs.getTimestamp("paid_at") != null ? rs.getTimestamp("paid_at").toString() : null);
                row.put("merchantName", rs.getString("merchant_name"));
                row.put("merchantType", rs.getString("merchant_type"));
                row.put("studentCode", rs.getString("student_code"));
                row.put("studentName", rs.getString("student_name"));
                row.put("studentEmail", rs.getString("student_email"));
                return row;
            }
        }
    }

    public List<Map<String, Object>> listReceiptItems(int receiptId) throws SQLException {
        String sql = "SELECT id, item_id, item_code, item_name, quantity, unit_price, line_total "
                + "FROM receipt_items WHERE receipt_id = ? ORDER BY id ASC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, receiptId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("itemId", rs.getInt("item_id"));
                    row.put("itemCode", rs.getString("item_code"));
                    row.put("itemName", rs.getString("item_name"));
                    row.put("quantity", rs.getInt("quantity"));
                    row.put("unitPrice", rs.getBigDecimal("unit_price"));
                    row.put("lineTotal", rs.getBigDecimal("line_total"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public boolean markReceiptPaid(int receiptId, int studentId, int paymentId, String paymentMethod,
                                   String paymentReference) throws SQLException {
        String sql = "UPDATE receipts SET status = 'PAID', student_id = ?, payment_id = ?, payment_method = ?, "
                + "payment_reference = ?, paid_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, paymentId);
            stmt.setString(3, paymentMethod);
            stmt.setString(4, paymentReference);
            stmt.setInt(5, receiptId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean markReceiptPaidCash(int receiptId, int studentId) throws SQLException {
        String sql = "UPDATE receipts SET status = 'PAID', student_id = ?, payment_method = 'CASH', paid_at = NOW() "
                + "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, receiptId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Map<String, Object>> listReceiptsByMerchant(int merchantId) throws SQLException {
        String sql = "SELECT r.id, r.receipt_code, r.total_amount, r.status, r.payment_method, r.payment_reference, "
                + "r.created_at, r.paid_at, s.student_id AS student_code, u.full_name AS student_name "
                + "FROM receipts r "
                + "LEFT JOIN students s ON r.student_id = s.id "
                + "LEFT JOIN users u ON s.user_id = u.id "
                + "WHERE r.merchant_id = ? ORDER BY r.id DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, merchantId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("receiptCode", rs.getString("receipt_code"));
                    row.put("totalAmount", rs.getBigDecimal("total_amount"));
                    row.put("status", rs.getString("status"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("paymentReference", rs.getString("payment_reference"));
                    row.put("studentId", rs.getString("student_code"));
                    row.put("studentName", rs.getString("student_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    row.put("paidAt", rs.getTimestamp("paid_at") != null ? rs.getTimestamp("paid_at").toString() : null);
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> listReceiptsByStudent(int studentId) throws SQLException {
        String sql = "SELECT r.id, r.receipt_code, r.total_amount, r.status, r.payment_method, r.payment_reference, "
                + "r.created_at, r.paid_at, m.merchant_name "
                + "FROM receipts r "
                + "JOIN merchants m ON r.merchant_id = m.id "
                + "WHERE r.student_id = ? ORDER BY r.id DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("receiptCode", rs.getString("receipt_code"));
                    row.put("totalAmount", rs.getBigDecimal("total_amount"));
                    row.put("status", rs.getString("status"));
                    row.put("paymentMethod", rs.getString("payment_method"));
                    row.put("paymentReference", rs.getString("payment_reference"));
                    row.put("merchantName", rs.getString("merchant_name"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    row.put("paidAt", rs.getTimestamp("paid_at") != null ? rs.getTimestamp("paid_at").toString() : null);
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
