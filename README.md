# UniPay

Production-ready portfolio project: Java (Gradle) backend + MySQL/MariaDB + React (Vite) frontend. It implements secure 6‑digit email verification, institutional afterpay gating, receipts, tuition verification, wallets, and admin approvals.

The repo is structured as a clean, professional project with setup guides for Windows Terminal and Ubuntu Bash.

## Highlights
- 6‑digit email verification with expiry and retry tracking.
- Gmail SMTP (TLS) for transactional emails and verification codes.
- Institutional email gating (e.g., `@bscse.uiu.ac.bd`) for Pay‑Later eligibility.
- Wallet payments, merchant receipts, tuition verification, and audit logs.
- Lightweight HTTP server using `com.sun.net.httpserver` with clear OOP layers.

## Project Structure
```
src/main/java/com/unipay/
  app/         (HTTP server + router + auth)
  controller/  (REST controllers)
  service/     (business logic)
  dao/         (JDBC data access)
  model/       (domain models)
  db/          (DB config + initializer)
  util/        (helpers: email, validation, pdf, tokens)
src/main/resources/
  config.properties              (DB + SMTP + limits)
database/
  unipay.sql                     (optional manual import)
frontend/                        (React + Vite client)
```

## Requirements
- Java 21 (recommended) or 17+
- Gradle 8+
- Node.js 18+ (for frontend)
- MySQL/MariaDB (XAMPP or local server)

## Configuration
Edit src/main/resources/config.properties:

Database:
```
db.url=jdbc:mysql://localhost:3307/unipay?useSSL=false&allowPublicKeyRetrieval=true
db.user=root
db.password=
```

SMTP (Gmail app password):
```
smtp.host=smtp.gmail.com
smtp.port=587
smtp.user=your_email@gmail.com
smtp.password=your_app_password
smtp.from=UniPay <your_email@gmail.com>
smtp.tls=true
smtp.ssl=false
```

Payment limits:
```
payment.dailyLimit=50000
payment.maxPerTransaction=20000
payment.monthlyLimit=150000
payment.creditLimit=10000
```

## Setup — Ubuntu Bash
1) Install dependencies
```
sudo apt update
sudo apt install -y openjdk-21-jdk nodejs npm mysql-server
# Install Gradle
sudo apt install -y gradle
```

2) Start MySQL and create schema
```
sudo systemctl enable mysql
sudo systemctl start mysql
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS unipay;"
```

3) Configure config.properties as shown above.

4) Build and run backend
```
gradle build
gradle run
```
Backend listens on http://localhost:8080 and auto-initializes tables.

5) Run frontend
```
cd frontend
npm install
npm run dev
```
Frontend runs at http://localhost:5173.

## Setup — Windows Terminal (PowerShell)
1) Install dependencies
- Install Java 21: https://adoptium.net
- Install Gradle: https://gradle.org/install (add to PATH)
- Install Node.js 18+: https://nodejs.org/en
- Install XAMPP (MySQL) or MySQL Community Server

2) Start MySQL
- XAMPP Control Panel → Start MySQL (default localhost:3306)

3) Configure src/main/resources/config.properties (adjust db.url port if using 3306).

4) Build and run backend
```
gradle build
gradle run
```

5) Run frontend
```
cd frontend
npm install
npm run dev
```

## Quick Checks
- Health: open http://localhost:8080/api/health
- Login (PowerShell or Bash):
```
curl -X POST http://localhost:8080/api/auth/login -d "email=admin@unipay.local" -d "password=admin123"
```

## Features Overview
- AuthService: registration, 6‑digit verification, resend, institutional gating.
- PaymentService: enforces daily/monthly/per‑transaction limits; Pay‑Later allowed only for verified institutional emails with positive credit_limit.
- ReceiptService and TuitionService: merchant receipts, student tuition verification.
- AdminService: approve registrations and limit changes; audit logs.

## Database
- Auto-initialized at startup via DBInitializer.
- Optional manual import: use database/unipay.sql via phpMyAdmin.

## Troubleshooting
- Address in use on 8080: stop existing Java process, then gradle run.
- DB access denied: verify db.user/db.password in config.properties.
- Emails not sending: confirm Gmail app password and smtp.tls=true.
- Frontend blank: run npm install before npm run dev.

## License
This project is for portfolio and educational use. Add your preferred license if publishing publicly.
