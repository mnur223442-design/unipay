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

public class WalletDao {
    public void ensureWallet(Connection conn, int userId) throws SQLException {
        String checkSql = "SELECT id FROM wallets WHERE user_id = ?";
        try (PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setInt(1, userId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        String insertSql = "INSERT INTO wallets (user_id, balance, currency) VALUES (?, 0.00, 'BDT')";
        try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
            insert.setInt(1, userId);
            insert.executeUpdate();
        }
    }

    public Map<String, Object> getWalletByUserId(int userId) throws SQLException {
        String sql = "SELECT id, balance, currency, updated_at FROM wallets WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("walletId", rs.getInt("id"));
                row.put("balance", rs.getBigDecimal("balance"));
                row.put("currency", rs.getString("currency"));
                row.put("updatedAt", rs.getTimestamp("updated_at").toString());
                return row;
            }
        }
    }

    public Map<String, Object> getWalletByStudentId(int studentRecordId) throws SQLException {
        String sql = "SELECT w.id, w.balance, w.currency, w.updated_at "
                + "FROM wallets w JOIN students s ON w.user_id = s.user_id WHERE s.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentRecordId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("walletId", rs.getInt("id"));
                row.put("balance", rs.getBigDecimal("balance"));
                row.put("currency", rs.getString("currency"));
                row.put("updatedAt", rs.getTimestamp("updated_at").toString());
                return row;
            }
        }
    }

    public Map<String, Object> addMoney(int userId, BigDecimal amount, String provider, String reference) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            ensureWallet(conn, userId);

            int walletId = getWalletId(conn, userId);
            String insertTx = "INSERT INTO wallet_transactions (wallet_id, amount, provider, reference_code, status) "
                    + "VALUES (?, ?, ?, ?, 'SUCCESS')";
            try (PreparedStatement stmt = conn.prepareStatement(insertTx, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, walletId);
                stmt.setBigDecimal(2, amount);
                stmt.setString(3, provider);
                stmt.setString(4, reference);
                stmt.executeUpdate();
            }

            String updateWallet = "UPDATE wallets SET balance = balance + ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateWallet)) {
                stmt.setBigDecimal(1, amount);
                stmt.setInt(2, walletId);
                stmt.executeUpdate();
            }

            conn.commit();

            Map<String, Object> wallet = getWalletByUserId(userId);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("reference", reference);
            result.put("provider", provider);
            result.put("amount", amount);
            result.put("wallet", wallet);
            return result;
        }
    }

    public boolean debitWallet(int userId, BigDecimal amount) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            ensureWallet(conn, userId);
            int walletId = getWalletId(conn, userId);

            String checkSql = "SELECT balance FROM wallets WHERE id = ? FOR UPDATE";
            BigDecimal balance;
            try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
                stmt.setInt(1, walletId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    balance = rs.getBigDecimal("balance");
                }
            }

            if (balance.compareTo(amount) < 0) {
                conn.rollback();
                return false;
            }

            String updateSql = "UPDATE wallets SET balance = balance - ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setBigDecimal(1, amount);
                stmt.setInt(2, walletId);
                stmt.executeUpdate();
            }
            conn.commit();
            return true;
        }
    }

    public List<Map<String, Object>> listTransactions(int userId, int limit) throws SQLException {
        String sql = "SELECT wt.id, wt.amount, wt.provider, wt.reference_code, wt.status, wt.created_at "
                + "FROM wallet_transactions wt JOIN wallets w ON wt.wallet_id = w.id "
                + "WHERE w.user_id = ? ORDER BY wt.id DESC LIMIT ?";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("amount", rs.getBigDecimal("amount"));
                    row.put("provider", rs.getString("provider"));
                    row.put("reference", rs.getString("reference_code"));
                    row.put("status", rs.getString("status"));
                    row.put("createdAt", rs.getTimestamp("created_at").toString());
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private int getWalletId(Connection conn, int userId) throws SQLException {
        String sql = "SELECT id FROM wallets WHERE user_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
                throw new SQLException("Wallet not found");
            }
        }
    }
}
