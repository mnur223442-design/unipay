package com.unipay.app;

@FunctionalInterface
public interface RouteHandler {
    void handle(RequestContext context) throws Exception;
}
