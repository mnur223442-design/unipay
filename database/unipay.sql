DROP DATABASE IF EXISTS unipay;
CREATE DATABASE unipay;
USE unipay;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(120) NOT NULL,
  role ENUM('ADMIN','STUDENT','MERCHANT') NOT NULL,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  email_verified TINYINT(1) NOT NULL DEFAULT 0,
  phone VARCHAR(20),
  address VARCHAR(200),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE students (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  student_id VARCHAR(30) NOT NULL UNIQUE,
  department VARCHAR(80) NOT NULL,
  level VARCHAR(20) NOT NULL,
  father_name VARCHAR(100),
  guardian_phone VARCHAR(20),
  daily_limit DECIMAL(12,2),
  max_per_txn DECIMAL(12,2),
  monthly_limit DECIMAL(12,2),
  credit_limit DECIMAL(12,2),
  allow_emergency_override TINYINT(1) NOT NULL DEFAULT 0,
  override_locked TINYINT(1) NOT NULL DEFAULT 0,
  UNIQUE KEY unique_student_user (user_id),
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE merchants (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  merchant_name VARCHAR(100) NOT NULL,
  merchant_type VARCHAR(50) NOT NULL,
  UNIQUE KEY unique_merchant_user (user_id),
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE merchant_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  merchant_id INT NOT NULL,
  item_code VARCHAR(40) NOT NULL,
  item_name VARCHAR(120) NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  stock_qty INT NOT NULL DEFAULT 0,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY unique_item_code (merchant_id, item_code),
  FOREIGN KEY (merchant_id) REFERENCES merchants(id)
);

CREATE TABLE payments (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  merchant_id INT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status ENUM('PENDING','PAID','FAILED') NOT NULL DEFAULT 'PENDING',
  reference_code VARCHAR(40) NOT NULL UNIQUE,
  purpose VARCHAR(120),
  payment_method VARCHAR(20),
  limit_override TINYINT(1) NOT NULL DEFAULT 0,
  override_reason VARCHAR(120),
  paid_at TIMESTAMP NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id),
  FOREIGN KEY (merchant_id) REFERENCES merchants(id)
);

CREATE TABLE receipts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  merchant_id INT NOT NULL,
  student_id INT NULL,
  receipt_code VARCHAR(40) NOT NULL UNIQUE,
  total_amount DECIMAL(12,2) NOT NULL,
  status ENUM('PENDING','PAID','CANCELLED') NOT NULL DEFAULT 'PENDING',
  payment_method ENUM('WALLET','PAY_LATER','CASH') NULL,
  payment_reference VARCHAR(40),
  payment_id INT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  paid_at TIMESTAMP NULL,
  FOREIGN KEY (merchant_id) REFERENCES merchants(id),
  FOREIGN KEY (student_id) REFERENCES students(id),
  FOREIGN KEY (payment_id) REFERENCES payments(id)
);

CREATE TABLE receipt_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  receipt_id INT NOT NULL,
  item_id INT NULL,
  item_code VARCHAR(40),
  item_name VARCHAR(120) NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(12,2) NOT NULL,
  line_total DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (receipt_id) REFERENCES receipts(id),
  FOREIGN KEY (item_id) REFERENCES merchant_items(id)
);

CREATE TABLE wallets (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL UNIQUE,
  balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  currency VARCHAR(10) NOT NULL DEFAULT 'BDT',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE wallet_transactions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  wallet_id INT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  provider VARCHAR(40) NOT NULL,
  reference_code VARCHAR(40) NOT NULL UNIQUE,
  status ENUM('PENDING','SUCCESS','FAILED') NOT NULL DEFAULT 'SUCCESS',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (wallet_id) REFERENCES wallets(id)
);

