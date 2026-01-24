package com.unipay.dao;

import com.unipay.db.DBConfig;
import com.unipay.db.DBConnection;
import com.unipay.model.StudentLimit;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentLimitDao {
    public StudentLimit findLimitsByStudentId(int studentId) throws SQLException {
        String sql = "SELECT daily_limit, max_per_txn, monthly_limit, credit_limit, allow_emergency_override, "
                + "override_locked "
                + "FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return buildLimit(
                        rs.getBigDecimal("daily_limit"),
                        rs.getBigDecimal("max_per_txn"),
                        rs.getBigDecimal("monthly_limit"),
                        rs.getBigDecimal("credit_limit"),
                        rs.getInt("allow_emergency_override") == 1,
                        rs.getInt("override_locked") == 1
                );
            }
        }
    }

    public StudentLimit findLimitsByUserId(int userId) throws SQLException {
        String sql = "SELECT s.daily_limit, s.max_per_txn, s.monthly_limit, s.credit_limit, "
                + "s.allow_emergency_override, s.override_locked "
                + "FROM students s WHERE s.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return buildLimit(
                        rs.getBigDecimal("daily_limit"),
                        rs.getBigDecimal("max_per_txn"),
                        rs.getBigDecimal("monthly_limit"),
                        rs.getBigDecimal("credit_limit"),
                        rs.getInt("allow_emergency_override") == 1,
                        rs.getInt("override_locked") == 1
                );
            }
        }
    }

    public boolean updateLimits(int studentId, BigDecimal dailyLimit, BigDecimal maxPerTransaction,
                                BigDecimal monthlyLimit, BigDecimal creditLimit, boolean allowEmergencyOverride)
            throws SQLException {
        String sql = "UPDATE students SET daily_limit = ?, max_per_txn = ?, monthly_limit = ?, credit_limit = ?, "
                + "allow_emergency_override = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (dailyLimit == null) {
                stmt.setNull(1, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(1, dailyLimit);
            }
            if (maxPerTransaction == null) {
                stmt.setNull(2, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(2, maxPerTransaction);
            }
            if (monthlyLimit == null) {
                stmt.setNull(3, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(3, monthlyLimit);
            }
            if (creditLimit == null) {
                stmt.setNull(4, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(4, creditLimit);
            }
            stmt.setBoolean(5, allowEmergencyOverride);
            stmt.setInt(6, studentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateOverrideStatus(int studentId, boolean allowEmergencyOverride, boolean overrideLocked)
            throws SQLException {
        String sql = "UPDATE students SET allow_emergency_override = ?, override_locked = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, allowEmergencyOverride);
            stmt.setBoolean(2, overrideLocked);
            stmt.setInt(3, studentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Map<String, Object>> listStudentsWithLimits() throws SQLException {
        String sql = "SELECT s.id, s.student_id, s.department, s.level, s.daily_limit, s.max_per_txn, "
                + "s.monthly_limit, s.credit_limit, s.allow_emergency_override, s.override_locked, u.full_name "
                + "FROM students s JOIN users u ON s.user_id = u.id ORDER BY s.id DESC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                StudentLimit limit = buildLimit(
                        rs.getBigDecimal("daily_limit"),
                        rs.getBigDecimal("max_per_txn"),
                        rs.getBigDecimal("monthly_limit"),
                        rs.getBigDecimal("credit_limit"),
                        rs.getInt("allow_emergency_override") == 1,
                        rs.getInt("override_locked") == 1
                );
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("fullName", rs.getString("full_name"));
                row.put("studentId", rs.getString("student_id"));
                row.put("department", rs.getString("department"));
                row.put("level", rs.getString("level"));
                row.put("dailyLimit", limit.getDailyLimit());
                row.put("maxPerTransaction", limit.getMaxPerTransaction());
                row.put("monthlyLimit", limit.getMonthlyLimit());
                row.put("creditLimit", limit.getCreditLimit());
                row.put("allowEmergencyOverride", limit.isAllowEmergencyOverride());
                row.put("overrideLocked", limit.isOverrideLocked());
                rows.add(row);
            }
        }
        return rows;
    }

    private StudentLimit buildLimit(BigDecimal daily, BigDecimal maxPerTxn, BigDecimal monthly,
                                    BigDecimal credit, boolean allowEmergencyOverride, boolean overrideLocked) {
        BigDecimal dailyLimit = resolve(daily, DBConfig.getPaymentDailyLimit());
        BigDecimal maxPerTransaction = resolve(maxPerTxn, DBConfig.getPaymentMaxPerTransaction());
        BigDecimal monthlyLimit = resolve(monthly, DBConfig.getPaymentMonthlyLimit());
        BigDecimal creditLimit = resolveCredit(credit, DBConfig.getPaymentCreditLimit());
        return new StudentLimit(dailyLimit, maxPerTransaction, monthlyLimit, creditLimit,
                allowEmergencyOverride, overrideLocked);
    }

    private BigDecimal resolveCredit(BigDecimal value, double fallback) {
        if (value == null) {
            return BigDecimal.valueOf(fallback);
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.valueOf(fallback);
        }
        return value;
    }

    public boolean setOverrideLocked(int studentId, boolean locked) throws SQLException {
        String sql = "UPDATE students SET override_locked = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, locked);
            stmt.setInt(2, studentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public int updateMaxPerTransactionForAll(BigDecimal maxPerTransaction) throws SQLException {
        if (maxPerTransaction == null) {
            return 0;
        }
        String sql = "UPDATE students SET max_per_txn = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, maxPerTransaction);
            return stmt.executeUpdate();
        }
    }

    private BigDecimal resolve(BigDecimal value, double fallback) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.valueOf(fallback);
        }
        return value;
    }
}
