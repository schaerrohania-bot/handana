package com.handana.engine.pricing;

import com.handana.annotations.Author;
import com.handana.engine.contracts.PriceModifier;

/** Viral Post: every shop raises prices by 30% for the rest of the game. */
@Author(name = "TBD", date = "2026-12-01")
public class ViralPostSurcharge implements PriceModifier {
    private final double multiplier;

    public ViralPostSurcharge(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double modify(double cost) {
        return cost * multiplier;
    }
}
