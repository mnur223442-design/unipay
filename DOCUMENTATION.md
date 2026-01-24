# UniPay System Documentation

## Point by Point Summary

### Features
- Role-based dashboards for students, merchants, and admins.
- Student wallet and pay-later support with clear balances and history.
- Merchant payments via direct merchant selection or QR input.
- Merchant POS flow with item catalog, custom items, receipts, and QR codes.
- Tuition payments with student verification and password confirmation.
- Admin approvals for new registrations after email verification.
- Admin handling of limit requests and overpay approvals.
- Admin lookup for student and merchant activity, limits, and balances.
- PDF receipts and email delivery for paid receipts.
- Audit logs and reports for compliance visibility.

### Workflow
- Register -> verify email -> admin approval -> login.
- Student pays merchant -> limits checked -> payment or overpay request.
- Admin approves overpay -> student confirms overpay -> next overpay locked.
- Merchant creates receipt -> QR/code shared -> student pays -> receipt stored and emailed.
- Tuition payment -> student ID check -> confirm by password -> payment recorded.

### Security and Reliability
- Password hashing using bcrypt.
- Email verification tokens with expiry.
- Session-based auth with role checks on every protected endpoint.
- Payment limits with overrides and approval locks.
- Audit logs for sensitive actions.
- Input validation and strong database constraints.

## Feature Details and Rationale

### Student Experience
UniPay centralizes student payments in one place. Wallet and pay-later options exist to cover both prepaid and credit-based transactions. The system keeps limits visible and enforces them server-side to reduce abuse and to keep spending within policy.

Tuition payments are handled separately and do not apply daily or monthly merchant limits. This avoids blocking critical tuition payments and keeps the process clear and reliable for students.

### Merchant Experience
Merchants can accept payments from students in multiple ways:
- Direct payments where students pick a merchant and pay.
- A receipt-based POS flow where the merchant builds a receipt, shares a QR, and the student pays from their portal.

This supports both structured item sales and quick payments. Receipts are stored, can be downloaded as PDF, and are emailed to the student to ensure a complete audit trail.

### Admin Operations
Admins review new registrations after email verification. This prevents misuse of pay-later credit and ensures only approved accounts can access the system.

Admins also review limit requests, approve overpay usage, and can adjust limits. Student and merchant lookups allow admins to see activity, balances, and transaction summaries quickly.

## Workflow Details

### Registration and Access
1. User registers as a student or merchant.
2. Email verification is required to activate the request.
3. Admin reviews the registration request and approves or rejects.
4. Only approved users can log in.

This protects the system from unauthorized access and ensures each account is reviewed.

### Student Merchant Payments
1. Student selects a merchant or enters a merchant QR value.
2. The system checks per-transaction, daily, monthly, and pay-later limits.
3. If a daily or monthly limit is exceeded, the student can submit an overpay request.
4. Admin approves the request.
5. Student confirms the overpay once. After use, overpay is locked until re-approved.

This ensures policy compliance while still allowing exceptions with accountability.

### Receipt and QR Payments
1. Merchant builds a receipt from catalog or custom items.
2. A receipt code and QR data are generated.
3. Student pays using the receipt code or QR data.
4. The receipt is marked paid and sent to the student by email.
5. Merchant can also mark cash payments and attach payment references for non-QR payments.

This supports full POS-style workflows while keeping receipts verifiable.

### Tuition Payments
1. Student enters student ID and amount.
2. The system shows verified student details in a confirmation modal.
3. Student confirms with their password.
4. Payment is recorded without applying merchant payment limits.

This ensures tuition is verified and paid securely without limit interference.

## Security and Reliability Measures

### Authentication and Access Control
- Email verification with expiring tokens.
- Admin approval before login for new student and merchant accounts.
- Session tokens and role-based access checks on all protected routes.

### Payment Safety
- Server-side limit checks on each payment.
- Explicit overpay approval with a lock after use.
- Pay-later credit limit enforcement.

### Data Integrity
- Strong relational constraints across users, students, merchants, payments, wallets, and receipts.
- Audit logs for critical actions like approvals, payments, and admin decisions.

### Operational Reliability
- Backend structured into controllers, services, and DAOs for clean separation of concerns.
- Validation helpers ensure consistent input checking.
- Email notifications for verification, approvals, and receipts keep users informed.
