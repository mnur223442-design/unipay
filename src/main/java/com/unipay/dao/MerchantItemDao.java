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

public class MerchantItemDao {
    public int createItem(int merchantId, String itemCode, String itemName, BigDecimal price, int stockQty)
            throws SQLException {
        String sql = "INSERT INTO merchant_items (merchant_id, item_code, item_name, price, stock_qty) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, merchantId);
            stmt.setString(2, itemCode);
            stmt.setString(3, itemName);
            stmt.setBigDecimal(4, price);
            stmt.setInt(5, stockQty);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create merchant item");
    }

    public List<Map<String, Object>> listItems(int merchantId, String search) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT id, item_code, item_name, price, stock_qty, is_active, created_at, updated_at ");
        sql.append("FROM merchant_items WHERE merchant_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(merchantId);
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (item_code LIKE ? OR item_name LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY id DESC");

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
                    row.put("itemCode", rs.getString("item_code"));
                    row.put("itemName", rs.getString("item_name"));
                    row.put("price", rs.getBigDecimal("price"));
                    row.put("stockQty", rs.getInt("stock_qty"));
                    row.put("isActive", rs.getBoolean("is_active"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    row.put("updatedAt", rs.getTimestamp("updated_at").toString());
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public Map<String, Object> findItemById(int merchantId, int itemId) throws SQLException {
        String sql = "SELECT id, item_code, item_name, price FROM merchant_items "
                + "WHERE id = ? AND merchant_id = ? AND is_active = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            stmt.setInt(2, merchantId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("itemCode", rs.getString("item_code"));
                row.put("itemName", rs.getString("item_name"));
                row.put("price", rs.getBigDecimal("price"));
                return row;
            }
        }
    }
}
