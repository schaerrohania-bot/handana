package com.handana.data;

import com.handana.annotations.Author;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Small readers for the loosely-typed rows that come out of the JSON files. */
@Author(name = "TBD", date = "2026-12-01")
public final class Records {
    private Records() {}

    public static String str(Map<String, Object> row, String key, String fallback) {
        Object v = row.get(key);
        return v == null ? fallback : String.valueOf(v);
    }

    public static String requireStr(Map<String, Object> row, String key) {
        Object v = row.get(key);
        if (v == null) throw new IllegalArgumentException("Missing '" + key + "' in data row: " + row);
        return String.valueOf(v);
    }

    public static int num(Map<String, Object> row, String key, int fallback) {
        return row.get(key) instanceof Number n ? n.intValue() : fallback;
    }

    public static double dbl(Map<String, Object> row, String key, double fallback) {
        return row.get(key) instanceof Number n ? n.doubleValue() : fallback;
    }

    public static boolean bool(Map<String, Object> row, String key, boolean fallback) {
        return row.get(key) instanceof Boolean b ? b : fallback;
    }

    @SuppressWarnings("unchecked")
    public static List<String> strings(Map<String, Object> row, String key) {
        return row.get(key) instanceof List<?> l ? (List<String>) l : Collections.emptyList();
    }
}
