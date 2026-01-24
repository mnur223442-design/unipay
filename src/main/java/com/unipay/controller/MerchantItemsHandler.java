package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.app.auth.Session;
import com.unipay.dao.MerchantDao;
import com.unipay.dao.MerchantItemDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MerchantItemsHandler implements RouteHandler {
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

        String search = context.getQueryParams().get("q");
        List<Map<String, Object>> items = merchantItemDao.listItems(merchantId, search);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("items", items);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
