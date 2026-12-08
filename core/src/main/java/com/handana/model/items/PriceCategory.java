package com.handana.model.items;

import com.handana.annotations.Author;

/** What kind of thing is being priced. Some archetypes pay a different multiplier for each kind. */
@Author(name = "TBD", date = "2026-12-02")
public enum PriceCategory {
    FOOD,
    DECORATION,
    TALENT,
    GENERAL;

    /** Food and dishes are FOOD, chairs and decorations are DECORATION, booked acts are TALENT. */
    public static PriceCategory of(Item item) {
        if (item instanceof Dish) {
            return FOOD;
        }
        if (item instanceof Decoration) {
            return DECORATION;
        }
        if (item instanceof Talent) {
            return TALENT;
        }
        return GENERAL;
    }
}
