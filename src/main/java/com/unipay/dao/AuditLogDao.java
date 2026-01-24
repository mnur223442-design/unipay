package com.unipay.dao;

import com.unipay.db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AuditLogDao {
    public void record(int userId, String actionType, String details, String ipAddress) throws SQLException {
        String sql = "INSERT INTO audit_logs (user_id, action_type, action_details, ip_address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, actionType);
            stmt.setString(3, details);
            stmt.setString(4, ipAddress);
            stmt.executeUpdate();
        }
    }

    public List<Map<String, Object>> listLogs(String search, int page, int size) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT a.id, a.action_type, a.action_details, a.ip_address, a.created_at, ");
        sql.append("u.full_name, u.email ");
        sql.append("FROM audit_logs a JOIN users u ON a.user_id = u.id WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (a.action_type LIKE ? OR a.action_details LIKE ? OR u.full_name LIKE ? OR u.email LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY a.id DESC LIMIT ? OFFSET ?");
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
                    row.put("actionType", rs.getString("action_type"));
                    row.put("actionDetails", rs.getString("action_details"));
                    row.put("ipAddress", rs.getString("ip_address"));
                    row.put("actorName", rs.getString("full_name"));
                    row.put("actorEmail", rs.getString("email"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public int countLogs(String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS total FROM audit_logs a JOIN users u ON a.user_id = u.id WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (a.action_type LIKE ? OR a.action_details LIKE ? OR u.full_name LIKE ? OR u.email LIKE ?)");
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
}
