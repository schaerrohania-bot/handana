package com.handana.model.items;

import com.handana.annotations.Author;

import java.util.Collections;
import java.util.List;

/** A food tray. Knows its allergens and how many guests one tray feeds. */
@Author(name = "TBD", date = "2026-12-01")
public class Dish extends Item {
    public static final int STANDARD_PORTIONS = 5;

    private final List<String> allergens;
    private final int portionsPerTray;

    public Dish(
            String name, int baseCost, String source, List<String> allergens, int portionsPerTray) {
        super(name, baseCost, source);
        if (portionsPerTray <= 0)
            throw new IllegalArgumentException("portionsPerTray must be positive");
        this.allergens = allergens == null ? Collections.emptyList() : List.copyOf(allergens);
        this.portionsPerTray = portionsPerTray;
    }

    public List<String> getAllergens() {
        return allergens;
    }

    /** 5 for a normal dish, 10 for Lechon (data-driven, see items.json). */
    public int getPortionsPerTray() {
        return portionsPerTray;
    }

    /**
     * Lechon is a favorite for every guest, so it is the dish that serves more than the standard
     * amount.
     */
    public boolean isCrowdFavorite() {
        return portionsPerTray > STANDARD_PORTIONS;
    }
}
