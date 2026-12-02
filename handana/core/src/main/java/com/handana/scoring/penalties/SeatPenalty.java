package com.handana.scoring.penalties;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/** -0.5 per guest without a seat. */
@Author(name = "TBD", date = "2026-12-01")
public class SeatPenalty implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        int missing = Math.max(0, input.headcount() - input.plan().totalSeats());
        return -0.5 * missing * input.archetype().getViolationMultiplier();
    }
}
