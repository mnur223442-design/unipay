package com.unipay.service;

import com.unipay.app.auth.Session;
import com.unipay.dao.MerchantDao;
import com.unipay.dao.MerchantItemDao;
import com.unipay.dao.PaymentDao;
import com.unipay.dao.ReceiptDao;
import com.unipay.dao.StudentDao;
import com.unipay.dao.UserDao;
import com.unipay.model.User;
import com.unipay.util.EmailService;
import com.unipay.util.HashUtil;
import com.unipay.util.ReferenceUtil;
import com.unipay.util.ReceiptPdfUtil;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReceiptService {
    private final ReceiptDao receiptDao = new ReceiptDao();
    private final MerchantItemDao merchantItemDao = new MerchantItemDao();
    private final MerchantDao merchantDao = new MerchantDao();
    private final StudentDao studentDao = new StudentDao();
    private final UserDao userDao = new UserDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final PaymentService paymentService = new PaymentService();
    private final EmailService emailService = new EmailService();

    public ServiceResult<Map<String, Object>> createReceipt(Session session, int merchantId, List<ReceiptItemInput> items)
            throws Exception {
        requireMerchantSession(session, merchantId);
        if (items == null || items.isEmpty()) {
            return ServiceResult.fail(400, "Receipt items are required");
        }

        List<ReceiptItemLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ReceiptItemInput item : items) {
            ReceiptItemLine line = resolveLine(merchantId, item);
            total = total.add(line.lineTotal);
            lines.add(line);
        }

        String receiptCode = ReferenceUtil.generateReference("RCT");
        int receiptId = receiptDao.createReceipt(merchantId, total, receiptCode);
        for (ReceiptItemLine line : lines) {
            receiptDao.addReceiptItem(receiptId, line.itemId, line.itemCode, line.itemName,
                    line.quantity, line.unitPrice, line.lineTotal);
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("receiptId", receiptId);
        payload.put("receiptCode", receiptCode);
        payload.put("totalAmount", total);
        payload.put("items", toItemPayload(lines));
        payload.put("qrData", "UNIPAY|RECEIPT|" + receiptCode);
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> getReceipt(String code) throws Exception {
        Map<String, Object> receipt = receiptDao.findReceiptByCode(code);
        if (receipt == null) {
            return ServiceResult.fail(404, "Receipt not found");
        }
        List<Map<String, Object>> items = receiptDao.listReceiptItems((int) receipt.get("id"));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("receipt", receipt);
        payload.put("items", items);
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> payReceipt(Session session, String code, Map<String, String> form)
            throws Exception {
        if (!"STUDENT".equalsIgnoreCase(session.getRole())) {
            return ServiceResult.fail(403, "Only students can pay receipts");
        }
        String paymentMethod = ValidationUtil.require(form, "paymentMethod").toUpperCase();
        String password = ValidationUtil.require(form, "password");
        boolean confirmOverride = parseOptionalBoolean(form.get("confirmOverride"));

        Map<String, Object> receipt = receiptDao.findReceiptByCode(code);
        if (receipt == null) {
            return ServiceResult.fail(404, "Receipt not found");
        }
        if ("PAID".equals(String.valueOf(receipt.get("status")))) {
            return ServiceResult.fail(409, "Receipt already paid");
        }

        Integer studentRecordId = studentDao.findStudentIdByUserId(session.getUserId());
        if (studentRecordId == null) {
            return ServiceResult.fail(403, "Student profile missing");
        }

        User user = userDao.findById(session.getUserId());
        if (user == null || !HashUtil.verifyPassword(password, user.getPasswordHash())) {
            return ServiceResult.fail(401, "Invalid password");
        }

        Map<String, String> paymentForm = new LinkedHashMap<>();
        paymentForm.put("studentId", String.valueOf(studentRecordId));
        paymentForm.put("merchantId", String.valueOf(receipt.get("merchantId")));
        paymentForm.put("amount", String.valueOf(receipt.get("totalAmount")));
        paymentForm.put("paymentMethod", paymentMethod);
        paymentForm.put("purpose", "Receipt " + receipt.get("receiptCode"));
        if (confirmOverride) {
            paymentForm.put("confirmOverride", "true");
        }

        ServiceResult<Map<String, Object>> paymentResult = paymentService.createPayment(session, paymentForm);
        if (!paymentResult.isSuccess()) {
            return paymentResult;
        }

        Map<String, Object> paymentData = paymentResult.getData();
        int paymentId = (int) paymentData.get("paymentId");
        receiptDao.markReceiptPaid((int) receipt.get("id"), studentRecordId, paymentId,
                paymentMethod, String.valueOf(paymentData.get("reference")));
        sendReceiptEmail(code);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("receiptCode", receipt.get("receiptCode"));
        payload.put("paymentReference", paymentData.get("reference"));
        payload.put("message", "Payment received");
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> attachPayment(Session session, String code, String reference)
            throws Exception {
        requireMerchantSession(session, null);
        Map<String, Object> receipt = receiptDao.findReceiptByCode(code);
        if (receipt == null) {
            return ServiceResult.fail(404, "Receipt not found");
        }
        int merchantId = (int) receipt.get("merchantId");
        requireMerchantSession(session, merchantId);
        if ("PAID".equals(String.valueOf(receipt.get("status")))) {
            return ServiceResult.fail(409, "Receipt already paid");
        }
        Map<String, Object> payment = paymentDao.findPaymentByReference(reference);
        if (payment == null) {
            return ServiceResult.fail(404, "Payment not found");
        }
        Object paymentMerchantId = payment.get("merchantId");
        if (paymentMerchantId == null || ((int) paymentMerchantId) != merchantId) {
            return ServiceResult.fail(403, "Payment does not belong to this merchant");
        }
        String studentCode = String.valueOf(payment.get("studentId"));
        Map<String, Object> studentProfile = studentDao.findProfileByStudentCode(studentCode);
        if (studentProfile == null) {
            return ServiceResult.fail(404, "Student record not found");
        }
        int studentRecordId = (int) studentProfile.get("id");

        receiptDao.markReceiptPaid((int) receipt.get("id"), studentRecordId, (int) payment.get("id"),
                String.valueOf(payment.get("paymentMethod")), reference);
        sendReceiptEmail(code);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Receipt linked to payment");
        return ServiceResult.ok(payload);
    }

    public ServiceResult<Map<String, Object>> markCashPaid(Session session, String code, String studentCode)
            throws Exception {
        requireMerchantSession(session, null);
        Map<String, Object> receipt = receiptDao.findReceiptByCode(code);
        if (receipt == null) {
            return ServiceResult.fail(404, "Receipt not found");
        }
        int merchantId = (int) receipt.get("merchantId");
        requireMerchantSession(session, merchantId);
        if ("PAID".equals(String.valueOf(receipt.get("status")))) {
            return ServiceResult.fail(409, "Receipt already paid");
        }
        Map<String, Object> studentProfile = studentDao.findProfileByStudentCode(studentCode);
        if (studentProfile == null) {
            return ServiceResult.fail(404, "Student record not found");
        }
        int studentRecordId = (int) studentProfile.get("id");
        receiptDao.markReceiptPaidCash((int) receipt.get("id"), studentRecordId);
        sendReceiptEmail(code);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Cash receipt recorded");
        return ServiceResult.ok(payload);
    }

    public List<Map<String, Object>> listMerchantReceipts(Session session, int merchantId) throws Exception {
        requireMerchantSession(session, merchantId);
        return receiptDao.listReceiptsByMerchant(merchantId);
    }

    public List<Map<String, Object>> listStudentReceipts(Session session, int studentId) throws Exception {
        if ("STUDENT".equalsIgnoreCase(session.getRole())) {
            Integer mappedId = studentDao.findStudentIdByUserId(session.getUserId());
            if (mappedId == null || mappedId != studentId) {
                throw new IllegalArgumentException("Forbidden: student id mismatch");
            }
        }
        return receiptDao.listReceiptsByStudent(studentId);
    }

    public byte[] getReceiptPdf(Session session, String code) throws Exception {
        Map<String, Object> receipt = receiptDao.findReceiptByCode(code);
        if (receipt == null) {
            throw new IllegalArgumentException("Receipt not found");
        }
        if ("STUDENT".equalsIgnoreCase(session.getRole())) {
            Integer studentId = studentDao.findStudentIdByUserId(session.getUserId());
            Integer receiptStudentId = (Integer) receipt.get("studentId");
            if (studentId == null || receiptStudentId == null || !receiptStudentId.equals(studentId)) {
                throw new IllegalArgumentException("Forbidden: receipt not assigned to student");
            }
        } else if ("MERCHANT".equalsIgnoreCase(session.getRole())) {
            Map<String, Object> merchant = merchantDao.findMerchantByUserId(session.getUserId());
            if (merchant == null || (int) receipt.get("merchantId") != (int) merchant.get("merchantId")) {
                throw new IllegalArgumentException("Forbidden: receipt not assigned to merchant");
            }
        }
        List<Map<String, Object>> items = receiptDao.listReceiptItems((int) receipt.get("id"));
        return ReceiptPdfUtil.buildPdf(receipt, items);
    }

    private void sendReceiptEmail(String code) {
        try {
            Map<String, Object> receipt = receiptDao.findReceiptByCode(code);
            if (receipt == null || receipt.get("studentEmail") == null) {
                return;
            }
            List<Map<String, Object>> items = receiptDao.listReceiptItems((int) receipt.get("id"));
            byte[] pdf = ReceiptPdfUtil.buildPdf(receipt, items);
            String subject = "UniPay receipt " + receipt.get("receiptCode");
            String body = "Hello " + (receipt.get("studentName") == null ? "student" : receipt.get("studentName")) + ",\n\n"
                    + "Your receipt is ready.\n"
                    + "Receipt code: " + receipt.get("receiptCode") + "\n"
                    + "Merchant: " + receipt.get("merchantName") + "\n"
                    + "Total: " + receipt.get("totalAmount") + "\n";
            emailService.sendEmailWithAttachment(String.valueOf(receipt.get("studentEmail")),
                    subject, body, "receipt-" + receipt.get("receiptCode") + ".pdf", pdf, "application/pdf");
        } catch (Exception ex) {
            System.out.println("Receipt email failed: " + ex.getMessage());
        }
    }

    private void requireMerchantSession(Session session, Integer merchantId) throws Exception {
        if (!"MERCHANT".equalsIgnoreCase(session.getRole()) && !"ADMIN".equalsIgnoreCase(session.getRole())) {
            throw new IllegalArgumentException("Merchant access only");
        }
        if ("MERCHANT".equalsIgnoreCase(session.getRole())) {
            Map<String, Object> merchant = merchantDao.findMerchantByUserId(session.getUserId());
            if (merchant == null) {
                throw new IllegalArgumentException("Merchant profile not found");
            }
            if (merchantId != null && (int) merchant.get("merchantId") != merchantId) {
                throw new IllegalArgumentException("Forbidden: merchant id mismatch");
            }
        }
    }

    private ReceiptItemLine resolveLine(int merchantId, ReceiptItemInput item) throws Exception {
        if (item == null) {
            throw new IllegalArgumentException("Invalid receipt item");
        }
        int quantity = item.quantity <= 0 ? 1 : item.quantity;
        if (item.itemId != null) {
            Map<String, Object> existing = merchantItemDao.findItemById(merchantId, item.itemId);
            if (existing == null) {
                throw new IllegalArgumentException("Item not found");
            }
            BigDecimal unitPrice = (BigDecimal) existing.get("price");
            String itemCode = String.valueOf(existing.get("itemCode"));
            String itemName = String.valueOf(existing.get("itemName"));
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            return new ReceiptItemLine(item.itemId, itemCode, itemName, quantity, unitPrice, lineTotal);
        }
        String itemName = item.itemName;
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name is required");
        }
        BigDecimal unitPrice = item.unitPrice;
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Item price must be greater than 0");
        }
        String itemCode = item.itemCode != null && !item.itemCode.trim().isEmpty()
                ? item.itemCode.trim()
                : "CUSTOM";
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return new ReceiptItemLine(null, itemCode, itemName.trim(), quantity, unitPrice, lineTotal);
    }

    private List<Map<String, Object>> toItemPayload(List<ReceiptItemLine> lines) {
        List<Map<String, Object>> payload = new ArrayList<>();
        for (ReceiptItemLine line : lines) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("itemId", line.itemId);
            row.put("itemCode", line.itemCode);
            row.put("itemName", line.itemName);
            row.put("quantity", line.quantity);
            row.put("unitPrice", line.unitPrice);
            row.put("lineTotal", line.lineTotal);
            payload.add(row);
        }
        return payload;
    }

    private boolean parseOptionalBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }

    public static class ReceiptItemInput {
        public Integer itemId;
        public String itemCode;
        public String itemName;
        public BigDecimal unitPrice;
        public int quantity;
    }

    private static class ReceiptItemLine {
        private final Integer itemId;
        private final String itemCode;
        private final String itemName;
        private final int quantity;
        private final BigDecimal unitPrice;
        private final BigDecimal lineTotal;

        private ReceiptItemLine(Integer itemId, String itemCode, String itemName, int quantity,
                                BigDecimal unitPrice, BigDecimal lineTotal) {
            this.itemId = itemId;
            this.itemCode = itemCode;
            this.itemName = itemName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.lineTotal = lineTotal;
        }
    }
}
