package com.handana.data.source;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.handana.annotations.Author;

import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapts Gson's generic objects to the DataSource interface. Swapping JSON libraries only touches
 * this class.
 */
@Author(name = "TBD", date = "2026-12-01")
public class GsonDataSourceAdapter implements DataSource {
    private final Map<String, Object> documents = new HashMap<>();
    private final Gson gson = new Gson();

    /**
     * Parses one JSON file (an array or an object) and stores it under {@code name} ("items",
     * "npcs", ...).
     */
    public void load(String name, Reader reader) {
        Object parsed = gson.fromJson(reader, Object.class);
        if (parsed == null) throw new JsonParseException("Empty data file: " + name);
        documents.put(name, parsed);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getRecords(String type) {
        Object direct = documents.get(type);
        if (direct instanceof List<?> list) return (List<Map<String, Object>>) list;
        for (Object doc : documents.values()) {
            if (doc instanceof Map<?, ?> map && map.get(type) instanceof List<?> list) {
                return (List<Map<String, Object>>) list;
            }
        }
        return Collections.emptyList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> getObject(String name) {
        Object direct = documents.get(name);
        if (direct instanceof Map<?, ?> map) return (Map<String, Object>) map;
        for (Object doc : documents.values()) {
            if (doc instanceof Map<?, ?> map && map.get(name) instanceof Map<?, ?> inner) {
                return (Map<String, Object>) inner;
            }
        }
        return Collections.emptyMap();
    }

    @Override
    public double getNumber(String name, double fallback) {
        for (Object doc : documents.values()) {
            if (doc instanceof Map<?, ?> map && map.get(name) instanceof Number n)
                return n.doubleValue();
        }
        return fallback;
    }
}
