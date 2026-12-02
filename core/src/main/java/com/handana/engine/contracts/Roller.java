package com.handana.engine.contracts;

import com.handana.annotations.Author;

/** A dice roller. Swappable so IDGAF can roll twice and tests can fix the result. */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface Roller {
    int roll(int sides);
}
