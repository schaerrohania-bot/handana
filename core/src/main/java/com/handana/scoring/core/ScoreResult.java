package com.handana.scoring.core;

import com.handana.annotations.Author;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Immutable result of scoring. Created only through {@link Builder}. */
@Author(name = "TBD", date = "2026-12-01")
public final class ScoreResult {
    private final Map<String, Double> breakdown;
    private final double totalScore;
    private final String endingId;
    private final int allergicGuestsAffected;
    private final int totalApSpent;
    private final boolean lechonOnly;
    private final boolean didNothingThatScores;

    private ScoreResult(Builder b) {
        this.breakdown = Collections.unmodifiableMap(new LinkedHashMap<>(b.breakdown));
        this.totalScore = b.totalScore;
        this.endingId = b.endingId;
        this.allergicGuestsAffected = b.allergicGuestsAffected;
        this.totalApSpent = b.totalApSpent;
        this.lechonOnly = b.lechonOnly;
        this.didNothingThatScores = b.didNothingThatScores;
    }

    public Map<String, Double> getBreakdown() {
        return breakdown;
    }

    public double getTotalScore() {
        return totalScore;
    }

    /** Empty until the EndingSelector has chosen one. */
    public String getEndingId() {
        return endingId;
    }

    public int getAllergicGuestsAffected() {
        return allergicGuestsAffected;
    }

    public int getTotalApSpent() {
        return totalApSpent;
    }

    public boolean isLechonOnly() {
        return lechonOnly;
    }

    /**
     * True if the church was never contacted and nobody was invited (nothing that earns points).
     */
    public boolean didNothingThatScores() {
        return didNothingThatScores;
    }

    /** A builder pre-filled with this result, for adding the ending without mutating anything. */
    public Builder toBuilder() {
        Builder b = new Builder();
        breakdown.forEach(b::addEntry);
        return b.totalScore(totalScore)
                .endingId(endingId)
                .allergicGuestsAffected(allergicGuestsAffected)
                .totalApSpent(totalApSpent)
                .lechonOnly(lechonOnly)
                .didNothingThatScores(didNothingThatScores);
    }

    public static class Builder {
        private final Map<String, Double> breakdown = new LinkedHashMap<>();
        private double totalScore;
        private String endingId = "";
        private int allergicGuestsAffected;
        private int totalApSpent;
        private boolean lechonOnly;
        private boolean didNothingThatScores;

        public Builder addEntry(String label, double points) {
            breakdown.put(label, points);
            return this;
        }

        public Builder totalScore(double v) {
            this.totalScore = v;
            return this;
        }

        public Builder endingId(String v) {
            this.endingId = v;
            return this;
        }

        public Builder allergicGuestsAffected(int v) {
            this.allergicGuestsAffected = v;
            return this;
        }

        public Builder totalApSpent(int v) {
            this.totalApSpent = v;
            return this;
        }

        public Builder lechonOnly(boolean v) {
            this.lechonOnly = v;
            return this;
        }

        public Builder didNothingThatScores(boolean v) {
            this.didNothingThatScores = v;
            return this;
        }

        /** Creates the final, unchangeable result. */
        public ScoreResult build() {
            return new ScoreResult(this);
        }
    }
}
