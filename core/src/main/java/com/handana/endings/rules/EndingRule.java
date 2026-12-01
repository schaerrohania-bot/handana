package com.handana.endings.rules;

import com.handana.annotations.Author;
import com.handana.scoring.core.ScoreResult;

@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface EndingRule {
    boolean matches(ScoreResult result);
}
