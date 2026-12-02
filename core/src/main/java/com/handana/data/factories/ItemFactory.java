package com.handana.data.factories;

import static com.handana.data.Records.bool;
import static com.handana.data.Records.num;
import static com.handana.data.Records.requireStr;
import static com.handana.data.Records.str;
import static com.handana.data.Records.strings;

import com.handana.annotations.Author;
import com.handana.data.source.DataSource;
import com.handana.model.items.Decoration;
import com.handana.model.items.Dish;
import com.handana.model.items.Talent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Builds dishes, decorations and talents from items.json. Adding a dish means adding a row, not
 * code.
 */
@Author(name = "TBD", date = "2026-12-01")
public class ItemFactory {
    private final DataSource source;

    public ItemFactory(DataSource source) {
        this.source = source;
    }

    /** Builds every dish from items.json. */
    public List<Dish> createDishes() {
        List<Dish> out = new ArrayList<>();
        for (Map<String, Object> row : rows("dish")) {
            out.add(
                    new Dish(
                            requireStr(row, "name"),
                            num(row, "cost", 0),
                            str(row, "source", "GS"),
                            strings(row, "allergens"),
                            num(row, "portions", Dish.STANDARD_PORTIONS)));
        }
        return out;
    }

    /**
     * A row sold by both stores ("D1/D2") becomes two decorations: same name, so it counts as one
     * "kind", but with each store's own price and durability.
     */
    public List<Decoration> createDecorations() {
        List<Decoration> out = new ArrayList<>();
        for (Map<String, Object> row : rows("decoration")) {
            String name = requireStr(row, "name");
            String src = requireStr(row, "source");
            int seats = num(row, "seats", 0);
            boolean kind = bool(row, "countsAsKind", true);
            if (src.contains("/")) {
                out.add(
                        new Decoration(
                                name,
                                num(row, "cost", 0),
                                "D1",
                                durability(row, "durabilityD1"),
                                seats,
                                kind));
                out.add(
                        new Decoration(
                                name,
                                num(row, "d2Cost", num(row, "cost", 0)),
                                "D2",
                                durability(row, "durabilityD2"),
                                seats,
                                kind));
            } else {
                out.add(
                        new Decoration(
                                name,
                                num(row, "cost", 0),
                                src,
                                durability(row, "durability"),
                                seats,
                                kind));
            }
        }
        return out;
    }

    /** Builds the local artist and celebrity from items.json. */
    public List<Talent> createTalents() {
        List<Talent> out = new ArrayList<>();
        for (Map<String, Object> row : rows("talent")) {
            out.add(
                    new Talent(
                            requireStr(row, "name"),
                            num(row, "cost", 0),
                            num(row, "backupCost", 0),
                            bool(row, "celebrity", false)));
        }
        return out;
    }

    private static Decoration.Durability durability(Map<String, Object> row, String key) {
        return Decoration.Durability.valueOf(requireStr(row, key));
    }

    private List<Map<String, Object>> rows(String category) {
        return source.getRecords("items").stream()
                .filter(r -> category.equals(str(r, "category", "")))
                .toList();
    }
}
