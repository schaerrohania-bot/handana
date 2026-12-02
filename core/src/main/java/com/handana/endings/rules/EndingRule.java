package com.handana.endings.rules;

import com.handana.annotations.Author;
import com.handana.scoring.core.ScoreResult;

/** One test for "does this ending apply to this score result?". */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface EndingRule {
    boolean matches(ScoreResult result);
}
