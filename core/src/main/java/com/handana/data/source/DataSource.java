package com.handana.data.source;

import com.handana.annotations.Author;

import java.util.List;
import java.util.Map;

/**
 * Where raw content rows come from. Factories only know this interface (Adapter pattern, doc 5.3).
 */
@Author(name = "TBD", date = "2026-12-01")
public interface DataSource {
    /**
     * Rows of a list, e.g. "items", "locals", "nonLocals", "vendors", "guaranteed", "daily",
     * "normalRanges".
     */
    List<Map<String, Object>> getRecords(String type);

    /** A keyed object, e.g. "dialogue" or "priest". Empty map if it does not exist. */
    Map<String, Object> getObject(String name);

    /** A single number from a top-level object (e.g. dailyChancePercent), or the fallback. */
    double getNumber(String name, double fallback);
}
