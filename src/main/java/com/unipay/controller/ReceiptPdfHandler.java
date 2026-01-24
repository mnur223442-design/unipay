package com.unipay.controller;

import com.sun.net.httpserver.HttpExchange;
import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.service.ReceiptService;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.io.OutputStream;

public class ReceiptPdfHandler implements RouteHandler {
    private final ReceiptService receiptService = new ReceiptService();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "STUDENT", "MERCHANT");
        String code = context.getPathParam("code");
        byte[] pdf;
        try {
            pdf = receiptService.getReceiptPdf(session, code);
        } catch (IllegalArgumentException ex) {
            HttpUtil.sendError(context.getExchange(), 400, ex.getMessage());
            return;
        }

        HttpExchange exchange = context.getExchange();
        exchange.getResponseHeaders().set("Content-Type", "application/pdf");
        exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=receipt-" + code + ".pdf");
        exchange.sendResponseHeaders(200, pdf.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(pdf);
        }
    }
}
