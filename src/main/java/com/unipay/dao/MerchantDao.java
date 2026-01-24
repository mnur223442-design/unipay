package com.unipay.dao;

import com.unipay.db.DBConnection;
import com.unipay.model.Merchant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MerchantDao {
    public int createMerchant(Merchant merchant) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return createMerchant(conn, merchant);
        }
    }

    public int createMerchant(Connection conn, Merchant merchant) throws SQLException {
        String sql = "INSERT INTO merchants (user_id, merchant_name, merchant_type) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, merchant.getUserId());
            stmt.setString(2, merchant.getMerchantName());
            stmt.setString(3, merchant.getMerchantType());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Failed to get generated merchant id");
            }
        }
    }

    public Integer findMerchantIdByUserId(int userId) throws SQLException {
        String sql = "SELECT id FROM merchants WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
                return null;
            }
        }
    }

    public List<Map<String, Object>> listMerchants() throws SQLException {
        String sql = "SELECT m.id, u.full_name, m.merchant_name, m.merchant_type "
                + "FROM merchants m JOIN users u ON m.user_id = u.id ORDER BY m.id DESC";
        List<Map<String, Object>> merchants = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("fullName", rs.getString("full_name"));
                row.put("merchantName", rs.getString("merchant_name"));
                row.put("merchantType", rs.getString("merchant_type"));
                merchants.add(row);
            }
        }
        return merchants;
    }

    public Map<String, Object> findMerchantByUserId(int userId) throws SQLException {
        String sql = "SELECT m.id, m.merchant_name, m.merchant_type, u.full_name "
                + "FROM merchants m JOIN users u ON m.user_id = u.id WHERE m.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("merchantId", rs.getInt("id"));
                row.put("merchantName", rs.getString("merchant_name"));
                row.put("merchantType", rs.getString("merchant_type"));
                row.put("contactName", rs.getString("full_name"));
                return row;
            }
        }
    }

    public Map<String, Object> findMerchantById(int merchantId) throws SQLException {
        String sql = "SELECT m.id, m.merchant_name, m.merchant_type, u.full_name, u.email, u.phone, u.address "
                + "FROM merchants m JOIN users u ON m.user_id = u.id WHERE m.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, merchantId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("merchantId", rs.getInt("id"));
                row.put("merchantName", rs.getString("merchant_name"));
                row.put("merchantType", rs.getString("merchant_type"));
                row.put("contactName", rs.getString("full_name"));
                row.put("email", rs.getString("email"));
                row.put("phone", rs.getString("phone"));
                row.put("address", rs.getString("address"));
                return row;
            }
        }
    }
}
