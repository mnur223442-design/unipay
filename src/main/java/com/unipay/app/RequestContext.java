package com.unipay.app;

import com.sun.net.httpserver.HttpExchange;
import com.unipay.util.RequestUtil;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

public class RequestContext {
    private final HttpExchange exchange;
    private final Map<String, String> pathParams;
    private final Map<String, String> queryParams;
    private String body;
    private Map<String, String> formParams;

    public RequestContext(HttpExchange exchange, Map<String, String> pathParams) {
        this.exchange = exchange;
        this.pathParams = pathParams == null ? Collections.emptyMap() : pathParams;
        this.queryParams = RequestUtil.parseQuery(exchange.getRequestURI().getQuery());
    }

    public String getMethod() {
        return exchange.getRequestMethod();
    }

    public String getPathParam(String key) {
        return pathParams.get(key);
    }

    public Map<String, String> getQueryParams() {
        return queryParams;
    }

    public String getBody() throws IOException {
        if (body == null) {
            body = RequestUtil.readBody(exchange);
        }
        return body;
    }

    public Map<String, String> getFormParams() throws IOException {
        if (formParams == null) {
            formParams = RequestUtil.parseForm(getBody());
        }
        return formParams;
    }

    public HttpExchange getExchange() {
        return exchange;
    }

    public String getHeader(String name) {
        return exchange.getRequestHeaders().getFirst(name);
    }

    public String getClientIp() {
        if (exchange.getRemoteAddress() == null || exchange.getRemoteAddress().getAddress() == null) {
            return "unknown";
        }
        return exchange.getRemoteAddress().getAddress().getHostAddress();
    }
}
