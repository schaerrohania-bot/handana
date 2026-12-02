package com.handana.engine.dice;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;

import java.util.Random;

/** Normal dice: one fair roll from 1 to the number of sides. */
@Author(name = "TBD", date = "2026-12-01")
public class NormalRoller implements Roller {
    private final Random random = new Random();

    @Override
    public int roll(int sides) {
        return random.nextInt(sides) + 1;
    }
}
