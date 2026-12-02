package com.handana.archetypes;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;
import com.handana.engine.dice.BestOfTwoRoller;
import com.handana.engine.dice.NormalRoller;

/** Sam: rolls every die twice and keeps the better one, but cannot see preferences or allergies. */
@Author(name = "TBD", date = "2026-12-01")
public class Idgaf extends Archetype {
    @Override
    public String getName() {
        return "IDGAF";
    }

    @Override
    public String getKey() {
        return "IDGAF";
    }

    @Override
    public int getTotalDays() {
        return 7;
    }

    @Override
    public boolean isBlindToPreferences() {
        return true;
    }

    @Override
    public double eventScale(boolean goodEvent) {
        return goodEvent ? 2.0 : 0.5;
    }

    @Override
    protected Roller createRoller() {
        return new BestOfTwoRoller(new NormalRoller());
    }
}
