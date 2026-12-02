package com.handana.endings.rules;

import com.handana.annotations.Author;
import com.handana.scoring.core.ScoreResult;

/** Lechon is the only dish served. */
@Author(name = "TBD", date = "2026-12-01")
public class LechonLangRule implements EndingRule {
    @Override
    public boolean matches(ScoreResult result) {
        return result.isLechonOnly();
    }
}
