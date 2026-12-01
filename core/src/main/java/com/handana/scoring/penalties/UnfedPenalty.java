package com.handana.scoring.penalties;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/** -0.5 per guest who gets no food. */
@Author(name = "TBD", date = "2026-12-01")
public class UnfedPenalty implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        int unfed = Math.max(0, input.headcount() - input.plan().totalPortions());
        return -0.5 * unfed * input.archetype().getViolationMultiplier();
    }
}
