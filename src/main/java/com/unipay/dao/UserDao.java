package com.unipay.dao;

import com.unipay.db.DBConnection;
import com.unipay.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// DAO class keeps user-related SQL isolated from controllers/services.
public class UserDao {
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash, role, is_active, phone, address, email_verified "
                + "FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getBoolean("is_active"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getBoolean("email_verified")
                );
            }
        }
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash, role, is_active, phone, address, email_verified "
                + "FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getBoolean("is_active"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getBoolean("email_verified")
                );
            }
        }
    }

    public int createUser(User user) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return createUser(conn, user);
        }
    }

    public int createUser(Connection conn, User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, role, is_active, phone, address, email_verified) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getRole());
            stmt.setBoolean(5, user.isActive());
            stmt.setString(6, user.getPhone());
            stmt.setString(7, user.getAddress());
            stmt.setBoolean(8, user.isEmailVerified());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Failed to get generated user id");
            }
        }
    }

    public List<Map<String, Object>> listUsers() throws SQLException {
        return listUsers(null, null, null, null, 1, 20);
    }

    public List<Map<String, Object>> listUsers(String role, Boolean isActive, Boolean isVerified, String search,
                                               int page, int size)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT id, full_name, email, role, is_active, email_verified, phone, address, created_at ");
        sql.append("FROM users WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND role = ?");
            params.add(role.trim().toUpperCase());
        }
        if (isActive != null) {
            sql.append(" AND is_active = ?");
            params.add(isActive);
        }
        if (isVerified != null) {
            sql.append(" AND email_verified = ?");
            params.add(isVerified);
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (full_name LIKE ? OR email LIKE ? OR phone LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY id DESC");
        sql.append(" LIMIT ? OFFSET ?");
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int offset = (safePage - 1) * safeSize;
        params.add(safeSize);
        params.add(offset);
        List<Map<String, Object>> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);
                int index = i + 1;
                if (value instanceof Boolean) {
                    stmt.setBoolean(index, (Boolean) value);
                } else if (value instanceof Integer) {
                    stmt.setInt(index, (Integer) value);
                } else {
                    stmt.setString(index, value.toString());
                }
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("fullName", rs.getString("full_name"));
                row.put("email", rs.getString("email"));
                row.put("role", rs.getString("role"));
                row.put("isActive", rs.getBoolean("is_active"));
                row.put("emailVerified", rs.getBoolean("email_verified"));
                row.put("phone", rs.getString("phone"));
                row.put("address", rs.getString("address"));
                row.put("createdAt", rs.getTimestamp("created_at").toString());
                users.add(row);
            }
            }
        }
        return users;
    }

    public int countUsers(String role, Boolean isActive, Boolean isVerified, String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS total FROM users WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND role = ?");
            params.add(role.trim().toUpperCase());
        }
        if (isActive != null) {
            sql.append(" AND is_active = ?");
            params.add(isActive);
        }
        if (isVerified != null) {
            sql.append(" AND email_verified = ?");
            params.add(isVerified);
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (full_name LIKE ? OR email LIKE ? OR phone LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);
                int index = i + 1;
                if (value instanceof Boolean) {
                    stmt.setBoolean(index, (Boolean) value);
                } else {
                    stmt.setString(index, value.toString());
                }
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    public boolean updateUserStatus(int userId, boolean isActive) throws SQLException {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, isActive);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updatePasswordHash(int userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newHash);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public String findEmailById(int userId) throws SQLException {
        String sql = "SELECT email FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("email");
                }
            }
        }
        return null;
    }

    public String findPasswordHashById(int userId) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password_hash");
                }
            }
        }
        return null;
    }

    public List<String> listAdminEmails() throws SQLException {
        String sql = "SELECT email FROM users WHERE role = 'ADMIN' AND is_active = 1";
        List<String> emails = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                emails.add(rs.getString("email"));
            }
        }
        return emails;
    }
}
