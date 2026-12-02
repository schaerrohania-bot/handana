package com.handana.engine.dice;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;

/** IDGAF dice: rolls twice and keeps the higher result. */
@Author(name = "TBD", date = "2026-12-01")
public class BestOfTwoRoller implements Roller {
    private final Roller base;

    public BestOfTwoRoller(Roller base) {
        this.base = base;
    }

    @Override
    public int roll(int sides) {
        return Math.max(base.roll(sides), base.roll(sides));
    }
}
