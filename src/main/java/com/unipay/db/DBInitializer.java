package com.unipay.db;

import com.unipay.util.HashUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// DBInitializer owns schema setup so database concerns stay isolated from controllers/services.
public class DBInitializer {
    private DBInitializer() {
    }

    public static void initialize() throws SQLException {
        DbInfo info = parseDbInfo(DBConfig.getDbUrl());
        ensureDatabaseExists(info);
        try (Connection conn = DBConnection.getConnection()) {
            createTables(conn);
            ensureColumns(conn, info.name);
            createIndexes(conn, info.name);
            seedDemoData(conn);
        }
    }

    private static void ensureDatabaseExists(DbInfo info) throws SQLException {
        if (info == null || info.name == null || info.name.trim().isEmpty()) {
            return;
        }
        try (Connection conn = DriverManager.getConnection(info.rootUrl, DBConfig.getDbUser(), DBConfig.getDbPassword());
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + info.name);
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "full_name VARCHAR(100) NOT NULL,"
                    + "email VARCHAR(120) NOT NULL UNIQUE,"
                    + "password_hash VARCHAR(120) NOT NULL,"
                    + "role ENUM('ADMIN','STUDENT','MERCHANT') NOT NULL,"
                    + "is_active TINYINT(1) NOT NULL DEFAULT 1,"
                    + "email_verified TINYINT(1) NOT NULL DEFAULT 0,"
                    + "phone VARCHAR(20),"
                    + "address VARCHAR(200),"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT NOT NULL,"
                    + "student_id VARCHAR(30) NOT NULL UNIQUE,"
                    + "department VARCHAR(80) NOT NULL,"
                    + "level VARCHAR(20) NOT NULL,"
                    + "father_name VARCHAR(100),"
                    + "guardian_phone VARCHAR(20),"
                    + "daily_limit DECIMAL(12,2),"
                    + "max_per_txn DECIMAL(12,2),"
                    + "monthly_limit DECIMAL(12,2),"
                    + "credit_limit DECIMAL(12,2),"
                    + "allow_emergency_override TINYINT(1) NOT NULL DEFAULT 0,"
                    + "override_locked TINYINT(1) NOT NULL DEFAULT 0,"
                    + "UNIQUE KEY unique_student_user (user_id),"
                    + "FOREIGN KEY (user_id) REFERENCES users(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS merchants ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT NOT NULL,"
                    + "merchant_name VARCHAR(100) NOT NULL,"
                    + "merchant_type VARCHAR(50) NOT NULL,"
                    + "UNIQUE KEY unique_merchant_user (user_id),"
                    + "FOREIGN KEY (user_id) REFERENCES users(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS merchant_items ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "merchant_id INT NOT NULL,"
                    + "item_code VARCHAR(40) NOT NULL,"
                    + "item_name VARCHAR(120) NOT NULL,"
                    + "price DECIMAL(12,2) NOT NULL,"
                    + "stock_qty INT NOT NULL DEFAULT 0,"
                    + "is_active TINYINT(1) NOT NULL DEFAULT 1,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                    + "UNIQUE KEY unique_item_code (merchant_id, item_code),"
                    + "FOREIGN KEY (merchant_id) REFERENCES merchants(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS payments ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "student_id INT NOT NULL,"
                    + "merchant_id INT NOT NULL,"
                    + "amount DECIMAL(10,2) NOT NULL,"
                    + "status ENUM('PENDING','PAID','FAILED') NOT NULL DEFAULT 'PENDING',"
                    + "reference_code VARCHAR(40) NOT NULL UNIQUE,"
                    + "purpose VARCHAR(120),"
                    + "payment_method VARCHAR(20),"
                    + "limit_override TINYINT(1) NOT NULL DEFAULT 0,"
                    + "override_reason VARCHAR(120),"
                    + "paid_at TIMESTAMP NULL,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (student_id) REFERENCES students(id),"
                    + "FOREIGN KEY (merchant_id) REFERENCES merchants(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS receipts ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "merchant_id INT NOT NULL,"
                    + "student_id INT NULL,"
                    + "receipt_code VARCHAR(40) NOT NULL UNIQUE,"
                    + "total_amount DECIMAL(12,2) NOT NULL,"
                    + "status ENUM('PENDING','PAID','CANCELLED') NOT NULL DEFAULT 'PENDING',"
                    + "payment_method ENUM('WALLET','PAY_LATER','CASH') NULL,"
                    + "payment_reference VARCHAR(40),"
                    + "payment_id INT NULL,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "paid_at TIMESTAMP NULL,"
                    + "FOREIGN KEY (merchant_id) REFERENCES merchants(id),"
                    + "FOREIGN KEY (student_id) REFERENCES students(id),"
                    + "FOREIGN KEY (payment_id) REFERENCES payments(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS receipt_items ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "receipt_id INT NOT NULL,"
                    + "item_id INT NULL,"
                    + "item_code VARCHAR(40),"
                    + "item_name VARCHAR(120) NOT NULL,"
                    + "quantity INT NOT NULL,"
                    + "unit_price DECIMAL(12,2) NOT NULL,"
                    + "line_total DECIMAL(12,2) NOT NULL,"
                    + "FOREIGN KEY (receipt_id) REFERENCES receipts(id),"
                    + "FOREIGN KEY (item_id) REFERENCES merchant_items(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS wallets ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT NOT NULL UNIQUE,"
                    + "balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,"
                    + "currency VARCHAR(10) NOT NULL DEFAULT 'BDT',"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (user_id) REFERENCES users(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS wallet_transactions ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "wallet_id INT NOT NULL,"
                    + "amount DECIMAL(12,2) NOT NULL,"
                    + "provider VARCHAR(40) NOT NULL,"
                    + "reference_code VARCHAR(40) NOT NULL UNIQUE,"
                    + "status ENUM('PENDING','SUCCESS','FAILED') NOT NULL DEFAULT 'SUCCESS',"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (wallet_id) REFERENCES wallets(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS email_verifications ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT NOT NULL,"
                    + "token VARCHAR(80) NOT NULL UNIQUE,"
                    + "expires_at TIMESTAMP NOT NULL,"
                    + "used_at TIMESTAMP NULL,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (user_id) REFERENCES users(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS registration_requests ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT NOT NULL UNIQUE,"
                    + "role ENUM('STUDENT','MERCHANT') NOT NULL,"
                    + "status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',"
                    + "admin_note VARCHAR(255),"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "resolved_at TIMESTAMP NULL,"
                    + "resolved_by INT NULL,"
                    + "FOREIGN KEY (user_id) REFERENCES users(id),"
                    + "FOREIGN KEY (resolved_by) REFERENCES users(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS audit_logs ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT NOT NULL,"
                    + "action_type VARCHAR(40) NOT NULL,"
                    + "action_details VARCHAR(255),"
                    + "ip_address VARCHAR(45),"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (user_id) REFERENCES users(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS limit_requests ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "student_id INT NOT NULL,"
                    + "request_type ENUM('OVERPAY','INCREASE') NOT NULL,"
                    + "limit_type ENUM('DAILY','MONTHLY','PER_TXN','CREDIT') NULL,"
                    + "requested_value DECIMAL(12,2) NULL,"
                    + "payment_amount DECIMAL(12,2) NULL,"
                    + "payment_method VARCHAR(20),"
                    + "merchant_id INT NULL,"
                    + "purpose VARCHAR(120),"
                    + "reason VARCHAR(255) NOT NULL,"
                    + "status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',"
                    + "admin_note VARCHAR(255),"
                    + "resolved_by INT NULL,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "resolved_at TIMESTAMP NULL,"
                    + "FOREIGN KEY (student_id) REFERENCES students(id),"
                    + "FOREIGN KEY (merchant_id) REFERENCES merchants(id),"
                    + "FOREIGN KEY (resolved_by) REFERENCES users(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS tuition_payments ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "student_id INT NOT NULL,"
                    + "amount DECIMAL(12,2) NOT NULL,"
                    + "status ENUM('PAID','FAILED') NOT NULL DEFAULT 'PAID',"
                    + "reference_code VARCHAR(40) NOT NULL UNIQUE,"
                    + "payment_method VARCHAR(20) NOT NULL DEFAULT 'WALLET',"
                    + "paid_at TIMESTAMP NULL,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (student_id) REFERENCES students(id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
    }

    private static void ensureColumns(Connection conn, String dbName) throws SQLException {
        if (dbName == null || dbName.trim().isEmpty()) {
            return;
        }
        addColumnIfMissing(conn, dbName, "users", "email_verified", "TINYINT(1) NOT NULL DEFAULT 0");
        addColumnIfMissing(conn, dbName, "students", "daily_limit", "DECIMAL(12,2)");
        addColumnIfMissing(conn, dbName, "students", "max_per_txn", "DECIMAL(12,2)");
        addColumnIfMissing(conn, dbName, "students", "monthly_limit", "DECIMAL(12,2)");
        addColumnIfMissing(conn, dbName, "students", "credit_limit", "DECIMAL(12,2)");
        addColumnIfMissing(conn, dbName, "students", "allow_emergency_override", "TINYINT(1) NOT NULL DEFAULT 0");
        addColumnIfMissing(conn, dbName, "students", "father_name", "VARCHAR(100)");
        addColumnIfMissing(conn, dbName, "students", "guardian_phone", "VARCHAR(20)");
        addColumnIfMissing(conn, dbName, "students", "override_locked", "TINYINT(1) NOT NULL DEFAULT 0");
        addColumnIfMissing(conn, dbName, "payments", "limit_override", "TINYINT(1) NOT NULL DEFAULT 0");
        addColumnIfMissing(conn, dbName, "payments", "override_reason", "VARCHAR(120)");
    }

    private static void createIndexes(Connection conn, String dbName) throws SQLException {
        if (dbName == null || dbName.trim().isEmpty()) {
            return;
        }
        createIndexIfMissing(conn, dbName, "payments", "idx_payments_created_at", "created_at");
        createIndexIfMissing(conn, dbName, "wallet_transactions", "idx_wallet_transactions_created_at", "created_at");
        createIndexIfMissing(conn, dbName, "audit_logs", "idx_audit_logs_created_at", "created_at");
        createIndexIfMissing(conn, dbName, "limit_requests", "idx_limit_requests_created_at", "created_at");
        createIndexIfMissing(conn, dbName, "registration_requests", "idx_registration_requests_created_at", "created_at");
        createIndexIfMissing(conn, dbName, "tuition_payments", "idx_tuition_payments_created_at", "created_at");
        createIndexIfMissing(conn, dbName, "receipts", "idx_receipts_created_at", "created_at");
        createIndexIfMissing(conn, dbName, "receipt_items", "idx_receipt_items_receipt_id", "receipt_id");
        createIndexIfMissing(conn, dbName, "merchant_items", "idx_merchant_items_name", "item_name");
    }

    private static void seedDemoData(Connection conn) throws SQLException {
        if (tableHasRows(conn, "users")) {
            return;
        }
        conn.setAutoCommit(false);
        try {
            int adminUserId = insertUser(conn, "System Admin", "admin@unipay.local", "admin123", "ADMIN", true);
            int studentUserId = insertUser(conn, "Jane Student", "student@unipay.local", "student123", "STUDENT", true);
            int merchantUserId = insertUser(conn, "Campus Cafe", "merchant@unipay.local", "merchant123", "MERCHANT", true);

            int studentId = insertStudent(conn, studentUserId, "STU1001", "Computer Science", "200",
                    "Ahsan Student", "0802222333", new BigDecimal("3000.00"),
                    new BigDecimal("3000.00"), new BigDecimal("20000.00"),
                    new BigDecimal("1000.00"), true, false);
            int merchantId = insertMerchant(conn, merchantUserId, "Campus Cafe", "Cafeteria");

            insertMerchantItem(conn, merchantId, "CAF-ESP-01", "Espresso", new BigDecimal("180.00"), 40);
            insertMerchantItem(conn, merchantId, "CAF-SAND-02", "Chicken sandwich", new BigDecimal("250.00"), 25);
            insertMerchantItem(conn, merchantId, "CAF-TEA-03", "Milk tea", new BigDecimal("120.00"), 60);

            int walletId = insertWallet(conn, studentUserId, new BigDecimal("5000.00"));
            insertWalletTransaction(conn, walletId, new BigDecimal("3000.00"), "BKASH", "TOPUP-0001");
            insertWalletTransaction(conn, walletId, new BigDecimal("2000.00"), "NAGAD", "TOPUP-0002");

            insertPayment(conn, studentId, merchantId, new BigDecimal("1500.00"), "PAID",
                    "UPY-SEED-0001", "Cafeteria lunch", "CARD", false, null, true);
            insertPayment(conn, studentId, merchantId, new BigDecimal("2200.00"), "PENDING",
                    "UPY-SEED-0002", "Lab fee", "PAY_LATER", true, "Emergency lab fee", false);

            insertLimitRequest(conn, studentId, "OVERPAY", "DAILY", null, new BigDecimal("5200.00"),
                    "WALLET", merchantId, null, "Need to exceed daily limit for lab equipment");

            insertTuitionPayment(conn, studentId, new BigDecimal("15000.00"), "TUITION-SEED-0001", "WALLET");

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static boolean tableHasRows(Connection conn, String table) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM " + table;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        }
        return false;
    }

    private static int insertUser(Connection conn, String name, String email, String password,
                                  String role, boolean verified) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, role, is_active, phone, address, email_verified) "
                + "VALUES (?, ?, ?, ?, 1, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, HashUtil.hashPassword(password));
            stmt.setString(4, role);
            stmt.setString(5, "0800000000");
            stmt.setString(6, "Campus");
            stmt.setBoolean(7, verified);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert user");
    }

    private static int insertStudent(Connection conn, int userId, String studentId, String department, String level,
                                     String fatherName, String guardianPhone, BigDecimal dailyLimit,
                                     BigDecimal maxPerTxn, BigDecimal monthlyLimit, BigDecimal creditLimit,
                                     boolean allowOverride, boolean overrideLocked) throws SQLException {
        String sql = "INSERT INTO students (user_id, student_id, department, level, father_name, guardian_phone, "
                + "daily_limit, max_per_txn, monthly_limit, credit_limit, allow_emergency_override, override_locked) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setString(2, studentId);
            stmt.setString(3, department);
            stmt.setString(4, level);
            stmt.setString(5, fatherName);
            stmt.setString(6, guardianPhone);
            stmt.setBigDecimal(7, dailyLimit);
            stmt.setBigDecimal(8, maxPerTxn);
            stmt.setBigDecimal(9, monthlyLimit);
            stmt.setBigDecimal(10, creditLimit);
            stmt.setBoolean(11, allowOverride);
            stmt.setBoolean(12, overrideLocked);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert student");
    }

    private static int insertMerchant(Connection conn, int userId, String name, String type) throws SQLException {
        String sql = "INSERT INTO merchants (user_id, merchant_name, merchant_type) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setString(2, name);
            stmt.setString(3, type);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert merchant");
    }

    private static void insertMerchantItem(Connection conn, int merchantId, String itemCode, String itemName,
                                           BigDecimal price, int stockQty) throws SQLException {
        String sql = "INSERT INTO merchant_items (merchant_id, item_code, item_name, price, stock_qty, is_active) "
                + "VALUES (?, ?, ?, ?, ?, 1)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, merchantId);
            stmt.setString(2, itemCode);
            stmt.setString(3, itemName);
            stmt.setBigDecimal(4, price);
            stmt.setInt(5, stockQty);
            stmt.executeUpdate();
        }
    }

    private static int insertWallet(Connection conn, int userId, BigDecimal balance) throws SQLException {
        String sql = "INSERT INTO wallets (user_id, balance, currency) VALUES (?, ?, 'BDT')";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setBigDecimal(2, balance);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert wallet");
    }

    private static void insertWalletTransaction(Connection conn, int walletId, BigDecimal amount,
                                                String provider, String reference) throws SQLException {
        String sql = "INSERT INTO wallet_transactions (wallet_id, amount, provider, reference_code, status) "
                + "VALUES (?, ?, ?, ?, 'SUCCESS')";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, walletId);
            stmt.setBigDecimal(2, amount);
            stmt.setString(3, provider);
            stmt.setString(4, reference);
            stmt.executeUpdate();
        }
    }

    private static void insertLimitRequest(Connection conn, int studentId, String requestType, String limitType,
                                           BigDecimal requestedValue, BigDecimal paymentAmount, String paymentMethod,
                                           Integer merchantId, String purpose, String reason) throws SQLException {
        String sql = "INSERT INTO limit_requests (student_id, request_type, limit_type, requested_value, "
                + "payment_amount, payment_method, merchant_id, purpose, reason) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setString(2, requestType);
            stmt.setString(3, limitType);
            if (requestedValue == null) {
                stmt.setNull(4, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(4, requestedValue);
            }
            if (paymentAmount == null) {
                stmt.setNull(5, java.sql.Types.DECIMAL);
            } else {
                stmt.setBigDecimal(5, paymentAmount);
            }
            stmt.setString(6, paymentMethod);
            if (merchantId == null) {
                stmt.setNull(7, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(7, merchantId);
            }
            stmt.setString(8, purpose);
            stmt.setString(9, reason);
            stmt.executeUpdate();
        }
    }

    private static void insertTuitionPayment(Connection conn, int studentId, BigDecimal amount,
                                             String reference, String method) throws SQLException {
        String sql = "INSERT INTO tuition_payments (student_id, amount, reference_code, payment_method, paid_at) "
                + "VALUES (?, ?, ?, ?, NOW())";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setBigDecimal(2, amount);
            stmt.setString(3, reference);
            stmt.setString(4, method);
            stmt.executeUpdate();
        }
    }

    private static void insertPayment(Connection conn, int studentId, int merchantId, BigDecimal amount,
                                      String status, String reference, String purpose, String method,
                                      boolean limitOverride, String overrideReason, boolean paid) throws SQLException {
        String sql = "INSERT INTO payments (student_id, merchant_id, amount, status, reference_code, purpose, "
                + "payment_method, limit_override, override_reason, paid_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, merchantId);
            stmt.setBigDecimal(3, amount);
            stmt.setString(4, status);
            stmt.setString(5, reference);
            stmt.setString(6, purpose);
            stmt.setString(7, method);
            stmt.setBoolean(8, limitOverride);
            stmt.setString(9, overrideReason);
            if (paid) {
                stmt.setTimestamp(10, new java.sql.Timestamp(System.currentTimeMillis()));
            } else {
                stmt.setNull(10, java.sql.Types.TIMESTAMP);
            }
            stmt.executeUpdate();
        }
    }

    private static void addColumnIfMissing(Connection conn, String dbName, String table,
                                           String column, String definition) throws SQLException {
        if (columnExists(conn, dbName, table, column)) {
            return;
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private static boolean columnExists(Connection conn, String dbName, String table, String column) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM information_schema.columns "
                + "WHERE table_schema = ? AND table_name = ? AND column_name = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dbName);
            stmt.setString(2, table);
            stmt.setString(3, column);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        }
        return false;
    }

    private static void createIndexIfMissing(Connection conn, String dbName, String table,
                                             String indexName, String column) throws SQLException {
        if (indexExists(conn, dbName, table, indexName)) {
            return;
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE INDEX " + indexName + " ON " + table + " (" + column + ")");
        }
    }

    private static boolean indexExists(Connection conn, String dbName, String table, String index) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM information_schema.statistics "
                + "WHERE table_schema = ? AND table_name = ? AND index_name = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dbName);
            stmt.setString(2, table);
            stmt.setString(3, index);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        }
        return false;
    }

    private static DbInfo parseDbInfo(String url) {
        if (url == null || url.trim().isEmpty()) {
            return new DbInfo("unipay", "jdbc:mysql://localhost:3306/");
        }
        String params = "";
        String base = url;
        int queryIndex = url.indexOf("?");
        if (queryIndex >= 0) {
            base = url.substring(0, queryIndex);
            params = url.substring(queryIndex);
        }
        int slashIndex = base.lastIndexOf("/");
        if (slashIndex < 0 || slashIndex == base.length() - 1) {
            return new DbInfo("unipay", base + "/" + params);
        }
        String name = base.substring(slashIndex + 1);
        String root = base.substring(0, slashIndex + 1) + params;
        return new DbInfo(name, root);
    }

    private static class DbInfo {
        private final String name;
        private final String rootUrl;

        private DbInfo(String name, String rootUrl) {
            this.name = name;
            this.rootUrl = rootUrl;
        }
    }
}
