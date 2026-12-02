package com.handana.engine.dice;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;
import com.handana.model.plan.QualityStar;

import java.util.*;

/** The d20 tables from the design doc that turn a roll into a quality star for each food source. */
@Author(name = "TBD", date = "2026-12-01")
public class StarTable {
    public static class Range {
        private final int min;
        private final int max;
        private final QualityStar star;

        public Range(int min, int max, QualityStar star) {
            this.min = min;
            this.max = max;
            this.star = star;
        }

        public boolean matches(int roll) {
            return roll >= min && roll <= max;
        }

        public QualityStar getStar() {
            return star;
        }
    }

    private final Map<String, List<Range>> table = new HashMap<>();

    public StarTable() {
        table.put(
                "GS",
                Arrays.asList(
                        new Range(1, 2, QualityStar.BROKEN),
                        new Range(3, 8, QualityStar.NONE),
                        new Range(9, 15, QualityStar.BRONZE),
                        new Range(16, 19, QualityStar.SILVER),
                        new Range(20, 20, QualityStar.GOLD)));
        table.put(
                "PB_MORNING",
                Arrays.asList(
                        new Range(1, 1, QualityStar.NONE),
                        new Range(2, 5, QualityStar.BRONZE),
                        new Range(6, 11, QualityStar.SILVER),
                        new Range(12, 17, QualityStar.GOLD),
                        new Range(18, 20, QualityStar.PRISMATIC)));
        table.put(
                "PB",
                Arrays.asList(
                        new Range(1, 1, QualityStar.BROKEN),
                        new Range(2, 3, QualityStar.NONE),
                        new Range(4, 7, QualityStar.BRONZE),
                        new Range(8, 13, QualityStar.SILVER),
                        new Range(14, 19, QualityStar.GOLD),
                        new Range(20, 20, QualityStar.PRISMATIC)));
        table.put(
                "OS",
                Arrays.asList(
                        new Range(1, 1, QualityStar.NONE),
                        new Range(2, 3, QualityStar.BRONZE),
                        new Range(4, 8, QualityStar.SILVER),
                        new Range(9, 18, QualityStar.GOLD),
                        new Range(19, 20, QualityStar.PRISMATIC)));
    }

    /** Rolls a d20 and returns the quality star for that food source. */
    public QualityStar rollStar(String source, boolean isMorning, Roller roller) {
        String key = "PB".equals(source) && isMorning ? "PB_MORNING" : source;
        int roll = roller.roll(20);
        for (Range r : table.getOrDefault(key, Collections.emptyList())) {
            if (r.matches(roll)) return r.getStar();
        }
        return QualityStar.NONE;
    }
}
