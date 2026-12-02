package com.handana.archetypes;

import com.handana.annotations.Author;

/** Leila: half violation penalties, but gets a favor request every day (-3 if missed). */
@Author(name = "TBD", date = "2026-12-01")
public class PeoplePleaser extends Archetype {
    @Override
    public String getName() {
        return "People Pleaser";
    }

    @Override
    public String getKey() {
        return "PEOPLE_PLEASER";
    }

    @Override
    public int getTotalDays() {
        return 7;
    }

    @Override
    public double getViolationMultiplier() {
        return 0.5;
    }

    @Override
    public boolean hasDailyFavor() {
        return true;
    }
}
