package com.handana.archetypes;

import com.handana.annotations.Author;

/** Niña: 8 days and 90 AP to start, but burns out (-10 AP every day). */
@Author(name = "TBD", date = "2026-12-01")
public class Efficient extends Archetype {
    public static final int STARTING_AP = 90;
    public static final int BURNOUT_PER_DAY = 10;
    private static final int MIN_AP = 10;

    @Override
    public String getName() {
        return "Efficient";
    }

    @Override
    public String getKey() {
        return "EFFICIENT";
    }

    @Override
    public int getTotalDays() {
        return 8;
    }

    /** Ignores the wake-up roll: 90, 80, 70 ... (burnout), never below a small positive floor. */
    @Override
    public int dailyAp(int day, int roll) {
        return Math.max(MIN_AP, STARTING_AP - (day - 1) * BURNOUT_PER_DAY);
    }
}
