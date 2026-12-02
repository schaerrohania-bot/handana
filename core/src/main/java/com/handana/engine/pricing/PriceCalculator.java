package com.handana.engine.pricing;

import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.engine.contracts.PriceModifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Starts from the base cost and applies each modifier in order, then rounds once at the end. Order:
 * base cost, archetype, lasting events (Viral Post), then today's events. Rounding rule: half up,
 * and anything that costs something never rounds down to free (minimum 1 AP).
 */
@Author(name = "TBD", date = "2026-12-01")
public class PriceCalculator {
    private final List<PriceModifier> lasting = new ArrayList<>();
    private final List<PriceModifier> daily = new ArrayList<>();

    /** Builds a calculator with the archetype's own discount or surcharge already in the chain. */
    public static PriceCalculator forArchetype(Archetype archetype) {
        PriceCalculator calc = new PriceCalculator();
        double m = archetype.getCostMultiplier();
        if (m < 1.0) calc.addLasting(new ArchetypeDiscount(m));
        if (m > 1.0) calc.addLasting(new ArchetypeSurcharge(m));
        return calc;
    }

    /** Stays for the rest of the game (archetype, Viral Post). */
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

    /** The final AP cost: base cost through every modifier, rounded, minimum 1. */
    public int calculate(int baseCost) {
        if (baseCost <= 0) return 0;
        double current = baseCost;
        for (PriceModifier m : lasting) current = m.modify(current);
        for (PriceModifier m : daily) current = m.modify(current);
        return Math.max(1, (int) Math.round(current));
    }
}
