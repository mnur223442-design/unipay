package com.unipay.controller;

import com.unipay.app.RequestContext;
import com.unipay.app.RouteHandler;
import com.unipay.dao.MerchantDao;
import com.unipay.util.AuthUtil;
import com.unipay.util.HttpUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MerchantsListHandler implements RouteHandler {
    private final MerchantDao merchantDao = new MerchantDao();

    @Override
    public void handle(RequestContext context) throws Exception {
        AuthUtil.requireSession(context);
        List<Map<String, Object>> merchants = merchantDao.listMerchants();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("merchants", merchants);
        HttpUtil.sendJson(context.getExchange(), 200, payload);
    }
}
