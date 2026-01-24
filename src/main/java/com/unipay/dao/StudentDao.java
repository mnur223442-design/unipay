package com.unipay.dao;

import com.unipay.db.DBConnection;
import com.unipay.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentDao {
    public int createStudent(Student student) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return createStudent(conn, student);
        }
    }

    public int createStudent(Connection conn, Student student) throws SQLException {
        String sql = "INSERT INTO students (user_id, student_id, department, level, father_name, guardian_phone, "
                + "credit_limit, allow_emergency_override, override_locked) "
                + "VALUES (?, ?, ?, ?, ?, ?, 0, 0, 1)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, student.getUserId());
            stmt.setString(2, student.getStudentId());
            stmt.setString(3, student.getDepartment());
            stmt.setString(4, student.getLevel());
            stmt.setString(5, student.getFatherName());
            stmt.setString(6, student.getGuardianPhone());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Failed to get generated student id");
            }
        }
    }

    public boolean updateCreditSettings(Connection conn, int studentId, java.math.BigDecimal creditLimit,
                                        boolean allowEmergencyOverride, boolean overrideLocked) throws SQLException {
        String sql = "UPDATE students SET credit_limit = ?, allow_emergency_override = ?, override_locked = ? "
                + "WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (creditLimit == null) {
                stmt.setNull(1, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(1, creditLimit);
            }
            stmt.setBoolean(2, allowEmergencyOverride);
            stmt.setBoolean(3, overrideLocked);
            stmt.setInt(4, studentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public Integer findStudentIdByUserId(int userId) throws SQLException {
        String sql = "SELECT id FROM students WHERE user_id = ?";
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

    public Map<String, Object> findProfileByStudentCode(String studentCode) throws SQLException {
        String sql = "SELECT s.id, s.student_id, s.department, s.level, s.father_name, s.guardian_phone, "
                + "u.full_name, u.email, u.id AS user_id, u.is_active, u.email_verified "
                + "FROM students s JOIN users u ON s.user_id = u.id WHERE s.student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentCode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("studentId", rs.getString("student_id"));
                row.put("department", rs.getString("department"));
                row.put("level", rs.getString("level"));
                row.put("fatherName", rs.getString("father_name"));
                row.put("guardianPhone", rs.getString("guardian_phone"));
                row.put("fullName", rs.getString("full_name"));
                row.put("email", rs.getString("email"));
                row.put("userId", rs.getInt("user_id"));
                row.put("isActive", rs.getBoolean("is_active"));
                row.put("emailVerified", rs.getBoolean("email_verified"));
                return row;
            }
        }
    }

    public Map<String, Object> findProfileById(int studentRecordId) throws SQLException {
        String sql = "SELECT s.id, s.student_id, s.department, s.level, s.father_name, s.guardian_phone, "
                + "u.full_name, u.email, u.id AS user_id, u.is_active, u.email_verified "
                + "FROM students s JOIN users u ON s.user_id = u.id WHERE s.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentRecordId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("studentId", rs.getString("student_id"));
                row.put("department", rs.getString("department"));
                row.put("level", rs.getString("level"));
                row.put("fatherName", rs.getString("father_name"));
                row.put("guardianPhone", rs.getString("guardian_phone"));
                row.put("fullName", rs.getString("full_name"));
                row.put("email", rs.getString("email"));
                row.put("userId", rs.getInt("user_id"));
                row.put("isActive", rs.getBoolean("is_active"));
                row.put("emailVerified", rs.getBoolean("email_verified"));
                return row;
            }
        }
    }

    public List<Map<String, Object>> listStudents() throws SQLException {
        String sql = "SELECT s.id, u.full_name, s.student_id, s.department, s.level "
                + "FROM students s JOIN users u ON s.user_id = u.id ORDER BY s.id DESC";
        List<Map<String, Object>> students = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("fullName", rs.getString("full_name"));
                row.put("studentId", rs.getString("student_id"));
                row.put("department", rs.getString("department"));
                row.put("level", rs.getString("level"));
                students.add(row);
            }
        }
        return students;
    }
}
