package com.handana.archetypes;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public class Procrastinator extends Archetype {
    @Override public String getName() { return "Procrastinator"; }
    @Override public String getKey() { return "PROCRASTINATOR"; }
    @Override public int getTotalDays() { return 5; }
    @Override public double getCostMultiplier() { return 0.75; }
}
