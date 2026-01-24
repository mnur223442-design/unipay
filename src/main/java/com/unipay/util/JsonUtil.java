package com.unipay.util;

import java.util.List;
import java.util.Map;

public class JsonUtil {
    private JsonUtil() {
    }

    public static String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String) {
            return "\"" + escape((String) value) + "\"";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof Map) {
            return toJsonObject((Map<?, ?>) value);
        }
        if (value instanceof List) {
            return toJsonArray((List<?>) value);
        }
        return "\"" + escape(value.toString()) + "\"";
    }

    public static String toJsonObject(Map<?, ?> map) {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                builder.append(",");
            }
            String key = String.valueOf(entry.getKey());
            builder.append("\"").append(escape(key)).append("\":");
            builder.append(toJson(entry.getValue()));
            first = false;
        }
        builder.append("}");
        return builder.toString();
    }

    public static String toJsonArray(List<?> list) {
        StringBuilder builder = new StringBuilder();
        builder.append("[");
        boolean first = true;
        for (Object item : list) {
            if (!first) {
                builder.append(",");
            }
            builder.append(toJson(item));
            first = false;
        }
        builder.append("]");
        return builder.toString();
    }

    private static String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
