package com.unipay.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.unipay.util.HttpException;
import com.unipay.util.HttpUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Router implements HttpHandler {
    private static class Route {
        private final String method;
        private final String pattern;
        private final String[] segments;
        private final RouteHandler handler;

        private Route(String method, String pattern, RouteHandler handler) {
            this.method = method;
            this.pattern = pattern;
            this.segments = trimSlashes(pattern).split("/");
            this.handler = handler;
        }

        private static String trimSlashes(String path) {
            if (path == null || path.isEmpty()) {
                return "";
            }
            String trimmed = path;
            if (trimmed.startsWith("/")) {
                trimmed = trimmed.substring(1);
            }
            if (trimmed.endsWith("/")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1);
            }
            return trimmed;
        }

        private Map<String, String> match(String path) {
            String trimmed = trimSlashes(path);
            String[] pathSegments = trimmed.isEmpty() ? new String[0] : trimmed.split("/");
            if (segments.length != pathSegments.length) {
                return null;
            }
            Map<String, String> params = new LinkedHashMap<>();
            for (int i = 0; i < segments.length; i++) {
                String routeSegment = segments[i];
                String pathSegment = pathSegments[i];
                if (routeSegment.startsWith("{") && routeSegment.endsWith("}")) {
                    String key = routeSegment.substring(1, routeSegment.length() - 1);
                    params.put(key, pathSegment);
                } else if (!routeSegment.equals(pathSegment)) {
                    return null;
                }
            }
            return params;
        }
    }

    private final List<Route> routes = new ArrayList<>();

    public void add(String method, String pattern, RouteHandler handler) {
        routes.add(new Route(method.toUpperCase(Locale.ENGLISH), pattern, handler));
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase(Locale.ENGLISH);
        if ("OPTIONS".equals(method)) {
            HttpUtil.sendOptions(exchange);
            return;
        }
        String path = exchange.getRequestURI().getPath();
        for (Route route : routes) {
            if (!route.method.equals(method)) {
                continue;
            }
            Map<String, String> params = route.match(path);
            if (params == null) {
                continue;
            }
            RequestContext context = new RequestContext(exchange, params);
            try {
                route.handler.handle(context);
            } catch (HttpException ex) {
                HttpUtil.sendError(exchange, ex.getStatusCode(), ex.getMessage());
            } catch (IllegalArgumentException ex) {
                HttpUtil.sendError(exchange, 400, ex.getMessage());
            } catch (Exception ex) {
                HttpUtil.sendError(exchange, 500, "Server error: " + ex.getMessage());
            }
            return;
        }
        HttpUtil.sendError(exchange, 404, "Route not found");
    }
}
