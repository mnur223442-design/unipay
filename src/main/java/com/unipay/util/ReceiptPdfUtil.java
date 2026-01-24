package com.unipay.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReceiptPdfUtil {
    private ReceiptPdfUtil() {
    }

    public static byte[] buildPdf(Map<String, Object> receipt, List<Map<String, Object>> items) throws Exception {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            List<String> lines = buildLines(receipt, items);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setFont(PDType1Font.HELVETICA, 11);
                float margin = 48;
                float y = page.getMediaBox().getHeight() - margin;
                for (String line : lines) {
                    if (y < margin) {
                        break;
                    }
                    content.beginText();
                    content.newLineAtOffset(margin, y);
                    content.showText(line);
                    content.endText();
                    y -= 16;
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }

    private static List<String> buildLines(Map<String, Object> receipt, List<Map<String, Object>> items) {
        List<String> lines = new ArrayList<>();
        lines.add("UniPay Receipt");
        lines.add("----------------------------------------");
        lines.add("Receipt code: " + value(receipt.get("receiptCode")));
        lines.add("Merchant: " + value(receipt.get("merchantName")));
        lines.add("Student: " + value(receipt.get("studentName")) + " (" + value(receipt.get("studentCode")) + ")");
        lines.add("Status: " + value(receipt.get("status")));
        lines.add("Payment method: " + value(receipt.get("paymentMethod")));
        lines.add("Payment reference: " + value(receipt.get("paymentReference")));
        lines.add("Created: " + value(receipt.get("createdAt")));
        lines.add("Paid: " + value(receipt.get("paidAt")));
        lines.add("");
        lines.add("Items:");
        lines.add("----------------------------------------");
        for (Map<String, Object> item : items) {
            String line = value(item.get("itemName")) + " | Qty " + value(item.get("quantity"))
                    + " | " + value(item.get("unitPrice")) + " | " + value(item.get("lineTotal"));
            lines.add(line);
        }
        lines.add("----------------------------------------");
        lines.add("Total: " + value(receipt.get("totalAmount")));
        return lines;
    }

    private static String value(Object value) {
        return value == null ? "-" : String.valueOf(value);
    }
}
