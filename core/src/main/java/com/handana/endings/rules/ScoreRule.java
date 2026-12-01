package com.handana.endings.rules;

import com.handana.annotations.Author;
import com.handana.scoring.core.ScoreResult;

/** A normal ending band: minInclusive <= score < maxExclusive. */
@Author(name = "TBD", date = "2026-12-01")
public class ScoreRule implements EndingRule {
    private final double minInclusive;
    private final double maxExclusive;

    public ScoreRule(double minInclusive, double maxExclusive) {
        this.minInclusive = minInclusive;
        this.maxExclusive = maxExclusive;
    }

    @Override
    public boolean matches(ScoreResult result) {
        double s = result.getTotalScore();
        return s >= minInclusive && s < maxExclusive;
    }
}
