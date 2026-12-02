package com.handana.archetypes;

import com.handana.annotations.Author;

/** Julio: 1.2x score, but every action costs 2x AP. */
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
    public double getCostMultiplier() {
        return 2.0;
    }

    @Override
    public double getScoreMultiplier() {
        return 1.2;
    }
}
