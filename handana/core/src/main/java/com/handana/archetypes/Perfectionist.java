package com.handana.archetypes;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public class Perfectionist extends Archetype {
    @Override public String getName() { return "Perfectionist"; }
    @Override public String getKey() { return "PERFECTIONIST"; }
    @Override public int getTotalDays() { return 7; }
    @Override public double getCostMultiplier() { return 2.0; }
    @Override public double getScoreMultiplier() { return 1.2; }
}
