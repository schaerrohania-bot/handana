package com.handana.endings.rules;

import com.handana.annotations.Author;
import com.handana.scoring.core.ScoreResult;

/** The player spent 0 AP all week AND did nothing that earns points (not even the church). */
@Author(name = "TBD", date = "2026-12-01")
public class WalangFiestaRule implements EndingRule {
    @Override
    public boolean matches(ScoreResult result) {
        return result.getTotalApSpent() == 0 && result.didNothingThatScores();
    }
}
