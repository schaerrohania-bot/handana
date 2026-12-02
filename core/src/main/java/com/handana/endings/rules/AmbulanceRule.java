package com.handana.endings.rules;

import com.handana.annotations.Author;
import com.handana.scoring.core.ScoreResult;

/** An allergen was served to 3 or more allergic guests. */
@Author(name = "TBD", date = "2026-12-01")
public class AmbulanceRule implements EndingRule {
    public static final int THRESHOLD = 3;

    @Override
    public boolean matches(ScoreResult result) {
        return result.getAllergicGuestsAffected() >= THRESHOLD;
    }
}
