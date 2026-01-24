package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.MerchantDao;
import com.unipay.dao.MerchantItemDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;
import com.unipay.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class MerchantItemCreateHandler implements RouteHandler {
    private final MerchantDao merchantDao = new MerchantDao();
    private final MerchantItemDao merchantItemDao = new MerchantItemDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        Session session = AuthUtil.requireAnyRole(context, "ADMIN", "MERCHANT");
        int merchantId = Integer.parseInt(context.getPathParam("id"));
        if ("MERCHANT".equalsIgnoreCase(session.getRole())) {
            Integer mappedId = merchantDao.findMerchantIdByUserId(session.getUserId());
            if (mappedId == null || mappedId != merchantId) {
                HttpUtil.sendError(context.getExchange(), 403, "Forbidden: merchant id mismatch");
                return;
            }
        }

        Map<String, String> form = context.getFormParams();
        String itemCode = ValidationUtil.require(form, "itemCode");
        String itemName = ValidationUtil.require(form, "itemName");
        BigDecimal price = ValidationUtil.requirePositiveAmount(form, "price");
        int stockQty = parseInt(form.get("stockQty"), 0);

        ValidationUtil.requireMaxLength(itemCode, 40, "Item code");
        ValidationUtil.requireMaxLength(itemName, 120, "Item name");

        int itemId = merchantItemDao.createItem(merchantId, itemCode.trim(), itemName.trim(), price, stockQty);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("itemId", itemId);
        payload.put("message", "Item added");
        HttpUtil.sendJson(context.getExchange(), 201, payload);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ex) {
            return fallback;
        }
    }
}
