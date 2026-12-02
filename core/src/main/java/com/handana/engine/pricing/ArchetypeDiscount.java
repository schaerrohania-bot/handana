package com.handana.engine.pricing;

import com.handana.annotations.Author;
import com.handana.engine.contracts.PriceModifier;

/** Procrastinator: actions take 25% less AP (multiplier 0.75). */
@Author(name = "TBD", date = "2026-12-01")
public class ArchetypeDiscount implements PriceModifier {
    private final double multiplier;

    public ArchetypeDiscount(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double modify(double cost) {
        return cost * multiplier;
    }
}
