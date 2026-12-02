package com.handana.data;

import com.handana.annotations.Author;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Small readers for the loosely-typed rows that come out of the JSON files. */
@Author(name = "TBD", date = "2026-12-01")
public final class Records {
    private Records() {}

    /** Reads text from a data row, or the fallback if missing. */
    public static String str(Map<String, Object> row, String key, String fallback) {
        Object v = row.get(key);
        return v == null ? fallback : String.valueOf(v);
    }

    /** Reads text from a data row and fails loudly if it is missing. */
    public static String requireStr(Map<String, Object> row, String key) {
        Object v = row.get(key);
        if (v == null)
            throw new IllegalArgumentException("Missing '" + key + "' in data row: " + row);
        return String.valueOf(v);
    }

    /** Reads a whole number from a data row. */
    public static int num(Map<String, Object> row, String key, int fallback) {
        return row.get(key) instanceof Number n ? n.intValue() : fallback;
    }

    /** Reads a decimal number from a data row. */
    public static double dbl(Map<String, Object> row, String key, double fallback) {
        return row.get(key) instanceof Number n ? n.doubleValue() : fallback;
    }

    /** Reads a true/false from a data row. */
    public static boolean bool(Map<String, Object> row, String key, boolean fallback) {
        return row.get(key) instanceof Boolean b ? b : fallback;
    }

    /** Reads a list of text from a data row. */
    @SuppressWarnings("unchecked")
    public static List<String> strings(Map<String, Object> row, String key) {
        return row.get(key) instanceof List<?> l ? (List<String>) l : Collections.emptyList();
    }
}
