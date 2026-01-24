package com.unipay.util;

import java.util.List;
import java.util.Map;

public class CsvUtil {
    private CsvUtil() {
    }

    public static String toCsv(List<Map<String, Object>> rows, List<String> headers) {
        StringBuilder builder = new StringBuilder();
        builder.append(String.join(",", headers)).append("\n");
        for (Map<String, Object> row : rows) {
            for (int i = 0; i < headers.size(); i++) {
                if (i > 0) {
                    builder.append(",");
                }
                String key = headers.get(i);
                Object value = row.get(key);
                builder.append(escape(value));
            }
            builder.append("\n");
        }
        return builder.toString();
    }

    private static String escape(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        boolean needsQuotes = text.contains(",") || text.contains("\n") || text.contains("\r") || text.contains("\"");
        if (needsQuotes) {
            text = text.replace("\"", "\"\"");
            return "\"" + text + "\"";
        }
        return text;
    }
}
