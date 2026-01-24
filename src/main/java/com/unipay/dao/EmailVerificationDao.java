package com.unipay.dao;

import com.unipay.db.DBConnection;
import com.unipay.model.EmailVerificationToken;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class EmailVerificationDao {
    public void createVerification(Connection conn, int userId, String verificationCode, Timestamp expiresAt) throws SQLException {
        String sql = "INSERT INTO email_verifications (user_id, verification_code, expires_at, attempts) VALUES (?, ?, ?, 0) " +
                "ON DUPLICATE KEY UPDATE verification_code = ?, expires_at = ?, verified_at = NULL, attempts = 0";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, verificationCode);
            stmt.setTimestamp(3, expiresAt);
            stmt.setString(4, verificationCode);
            stmt.setTimestamp(5, expiresAt);
            stmt.executeUpdate();
        }
    }

    public void createVerification(int userId, String verificationCode, Timestamp expiresAt) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            createVerification(conn, userId, verificationCode, expiresAt);
        }
    }

    public EmailVerificationToken findByUserId(int userId) throws SQLException {
        String sql = "SELECT id, user_id, verification_code, expires_at, verified_at, attempts FROM email_verifications WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                EmailVerificationToken record = new EmailVerificationToken();
                record.setId(rs.getInt("id"));
                record.setUserId(rs.getInt("user_id"));
                record.setVerificationCode(rs.getString("verification_code"));
                record.setExpiresAt(rs.getTimestamp("expires_at"));
                record.setVerifiedAt(rs.getTimestamp("verified_at"));
                record.setAttempts(rs.getInt("attempts"));
                return record;
            }
        }
    }

    public boolean markVerified(int tokenId) throws SQLException {
        String sql = "UPDATE email_verifications SET verified_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tokenId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean incrementAttempts(int tokenId) throws SQLException {
        String sql = "UPDATE email_verifications SET attempts = attempts + 1 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tokenId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean markUserVerified(int userId) throws SQLException {
        String sql = "UPDATE users SET email_verified = 1, is_active = 1 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean hasActiveToken(int userId) throws SQLException {
        String sql = "SELECT id FROM email_verifications WHERE user_id = ? AND verified_at IS NULL AND expires_at > NOW() LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
}