CREATE TABLE email_verifications (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL UNIQUE,
  verification_code VARCHAR(6) NOT NULL,
  expires_at TIMESTAMP NOT NULL,
  verified_at TIMESTAMP NULL,
  attempts INT DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE registration_requests (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL UNIQUE,
  role ENUM('STUDENT','MERCHANT') NOT NULL,
  status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  admin_note VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  resolved_at TIMESTAMP NULL,
  resolved_by INT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (resolved_by) REFERENCES users(id)
);

CREATE TABLE audit_logs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  action_type VARCHAR(40) NOT NULL,
  action_details VARCHAR(255),
  ip_address VARCHAR(45),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE limit_requests (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  request_type ENUM('OVERPAY','INCREASE') NOT NULL,
  limit_type ENUM('DAILY','MONTHLY','PER_TXN','CREDIT') NULL,
  requested_value DECIMAL(12,2) NULL,
  payment_amount DECIMAL(12,2) NULL,
  payment_method VARCHAR(20),
  merchant_id INT NULL,
  purpose VARCHAR(120),
  reason VARCHAR(255) NOT NULL,
  status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  admin_note VARCHAR(255),
  resolved_by INT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  resolved_at TIMESTAMP NULL,
  FOREIGN KEY (student_id) REFERENCES students(id),
  FOREIGN KEY (merchant_id) REFERENCES merchants(id),
  FOREIGN KEY (resolved_by) REFERENCES users(id)
);

CREATE TABLE tuition_payments (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  status ENUM('PAID','FAILED') NOT NULL DEFAULT 'PAID',
  reference_code VARCHAR(40) NOT NULL UNIQUE,
  payment_method VARCHAR(20) NOT NULL DEFAULT 'WALLET',
  paid_at TIMESTAMP NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE INDEX idx_payments_created_at ON payments(created_at);
CREATE INDEX idx_wallet_transactions_created_at ON wallet_transactions(created_at);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);
CREATE INDEX idx_registration_requests_created_at ON registration_requests(created_at);
CREATE INDEX idx_receipts_created_at ON receipts(created_at);
CREATE INDEX idx_receipt_items_receipt_id ON receipt_items(receipt_id);
CREATE INDEX idx_merchant_items_name ON merchant_items(item_name);
CREATE INDEX idx_limit_requests_created_at ON limit_requests(created_at);
CREATE INDEX idx_tuition_payments_created_at ON tuition_payments(created_at);

INSERT INTO users (id, full_name, email, password_hash, role, is_active, phone, address, email_verified) VALUES
  (1, 'System Admin', 'admin@unipay.local', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', 1, '0800000000', 'Admin Building', 1),
  (2, 'Jane Student', 'student@unipay.local', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT', 1, '0801111222', 'Hall 3, Room 12', 1),
  (3, 'Campus Cafe', 'merchant@unipay.local', '0e3183c45e8ef9bc95fc8a2dc83f040149d2c7193312aa0740da9c0d50b1f439', 'MERCHANT', 1, '0803333444', 'Student Center', 1),
  (4, 'Rafiq Student', 'rafiq@student.unipay.local', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT', 1, '0805555666', 'Hall 1, Room 7', 1),
  (5, 'Bookstore Desk', 'bookstore@unipay.local', '0e3183c45e8ef9bc95fc8a2dc83f040149d2c7193312aa0740da9c0d50b1f439', 'MERCHANT', 1, '0807777888', 'Library Building', 1);

INSERT INTO students (id, user_id, student_id, department, level, father_name, guardian_phone, daily_limit, max_per_txn, monthly_limit, credit_limit, allow_emergency_override, override_locked) VALUES
  (1, 2, 'STU1001', 'Computer Science', '200', 'Ahsan Student', '0802222333', 3000.00, 3000.00, 20000.00, 1000.00, 1, 0),
  (2, 4, 'STU1002', 'Business Administration', '300', 'Rashid Student', '0805555777', 3000.00, 3000.00, 20000.00, 1000.00, 0, 0);

INSERT INTO merchants (id, user_id, merchant_name, merchant_type) VALUES
  (1, 3, 'Campus Cafe', 'Cafeteria'),
  (2, 5, 'UniPay Bookstore', 'Bookstore');

INSERT INTO merchant_items (id, merchant_id, item_code, item_name, price, stock_qty, is_active) VALUES
  (1, 1, 'CAF-ESP-01', 'Espresso', 180.00, 40, 1),
  (2, 1, 'CAF-SAND-02', 'Chicken sandwich', 250.00, 25, 1),
  (3, 1, 'CAF-TEA-03', 'Milk tea', 120.00, 60, 1),
  (4, 2, 'BKS-TEXT-01', 'Intro programming textbook', 950.00, 30, 1),
  (5, 2, 'BKS-NB-02', 'Campus notebook', 120.00, 100, 1),
  (6, 2, 'BKS-PEN-03', 'Gel pen', 30.00, 200, 1);

INSERT INTO payments (id, student_id, merchant_id, amount, status, reference_code, purpose, payment_method, limit_override, override_reason, paid_at) VALUES
  (1, 1, 1, 1500.00, 'PAID', 'UPY-SEED-0001', 'Cafeteria lunch', 'CARD', 0, NULL, NOW()),
  (2, 1, 2, 2200.00, 'PAID', 'UPY-SEED-0002', 'Textbook purchase', 'WALLET', 0, NULL, NOW()),
  (3, 2, 1, 800.00, 'PENDING', 'UPY-SEED-0003', 'Coffee and snacks', 'WALLET', 0, NULL, NULL),
  (4, 2, 2, 3500.00, 'PENDING', 'UPY-SEED-0004', 'Emergency lab fee', 'PAY_LATER', 1, 'Lab fee deadline', NULL);

INSERT INTO wallets (id, user_id, balance, currency) VALUES
  (1, 2, 5000.00, 'BDT'),
  (2, 4, 3200.00, 'BDT');

INSERT INTO wallet_transactions (id, wallet_id, amount, provider, reference_code, status) VALUES
  (1, 1, 3000.00, 'BKASH', 'TOPUP-0001', 'SUCCESS'),
  (2, 1, 2000.00, 'NAGAD', 'TOPUP-0002', 'SUCCESS'),
  (3, 2, 1500.00, 'ROCKET', 'TOPUP-0003', 'SUCCESS'),
  (4, 2, 1700.00, 'UPAY', 'TOPUP-0004', 'SUCCESS');

INSERT INTO limit_requests (id, student_id, request_type, limit_type, requested_value, payment_amount, payment_method, merchant_id, purpose, reason, status) VALUES
  (1, 1, 'OVERPAY', 'DAILY', NULL, 5200.00, 'WALLET', 1, NULL, 'Need to exceed daily limit for lab equipment', 'PENDING'),
  (2, 2, 'INCREASE', 'DAILY', 12000.00, NULL, NULL, NULL, NULL, 'Request higher daily limit for internship travel', 'PENDING');

INSERT INTO tuition_payments (id, student_id, amount, status, reference_code, payment_method, paid_at) VALUES
  (1, 1, 15000.00, 'PAID', 'TUITION-SEED-0001', 'WALLET', NOW());
