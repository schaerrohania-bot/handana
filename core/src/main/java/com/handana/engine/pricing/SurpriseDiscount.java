package com.handana.engine.pricing;

import com.handana.annotations.Author;
import com.handana.engine.contracts.PriceModifier;

/** Daily event: buying costs 20% less AP today (multiplier already scaled by the archetype). */
@Author(name = "TBD", date = "2026-12-01")
public class SurpriseDiscount implements PriceModifier {
    private final double multiplier;

    public SurpriseDiscount(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double modify(double cost) {
        return cost * multiplier;
    }
}
