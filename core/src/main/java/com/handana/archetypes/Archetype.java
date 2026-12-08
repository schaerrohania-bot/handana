package com.handana.archetypes;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;
import com.handana.engine.dice.NormalRoller;
import com.handana.model.items.PriceCategory;

/**
 * The player type. Decides daily AP, number of days, price and score multipliers, and which dice
 * are used.
 */
@Author(name = "TBD", date = "2026-12-01")
public abstract class Archetype {
    private Roller roller;

    public abstract String getName();

    /** Key used by saves and ArchetypeFactory, e.g. "PEOPLE_PLEASER". */
    public abstract String getKey();

    public abstract int getTotalDays();

    /** Wake-up table (design doc 1.4): d6 1-2 late 40, 3-4 default 50, 5-6 early 60. */
    public int dailyAp(int day, int roll) {
        if (roll <= 2) return 40;
        if (roll <= 4) return 50;
        return 60;
    }

    public double getCostMultiplier() {
        return 1.0;
    }

    /** Cost multiplier for one kind of purchase. Most archetypes pay the same for everything. */
    public double getCostMultiplier(PriceCategory category) {
        return getCostMultiplier();
    }

    public double getScoreMultiplier() {
        return 1.0;
    }

    public double getViolationMultiplier() {
        return 1.0;
    }

    public boolean hasDailyFavor() {
        return false;
    }

    /**
     * Whether this archetype may reroll the quality of one tray each day (only the Perfectionist).
     */
    public boolean canRerollTrays() {
        return false;
    }

    public boolean isBlindToPreferences() {
        return false;
    }

    /** Only the Base Guy lets the player type a name; the others have fixed characters. */
    public boolean asksForName() {
        return false;
    }

    /**
     * How strongly random DAILY events hit this archetype. IDGAF halves bad ones and doubles good
     * ones.
     */
    public double eventScale(boolean goodEvent) {
        return 1.0;
    }

    /** The dice this archetype uses. Created once and reused. */
    public final Roller getRoller() {
        if (roller == null) roller = createRoller();
        return roller;
    }

    protected Roller createRoller() {
        return new NormalRoller();
    }
}
