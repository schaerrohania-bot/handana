package com.handana.engine.dice;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;

/** Always rolls the same number (clamped to 1..sides). For tests. */
@Author(name = "TBD", date = "2026-12-01")
public class FixedRoller implements Roller {
    private final int value;

    public FixedRoller(int value) {
        this.value = value;
    }

    @Override
    public int roll(int sides) {
        return Math.max(1, Math.min(value, sides));
    }
}
