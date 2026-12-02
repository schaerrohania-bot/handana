package com.handana.model.items;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Breakable;
import com.handana.engine.contracts.Roller;

/** A decoration lot or chair set. Some can break; chairs also give seats. */
@Author(name = "TBD", date = "2026-12-01")
public class Decoration extends Item implements Breakable {

    /**
     * Break chances from design doc 1.10, as the highest d20 roll that still breaks. Daily event:
     * Low breaks on 1-10, Medium on 6-10. Bagyo: Low breaks on 1-12, Medium on 1-6.
     */
    public enum Durability {
        LOW(1, 10, 12),
        MEDIUM(6, 10, 6),
        HIGH(0, 0, 0);

        private final int dailyMin;
        private final int dailyMax;
        private final int bagyoMax;

        Durability(int dailyMin, int dailyMax, int bagyoMax) {
            this.dailyMin = dailyMin;
            this.dailyMax = dailyMax;
            this.bagyoMax = bagyoMax;
        }

        public boolean breaksDaily(int roll) {
            return roll >= dailyMin && roll <= dailyMax;
        }

        public boolean breaksInBagyo(int roll) {
            return roll >= 1 && roll <= bagyoMax;
        }
    }

    private final Durability durability;
    private final int seatCapacity;
    private final boolean countsAsKind;

    public Decoration(
            String name,
            int baseCost,
            String source,
            Durability durability,
            int seatCapacity,
            boolean countsAsKind) {
        super(name, baseCost, source);
        this.durability = durability;
        this.seatCapacity = seatCapacity;
        this.countsAsKind = countsAsKind;
    }

    /** Rolls a d20 for the daily "decoration breaks" event. */
    @Override
    public boolean rollBreak(Roller roller) {
        return durability.breaksDaily(roller.roll(20));
    }

    /** Rolls a d20 for the Bagyo damage. */
    public boolean rollBagyoBreak(Roller roller) {
        return durability.breaksInBagyo(roller.roll(20));
    }

    public Durability getDurability() {
        return durability;
    }

    public int getSeatCapacity() {
        return seatCapacity;
    }

    public boolean isCountsAsKind() {
        return countsAsKind;
    }
}
