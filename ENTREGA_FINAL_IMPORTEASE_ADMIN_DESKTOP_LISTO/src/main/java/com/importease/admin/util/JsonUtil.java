package com.importease.admin.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JsonUtil {
    private JsonUtil() {}

    public static String value(String json, String key) {
        if (json == null || key == null) return null;
        String quoted = Pattern.quote(key);
        Pattern p = Pattern.compile("\\\"" + quoted + "\\\"\\s*:\\s*(?:\\\"([^\\\"]*)\\\"|([^,}\\]]+))", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(json);
        if (m.find()) {
            String v = m.group(1) != null ? m.group(1) : m.group(2);
            return clean(v);
        }
        return null;
    }

    public static String object(String json, String key) {
        if (json == null || json.isBlank() || key == null || key.isBlank()) {
            return null;
        }

        Pattern p = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return null;
        }

        int start = m.end();
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        if (start >= json.length()) {
            return null;
        }

        char ch = json.charAt(start);
        if (ch == '{' || ch == '[') {
            return extractBalanced(json, start, ch, ch == '{' ? '}' : ']');
        }
        if (ch == '"') {
            return extractQuoted(json, start);
        }

        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == ',' || c == '}' || c == ']') {
                break;
            }
            end++;
        }
        String raw = json.substring(start, end).trim();
        return raw.isEmpty() ? null : raw;
    }

    public static List<Map<String, String>> objects(String json) {
        List<Map<String, String>> rows = new ArrayList<>();
        if (json == null || json.isBlank()) return rows;
        String source = json.trim();
        int arrayStart = source.indexOf('[');
        if (arrayStart >= 0) {
            int arrayEnd = source.lastIndexOf(']');
            if (arrayEnd > arrayStart) source = source.substring(arrayStart, arrayEnd + 1);
        }
        List<String> objs = collectObjects(source);
        for (String obj : objs) {
            Map<String, String> map = fields(obj);
            if (!map.isEmpty()) rows.add(map);
        }
        if (rows.isEmpty() && source.startsWith("{") && source.endsWith("}")) {
            Map<String, String> map = fields(source);
            if (!map.isEmpty()) rows.add(map);
        }
        return rows;
    }

    public static Map<String, String> fields(String obj) {
        Map<String, String> map = new LinkedHashMap<>();
        if (obj == null) return map;
        Pattern p = Pattern.compile("\\\"([^\\\"]+)\\\"\\s*:\\s*(\\\"(?:[^\\\\\\\"]|\\\\.)*\\\"|[^,{}\\[\\]]+)");
        Matcher m = p.matcher(obj);
        while (m.find()) {
            String key = clean(m.group(1));
            String val = clean(m.group(2));
            if (key.length() <= 40) map.put(key, val);
        }
        return map;
    }

    private static List<String> collectObjects(String json) {
        List<String> out = new ArrayList<>();
        boolean inString = false;
        boolean escape = false;
        int depth = 0;
        int start = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escape) { escape = false; continue; }
            if (c == '\\') { escape = true; continue; }
            if (c == '"') { inString = !inString; continue; }
            if (inString) continue;
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    out.add(json.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return out;
    }

    private static String extractBalanced(String text, int start, char open, char close) {
        boolean inString = false;
        boolean escape = false;
        int depth = 0;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escape) {
                escape = false;
                continue;
            }
            if (c == '\\') {
                escape = true;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (inString) {
                continue;
            }
            if (c == open) {
                depth++;
            } else if (c == close) {
                depth--;
                if (depth == 0) {
                    return text.substring(start, i + 1);
                }
            }
        }
        return text.substring(start);
    }

    private static String extractQuoted(String text, int start) {
        boolean escape = false;
        for (int i = start + 1; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escape) {
                escape = false;
                continue;
            }
            if (c == '\\') {
                escape = true;
                continue;
            }
            if (c == '"') {
                return text.substring(start, i + 1);
            }
        }
        return text.substring(start);
    }

    public static String clean(String s) {
        if (s == null) return "";
        String v = s.trim();
        if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
            v = v.substring(1, v.length() - 1);
        }
        v = v.replace("\\\"", "\"").replace("\\n", " ").replace("\\r", "").trim();
        return "null".equalsIgnoreCase(v) ? "" : v;
    }

    public static String json(Map<String, ?> values) {
        java.util.StringJoiner sj = new java.util.StringJoiner(",", "{", "}");
        values.forEach((k, v) -> sj.add("\"" + escape(k) + "\":" + toJsonValue(v)));
        return sj.toString();
    }

    private static String toJsonValue(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return String.valueOf(v);
        return "\"" + escape(String.valueOf(v)) + "\"";
    }

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
