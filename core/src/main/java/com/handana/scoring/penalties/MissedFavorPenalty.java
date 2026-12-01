package com.handana.scoring.penalties;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/** -3 per missed favor. Never halved. */
@Author(name = "TBD", date = "2026-12-01")
public class MissedFavorPenalty implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        return -3.0 * input.missedFavors();
    }
}
