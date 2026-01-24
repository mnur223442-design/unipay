package com.unipay.app;

import com.sun.net.httpserver.HttpServer;
import com.unipay.controller.*;
import com.unipay.db.DBConfig;
import com.unipay.db.DBInitializer;

import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        DBConfig.load("config.properties");
        DBInitializer.initialize();

        int port = DBConfig.getServerPort();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        Router router = new Router();
        router.add("GET", "/api/health", new HealthHandler());
        router.add("POST", "/api/auth/login", new LoginHandler());
        router.add("POST", "/api/auth/logout", new LogoutHandler());
        router.add("POST", "/api/auth/register-student", new RegisterStudentHandler());
        router.add("POST", "/api/auth/register-merchant", new RegisterMerchantHandler());
        router.add("GET", "/api/auth/verify", new VerifyEmailHandler());
        router.add("POST", "/api/auth/verify-code", new VerifyCodeHandler());
        router.add("POST", "/api/auth/resend-verification", new ResendVerificationHandler());
        router.add("GET", "/api/students/{id}/payments", new StudentPaymentsHandler());
        router.add("GET", "/api/students/{id}/receipts", new StudentReceiptsHandler());
        router.add("GET", "/api/students/{id}/limit-requests", new StudentLimitRequestsHandler());
        router.add("POST", "/api/students/{id}/limit-requests", new StudentLimitRequestCreateHandler());
        router.add("GET", "/api/merchants/{id}/payments", new MerchantPaymentsHandler());
        router.add("GET", "/api/merchants/{id}/items", new MerchantItemsHandler());
        router.add("POST", "/api/merchants/{id}/items", new MerchantItemCreateHandler());
        router.add("GET", "/api/merchants/{id}/receipts", new MerchantReceiptsHandler());
        router.add("POST", "/api/merchants/{id}/receipts", new MerchantReceiptCreateHandler());
        router.add("POST", "/api/payments", new PaymentCreateHandler());
        router.add("GET", "/api/payments/search", new PaymentSearchHandler());
        router.add("GET", "/api/receipts/{code}", new ReceiptDetailsHandler());
        router.add("POST", "/api/receipts/{code}/pay", new ReceiptPayHandler());
        router.add("POST", "/api/receipts/{code}/attach", new ReceiptAttachPaymentHandler());
        router.add("POST", "/api/receipts/{code}/cash", new ReceiptCashHandler());
        router.add("GET", "/api/receipts/{code}/pdf", new ReceiptPdfHandler());
        router.add("POST", "/api/tuition/verify", new TuitionVerifyHandler());
        router.add("POST", "/api/tuition/pay", new TuitionPaymentHandler());
        router.add("GET", "/api/merchants", new MerchantsListHandler());
        router.add("GET", "/api/merchant/qr", new MerchantQrHandler());
        router.add("GET", "/api/students", new StudentsListHandler());
        router.add("GET", "/api/wallet", new WalletInfoHandler());
        router.add("GET", "/api/wallet/transactions", new WalletTransactionsHandler());
        router.add("POST", "/api/wallet/add", new WalletAddHandler());
        router.add("GET", "/api/wallet/qr", new WalletQrHandler());
        router.add("GET", "/api/admin/users", new AdminUsersHandler());
        router.add("POST", "/api/admin/users/status", new AdminUserStatusHandler());
        router.add("GET", "/api/admin/registrations", new AdminRegistrationRequestsHandler());
        router.add("POST", "/api/admin/registrations/decision", new AdminRegistrationDecisionHandler());
        router.add("GET", "/api/admin/students/limits", new AdminStudentLimitsHandler());
        router.add("POST", "/api/admin/students/limits", new AdminStudentLimitUpdateHandler());
        router.add("GET", "/api/admin/students/{studentId}/summary", new AdminStudentSummaryHandler());
        router.add("GET", "/api/admin/merchants/{merchantId}/summary", new AdminMerchantSummaryHandler());
        router.add("GET", "/api/admin/payments", new AdminPaymentsHandler());
        router.add("POST", "/api/admin/payments/status", new AdminPaymentStatusHandler());
        router.add("GET", "/api/admin/limit-requests", new AdminLimitRequestsHandler());
        router.add("POST", "/api/admin/limit-requests/decision", new AdminLimitRequestDecisionHandler());
        router.add("GET", "/api/admin/audit", new AdminAuditLogsHandler());
        router.add("GET", "/api/admin/reports/daily", new AdminDailyReportHandler());

        server.createContext("/", router);
        server.setExecutor(null);
        server.start();

        System.out.println("UniPay server running at http://localhost:" + port);
    }
}
