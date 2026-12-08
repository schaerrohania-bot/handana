package com.handana.archetypes;

import com.handana.annotations.Author;
import com.handana.model.items.PriceCategory;

/** Julio: 1.3x score, but food and decorations cost 2x AP (booked talent costs the normal AP). */
@Author(name = "TBD", date = "2026-12-01")
public class Perfectionist extends Archetype {
    @Override
    public String getName() {
        return "Perfectionist";
    }

    @Override
    public String getKey() {
        return "PERFECTIONIST";
    }

    @Override
    public int getTotalDays() {
        return 7;
    }

    @Override
    public boolean canRerollTrays() {
        return true;
    }

    @Override
    public double getCostMultiplier() {
        return 2.0;
    }

    @Override
    public double getCostMultiplier(PriceCategory category) {
        return category == PriceCategory.TALENT ? 1.0 : getCostMultiplier();
    }

    @Override
    public double getScoreMultiplier() {
        return 1.3;
    }
}
