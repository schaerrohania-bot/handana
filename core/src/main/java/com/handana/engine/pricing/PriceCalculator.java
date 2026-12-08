package com.handana.engine.pricing;

import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.engine.contracts.PriceModifier;
import com.handana.model.items.Item;
import com.handana.model.items.PriceCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * Starts from the base cost and applies each modifier in order, then rounds once at the end. Order:
 * base cost, archetype (which can differ per kind of purchase), lasting events (Viral Post), then
 * today's events. Rounding rule: half up, and anything that costs something never rounds down to
 * free (minimum 1 AP).
 */
@Author(name = "TBD", date = "2026-12-01")
public class PriceCalculator {
    private final Archetype archetype;
    private final List<PriceModifier> lasting = new ArrayList<>();
    private final List<PriceModifier> daily = new ArrayList<>();

    /** A calculator with no archetype changes (used by tests). */
    public PriceCalculator() {
        this(null);
    }

    private PriceCalculator(Archetype archetype) {
        this.archetype = archetype;
    }

    /** Builds a calculator that applies this archetype's own discount or surcharge. */
    public static PriceCalculator forArchetype(Archetype archetype) {
        return new PriceCalculator(archetype);
    }

    /** Stays for the rest of the game (Viral Post). It applies to every kind of purchase. */
    public void addLasting(PriceModifier modifier) {
        lasting.add(modifier);
    }

    /** Only for today; removed by clearDaily() when the next day starts. */
    public void addDaily(PriceModifier modifier) {
        daily.add(modifier);
    }

    /** Removes today's price changes at the start of a new day. */
    public void clearDaily() {
        daily.clear();
    }

    /** The cost of an item. The kind (food, decoration, talent) is worked out from the item. */
    public int calculate(Item item) {
        return calculate(item.getBaseCost(), PriceCategory.of(item));
    }

    /** The cost of something that is not a specific kind of item. */
    public int calculate(int baseCost) {
        return calculate(baseCost, PriceCategory.GENERAL);
    }

    /** The final AP cost: base cost through every modifier, rounded, minimum 1. */
    public int calculate(int baseCost, PriceCategory category) {
        if (baseCost <= 0) {
            return 0;
        }
        double current = baseCost;
        double m = archetype == null ? 1.0 : archetype.getCostMultiplier(category);
        if (m < 1.0) {
            current = new ArchetypeDiscount(m).modify(current);
        } else if (m > 1.0) {
            current = new ArchetypeSurcharge(m).modify(current);
        }
        for (PriceModifier mod : lasting) {
            current = mod.modify(current);
        }
        for (PriceModifier mod : daily) {
            current = mod.modify(current);
        }
        return Math.max(1, (int) Math.round(current));
    }
}
