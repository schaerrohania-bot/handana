package com.handana.engine.pricing;

import com.handana.annotations.Author;
import com.handana.engine.contracts.PriceModifier;

/** Perfectionist: actions take twice the AP (multiplier 2.0). */
@Author(name = "TBD", date = "2026-12-01")
public class ArchetypeSurcharge implements PriceModifier {
    private final double multiplier;

    public ArchetypeSurcharge(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double modify(double cost) {
        return cost * multiplier;
    }
}
